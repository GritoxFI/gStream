package com.example.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import com.example.data.prefs.SecureTokenStore
import com.example.BuildConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class KickOAuthManager(private val tokenStore: SecureTokenStore) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val callbackSockets = mutableListOf<ServerSocket>()
    private val socketsLock = Any()

    private val _callbackEvents = MutableSharedFlow<Uri>(extraBufferCapacity = 2)
    val callbackEvents: SharedFlow<Uri> = _callbackEvents.asSharedFlow()

    private val _openBrowserEvents = MutableSharedFlow<Uri>(extraBufferCapacity = 1)
    val openBrowserEvents: SharedFlow<Uri> = _openBrowserEvents.asSharedFlow()

    private val _authCompletedEvents = MutableSharedFlow<Boolean>(extraBufferCapacity = 2)
    val authCompletedEvents: SharedFlow<Boolean> = _authCompletedEvents.asSharedFlow()

    private val _authErrors = MutableSharedFlow<String>(extraBufferCapacity = 2)
    val authErrors: SharedFlow<String> = _authErrors.asSharedFlow()

    val clientId: String
        get() = runCatching { BuildConfig.KICK_CLIENT_ID.trim() }.getOrDefault("")

    private val clientSecret: String
        get() = runCatching { BuildConfig.KICK_CLIENT_SECRET.trim() }.getOrDefault("")

    val isConfigured: Boolean
        get() = clientId.isNotBlank() && clientId != "YOUR_KICK_CLIENT_ID"

    private val isSecretConfigured: Boolean
        get() = clientSecret.isNotBlank() && clientSecret != "YOUR_KICK_CLIENT_SECRET"

    fun isSignedIn(): Boolean = tokenStore.hasActiveToken()

    fun getAccessToken(): String? = tokenStore.getAccessToken()

    fun prepareAuthUri(): Uri? {
        if (!isConfigured) return null
        val verifier = generateRandomUrlSafe(48)
        val challenge = sha256Base64Url(verifier)
        val state = generateRandomUrlSafe(24)
        tokenStore.savePkceVerifier(verifier, state)

        return Uri.parse(AUTH_ENDPOINT).buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", OAUTH_SCOPES)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("state", state)
            .build()
    }

    fun requestOpenBrowserIfObserved(authUri: Uri): Boolean {
        return if (_openBrowserEvents.subscriptionCount.value > 0) {
            _openBrowserEvents.tryEmit(authUri)
        } else {
            false
        }
    }

    fun openBrowser(context: Context, authUri: Uri, inNewTask: Boolean = false) {
        runCatching {
            val customTabs = CustomTabsIntent.Builder().setShowTitle(true).build()
            if (inNewTask) {
                customTabs.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            customTabs.launchUrl(context, authUri)
        }.onFailure {
            val fallback = Intent(Intent.ACTION_VIEW, authUri).apply {
                if (inNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }

    /**
     * Binds strictly loopback sockets on BOTH IPv4 (127.0.0.1) and IPv6 (::1) on port 8080
     * so Chrome resolving "localhost" to either address connects cleanly without exposing the LAN.
     */
    fun bindLoopbackSockets(): List<String> {
        stopCallbackServer()
        val boundLabels = mutableListOf<String>()
        val created = mutableListOf<ServerSocket>()
        val loopbackTargets = listOf(
            LOOPBACK_IPV4 to "127.0.0.1:$REDIRECT_PORT",
            LOOPBACK_IPV6 to "[::1]:$REDIRECT_PORT"
        )

        for ((host, label) in loopbackTargets) {
            runCatching {
                val addr = InetAddress.getByName(host)
                val socket = ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(addr, REDIRECT_PORT), SERVER_BACKLOG)
                    soTimeout = SERVER_TIMEOUT_MS
                }
                created.add(socket)
                boundLabels.add(label)
            }
        }

        // Fallback: if neither explicit loopback bound, keep list empty so caller reports error.
        synchronized(socketsLock) {
            callbackSockets.clear()
            callbackSockets.addAll(created)
        }
        return boundLabels
    }

    /**
     * Accepts connections across all bound loopback sockets concurrently.
     * Each client connection runs in its own coroutine so Chrome preconnect sockets
     * or /favicon.ico requests never block the real /callback request.
     */
    suspend fun awaitCallbackAcrossSockets(scope: CoroutineScope): Uri? {
        val sockets = synchronized(socketsLock) { callbackSockets.toList() }
        if (sockets.isEmpty()) return null

        val result = CompletableDeferred<Uri?>()
        val completed = AtomicBoolean(false)
        val acceptJobs = sockets.map { server ->
            scope.launch(Dispatchers.IO) {
                while (!server.isClosed && !completed.get()) {
                    val client = try {
                        server.accept()
                    } catch (_: SocketTimeoutException) {
                        break
                    } catch (_: Exception) {
                        break
                    }
                    launch(Dispatchers.IO) {
                        val callback = handleClientSocket(client)
                        if (callback != null && completed.compareAndSet(false, true)) {
                            result.complete(callback)
                            stopCallbackServer()
                        }
                    }
                }
            }
        }

        val timeoutJob = scope.launch {
            kotlinx.coroutines.delay(SERVER_TIMEOUT_MS.toLong())
            if (completed.compareAndSet(false, true)) {
                result.complete(null)
                stopCallbackServer()
            }
        }

        val uri = result.await()
        timeoutJob.cancel()
        acceptJobs.forEach { it.cancel() }
        stopCallbackServer()
        return uri
    }

    private fun handleClientSocket(socket: Socket): Uri? {
        try {
            socket.soTimeout = CLIENT_READ_TIMEOUT_MS
            val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
            val requestLine = reader.readLine() ?: return null
            if (requestLine.length > MAX_REQUEST_LINE_LENGTH) {
                writeHttpResponse(socket, "414 URI Too Long", "text/plain; charset=UTF-8", "Request too large")
                return null
            }
            // Drain remaining request headers cleanly.
            var headerLine = reader.readLine()
            var headerCount = 0
            while (!headerLine.isNullOrEmpty() && headerCount < 64) {
                headerLine = reader.readLine()
                headerCount++
            }

            val parts = requestLine.split(' ')
            if (parts.size < 2 || parts[0] != "GET") {
                writeHttpResponse(socket, "405 Method Not Allowed", "text/plain; charset=UTF-8", "Method not allowed")
                return null
            }

            val candidate = Uri.parse("$REDIRECT_SCHEME://$REDIRECT_HOST:$REDIRECT_PORT${parts[1]}")
            if (candidate.path == REDIRECT_PATH) {
                val hasError = !candidate.getQueryParameter("error").isNullOrBlank()
                val body = if (hasError) ERROR_HTML else SUCCESS_HTML
                writeHttpResponse(socket, "200 OK", "text/html; charset=UTF-8", body)
                return candidate
            }

            writeHttpResponse(socket, "404 Not Found", "text/plain; charset=UTF-8", "Not found")
            return null
        } catch (_: Exception) {
            return null
        } finally {
            runCatching { socket.close() }
        }
    }

    private fun writeHttpResponse(
        socket: Socket,
        status: String,
        contentType: String,
        body: String
    ) {
        val bodyBytes = body.toByteArray(Charsets.UTF_8)
        val headers = buildString {
            append("HTTP/1.1 ").append(status).append("\r\n")
            append("Content-Type: ").append(contentType).append("\r\n")
            append("Content-Length: ").append(bodyBytes.size).append("\r\n")
            append("Cache-Control: no-store\r\n")
            append("Connection: close\r\n")
            append("\r\n")
        }.toByteArray(Charsets.US_ASCII)

        socket.getOutputStream().apply {
            write(headers)
            write(bodyBytes)
            flush()
        }
    }

    fun emitCallback(uri: Uri) {
        _callbackEvents.tryEmit(uri)
    }

    fun emitAuthCompleted(success: Boolean) {
        _authCompletedEvents.tryEmit(success)
    }

    fun emitAuthError(message: String) {
        _authErrors.tryEmit(message)
    }

    fun stopCallbackServer() {
        val toClose = synchronized(socketsLock) {
            val copy = callbackSockets.toList()
            callbackSockets.clear()
            copy
        }
        toClose.forEach { socket ->
            runCatching { socket.close() }
        }
    }

    suspend fun handleRedirect(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        val hostOk = uri.host == REDIRECT_HOST || uri.host == LOOPBACK_IPV4 || uri.host == "::1"
        val portOk = uri.port == REDIRECT_PORT
        if (uri.scheme != REDIRECT_SCHEME || !hostOk || !portOk || uri.path != REDIRECT_PATH) {
            return@withContext Result.failure(IllegalArgumentException("Unexpected redirect URI"))
        }
        val error = uri.getQueryParameter("error")
        if (!error.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException(error))
        }
        val code = uri.getQueryParameter("code")
            ?: return@withContext Result.failure(IllegalStateException("Missing OAuth code"))
        val state = uri.getQueryParameter("state")
        val verifier = tokenStore.consumePkceVerifier(state)
            ?: return@withContext Result.failure(IllegalStateException("Invalid OAuth state"))

        runCatching {
            val formBuilder = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("client_id", clientId)
                .add("redirect_uri", REDIRECT_URI)
                .add("code", code)
                .add("code_verifier", verifier)
            if (isSecretConfigured) {
                formBuilder.add("client_secret", clientSecret)
            }

            val request = Request.Builder()
                .url(TOKEN_ENDPOINT)
                .post(formBuilder.build())
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Token exchange HTTP ${response.code}")
                }
                val json = JSONObject(raw)
                val access = json.optString("access_token")
                if (access.isBlank()) throw IllegalStateException("Missing access_token")
                tokenStore.saveAccessToken(access)
                json.optString("refresh_token").takeIf { it.isNotBlank() }?.let {
                    tokenStore.saveRefreshToken(it)
                }
                access
            }
        }
    }

    fun signOut() {
        stopCallbackServer()
        tokenStore.clearAll()
    }

    private fun generateRandomUrlSafe(byteCount: Int): String {
        val bytes = ByteArray(byteCount)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun sha256Base64Url(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    companion object {
        private const val AUTH_ENDPOINT = "https://id.kick.com/oauth/authorize"
        private const val TOKEN_ENDPOINT = "https://id.kick.com/oauth/token"
        private const val REDIRECT_SCHEME = "http"
        private const val REDIRECT_HOST = "localhost"
        private const val LOOPBACK_IPV4 = "127.0.0.1"
        private const val LOOPBACK_IPV6 = "::1"
        private const val REDIRECT_PORT = 8080
        private const val REDIRECT_PATH = "/callback"
        private const val OAUTH_SCOPES = "user:read chat:write"
        private const val SERVER_BACKLOG = 16
        private const val SERVER_TIMEOUT_MS = 600_000 // 10 min for login + 2FA
        private const val CLIENT_READ_TIMEOUT_MS = 5_000
        private const val MAX_REQUEST_LINE_LENGTH = 8192

        const val REDIRECT_URI = "$REDIRECT_SCHEME://$REDIRECT_HOST:$REDIRECT_PORT$REDIRECT_PATH"
        private const val RETURN_TO_APP_INTENT_URI =
            "intent://return#Intent;scheme=gstream;package=${BuildConfig.APPLICATION_ID};end"

        private const val SUCCESS_HTML = """<!DOCTYPE html>
<html lang="fi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>gStream</title>
<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;background:#000;color:#fff;font-family:sans-serif;text-align:center;padding:24px}
.card{border:1px solid #53fc18;border-radius:16px;padding:28px 24px;max-width:360px;width:100%;background:#0c0f0c}
h1{color:#53fc18;font-size:22px;margin:0 0 10px}p{color:#c9d1d9;font-size:14px;line-height:1.5;margin:0 0 20px}
.btn{display:inline-block;padding:12px 22px;border-radius:12px;background:#53fc18;color:#050805;font-weight:700;font-size:15px;text-decoration:none}</style>
</head><body><div class="card"><h1>gStream</h1><p>Kirjautuminen onnistui. Palataan sovellukseen...</p>
<a class="btn" href="$RETURN_TO_APP_INTENT_URI">Palaa sovellukseen</a></div>
<script>setTimeout(function(){try{window.close();}catch(e){}try{window.location.href='$RETURN_TO_APP_INTENT_URI';}catch(e){}},200);</script></body></html>"""

        private const val ERROR_HTML = """<!DOCTYPE html>
<html lang="fi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>gStream</title>
<style>body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;background:#000;color:#fff;font-family:sans-serif;text-align:center;padding:24px}
.card{border:1px solid #ffb020;border-radius:16px;padding:28px 24px;max-width:360px;width:100%;background:#12100b}
h1{color:#ffb020;font-size:22px;margin:0 0 10px}p{color:#c9d1d9;font-size:14px;line-height:1.5;margin:0 0 20px}
.btn{display:inline-block;padding:12px 22px;border-radius:12px;background:#ffb020;color:#0c0a05;font-weight:700;font-size:15px;text-decoration:none}</style>
</head><body><div class="card"><h1>gStream</h1><p>Kirjautuminen peruutettiin tai epäonnistui. Voit palata sovellukseen.</p>
<a class="btn" href="$RETURN_TO_APP_INTENT_URI">Palaa sovellukseen</a></div>
<script>setTimeout(function(){try{window.close();}catch(e){}},250);</script></body></html>"""
    }
}
