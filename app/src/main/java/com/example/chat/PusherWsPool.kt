package com.example.chat

import com.example.data.model.ChatMessage
import com.example.data.model.ModerationStatus
import com.example.data.model.StreamConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

interface PusherChatCallbacks {
    fun onConnectionState(channelSlug: String, state: StreamConnectionState)
    fun onChatMessage(message: ChatMessage)
    fun onMessageModerated(channelSlug: String, messageId: String, status: ModerationStatus)
    fun onLog(tag: String, message: String, isError: Boolean = false)
}

/**
 * Kevyt OkHttp WebSocket -pooli, joka ylläpitää oman Pusher-yhteyden
 * jokaiselle avoimelle Multistream-välilehdelle.
 */
class PusherWsPool(
    private val scope: CoroutineScope,
    private val callbacks: PusherChatCallbacks
) {
    private val client = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val sockets = ConcurrentHashMap<String, WebSocket>()
    private val reconnectJobs = ConcurrentHashMap<String, Job>()
    private val chatroomIds = ConcurrentHashMap<String, Long>()
    private val closedSlugs = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    var autoReconnect: Boolean = true

    @Volatile
    var reconnectDelaySeconds: Int = 5

    fun connect(channelSlug: String, chatroomId: Long) {
        val slug = channelSlug.lowercase()
        closedSlugs.remove(slug)
        val existingId = chatroomIds[slug]
        if (existingId == chatroomId && sockets.containsKey(slug)) return

        disconnectInternal(slug)
        chatroomIds[slug] = chatroomId
        openSocket(slug, chatroomId)
    }

    fun disconnect(channelSlug: String) {
        val slug = channelSlug.lowercase()
        closedSlugs.add(slug)
        chatroomIds.remove(slug)
        disconnectInternal(slug)
    }

    fun disconnectAll() {
        val all = (sockets.keys + chatroomIds.keys).toSet()
        all.forEach { disconnect(it) }
    }

    private fun disconnectInternal(slug: String) {
        reconnectJobs.remove(slug)?.cancel()
        sockets.remove(slug)?.close(1000, "Closed by user")
    }

    private fun openSocket(slug: String, chatroomId: Long) {
        callbacks.onConnectionState(slug, StreamConnectionState.CONNECTING)
        callbacks.onLog("WS:$slug", "Connecting chatroom $chatroomId")

        val request = Request.Builder().url(PUSHER_WS_URL).build()
        val ws = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val subscribe = JSONObject().apply {
                    put("event", "pusher:subscribe")
                    put("data", JSONObject().apply {
                        put("auth", "")
                        put("channel", "chatrooms.${chatroomId}_v2")
                    })
                }
                webSocket.send(subscribe.toString())
                callbacks.onConnectionState(slug, StreamConnectionState.CONNECTED)
                callbacks.onLog("WS:$slug", "Subscribed chatrooms.${chatroomId}_v2")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleFrame(slug, text, webSocket)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                sockets.remove(slug)
                callbacks.onLog("WS:$slug", "Connection failed: ${t.message}", isError = true)
                scheduleReconnect(slug, chatroomId)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                sockets.remove(slug)
                if (slug !in closedSlugs && code != 1000) {
                    callbacks.onLog("WS:$slug", "Closed ($code): $reason")
                    scheduleReconnect(slug, chatroomId)
                }
            }
        })
        sockets[slug] = ws
    }

    private fun scheduleReconnect(slug: String, chatroomId: Long) {
        if (slug in closedSlugs || !autoReconnect) {
            callbacks.onConnectionState(slug, StreamConnectionState.ERROR)
            return
        }
        callbacks.onConnectionState(slug, StreamConnectionState.RECONNECTING)
        reconnectJobs.remove(slug)?.cancel()
        reconnectJobs[slug] = scope.launch(Dispatchers.IO) {
            delay(reconnectDelaySeconds.coerceIn(2, 30) * 1000L)
            if (slug !in closedSlugs && chatroomIds[slug] == chatroomId) {
                openSocket(slug, chatroomId)
            }
        }
    }

    private fun handleFrame(slug: String, raw: String, ws: WebSocket) {
        runCatching {
            val frame = JSONObject(raw)
            val event = frame.optString("event")
            when (event) {
                "pusher:ping" -> ws.send("""{"event":"pusher:pong","data":{}}""")
                "App\\Events\\ChatMessageEvent" -> parseChatMessage(slug, frame.optString("data"))
                "App\\Events\\MessageDeletedEvent" -> parseMessageDeleted(slug, frame.optString("data"))
                "App\\Events\\UserBannedEvent" -> parseModEvent(slug, frame.optString("data"), ModerationStatus.USER_BANNED)
                "App\\Events\\UserTimedOutEvent" -> parseModEvent(slug, frame.optString("data"), ModerationStatus.USER_TIMED_OUT)
                "App\\Events\\SubscriptionEvent" -> parseSubscription(slug, frame.optString("data"))
            }
        }
    }

    private fun parseChatMessage(slug: String, dataRaw: String) {
        val data = JSONObject(dataRaw)
        val sender = data.optJSONObject("sender")
        val identity = sender?.optJSONObject("identity")
        val badgesArr = identity?.optJSONArray("badges")
        val badges = buildList {
            if (badgesArr != null) {
                for (i in 0 until badgesArr.length()) {
                    val b = badgesArr.optJSONObject(i)?.optString("type").orEmpty()
                    if (b.isNotBlank()) add(b)
                }
            }
        }
        val msgId = data.optString("id").ifBlank { UUID.randomUUID().toString() }
        val content = data.optString("content")
        val color = identity?.optString("color")?.takeIf { it.startsWith("#") } ?: "#53FC18"
        val username = sender?.optString("username").orEmpty().ifBlank { "viewer" }

        callbacks.onChatMessage(
            ChatMessage(
                id = msgId,
                channelSlug = slug,
                senderName = username,
                senderColorHex = color,
                badges = badges,
                content = content,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private fun parseMessageDeleted(slug: String, dataRaw: String) {
        val data = JSONObject(dataRaw)
        val deletedId = data.optJSONObject("message")?.optString("id")
            ?.takeIf { it.isNotBlank() }
            ?: data.optString("id")
        if (deletedId.isNotBlank()) {
            callbacks.onMessageModerated(slug, deletedId, ModerationStatus.DELETED_BY_MOD)
            callbacks.onLog("MOD:$slug", "Message marked deleted (kept visible): $deletedId")
        }
    }

    private fun parseModEvent(slug: String, dataRaw: String, status: ModerationStatus) {
        val data = JSONObject(dataRaw)
        val username = data.optJSONObject("user")?.optString("username").orEmpty().ifBlank { "user" }
        val label = if (status == ModerationStatus.USER_BANNED) "BANNED" else "TIMED OUT"
        callbacks.onChatMessage(
            ChatMessage(
                id = "mod_${UUID.randomUUID()}",
                channelSlug = slug,
                senderName = "MOD",
                senderColorHex = "#F59E0B",
                content = "$username — $label",
                timestamp = System.currentTimeMillis(),
                isSystemMessage = true,
                moderationStatus = status,
                moderatedAt = System.currentTimeMillis()
            )
        )
    }

    private fun parseSubscription(slug: String, dataRaw: String) {
        val data = JSONObject(dataRaw)
        val username = data.optString("username").ifBlank { "viewer" }
        val months = data.optInt("months", 1)
        callbacks.onChatMessage(
            ChatMessage(
                id = "sub_${UUID.randomUUID()}",
                channelSlug = slug,
                senderName = "SUB",
                senderColorHex = "#53FC18",
                content = "$username ($months mo)",
                timestamp = System.currentTimeMillis(),
                isSystemMessage = true
            )
        )
    }

    companion object {
        private const val PUSHER_WS_URL =
            "wss://ws-us2.pusher.com/app/32cbd69e4b950bf97679?protocol=7&client=js&version=7.6.0&flash=false"
    }
}
