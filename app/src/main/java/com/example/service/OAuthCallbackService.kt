package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.GStreamApplication
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Keeps the local dual-stack loopback OAuth listener (127.0.0.1:8080 and [::1]:8080)
 * alive as a foreground service while the user signs in via Chrome Custom Tabs.
 */
class OAuthCallbackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var listenJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = application as GStreamApplication
        val oauthManager = app.kickOAuthManager

        if (intent?.action == ACTION_CANCEL) {
            oauthManager.stopCallbackServer()
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        val authUriStr = intent?.getStringExtra(EXTRA_AUTH_URI)
        val authUri = authUriStr?.let { runCatching { Uri.parse(it) }.getOrNull() }
        if (authUri == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundNotification()
        listenJob?.cancel()
        listenJob = serviceScope.launch {
            val bound = oauthManager.bindLoopbackSockets()
            if (bound.isEmpty()) {
                oauthManager.emitAuthError("Could not bind localhost:8080 (IPv4/IPv6)")
                stopForegroundAndSelf()
                return@launch
            }

            app.chatSessionManager.onLog("AUTH", "OAuth listener ready on ${bound.joinToString(", ")}")

            // Launch Custom Tab from MainActivity (same task) when available so CLEAR_TOP closes it cleanly.
            launch(Dispatchers.Main) {
                val handledByActivity = oauthManager.requestOpenBrowserIfObserved(authUri)
                if (!handledByActivity) {
                    oauthManager.openBrowser(this@OAuthCallbackService, authUri, inNewTask = true)
                }
            }

            val callbackUri = oauthManager.awaitCallbackAcrossSockets(this)
            if (callbackUri != null) {
                // Exchange and persist the token BEFORE returning to MainActivity.
                oauthManager.handleRedirect(callbackUri)
                    .onSuccess { token ->
                        val name = app.kickApiClient.fetchAuthenticatedUsername(token)
                        if (!name.isNullOrBlank()) {
                            app.preferencesRepository.update { it.copy(kickUsername = name) }
                        }
                        app.chatSessionManager.onLog("AUTH", "Signed in as ${name ?: "Kick user"}")
                        oauthManager.emitAuthCompleted(true)
                    }
                    .onFailure { err ->
                        app.chatSessionManager.onLog("AUTH", "OAuth failed: ${err.message}", isError = true)
                        oauthManager.emitAuthError(err.message ?: "OAuth failed")
                        oauthManager.emitAuthCompleted(false)
                    }

                launch(Dispatchers.Main) {
                    bringAppToForeground()
                }
            }
            stopForegroundAndSelf()
        }

        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        (application as GStreamApplication).kickOAuthManager.stopCallbackServer()
        stopForegroundAndSelf()
    }

    override fun onDestroy() {
        listenJob?.cancel()
        serviceScope.cancel()
        (application as GStreamApplication).kickOAuthManager.stopCallbackServer()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Kick-kirjautuminen",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun startForegroundNotification() {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OAuthCallbackService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Odotetaan Kick-kirjautumista selaimesta...")
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(
                Notification.Action.Builder(
                    null,
                    "Peruuta",
                    cancelIntent
                ).build()
            )
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun bringAppToForeground() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_AUTH_RETURN, true)
        }
        runCatching { startActivity(intent) }
    }

    private fun stopForegroundAndSelf() {
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    companion object {
        private const val CHANNEL_ID = "gstream_oauth"
        private const val NOTIFICATION_ID = 1002
        private const val EXTRA_AUTH_URI = "extra_auth_uri"
        const val EXTRA_AUTH_RETURN = "extra_auth_return"
        private const val ACTION_CANCEL = "com.example.action.OAUTH_CANCEL"

        fun start(context: Context, authUri: Uri) {
            val intent = Intent(context, OAuthCallbackService::class.java).apply {
                putExtra(EXTRA_AUTH_URI, authUri.toString())
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, OAuthCallbackService::class.java))
            }
        }
    }
}
