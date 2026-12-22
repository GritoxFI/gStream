package com.example.chat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppPreferences
import com.example.data.model.ChatMessage
import com.example.data.model.DiagnosticLogEntry
import com.example.data.model.ModerationStatus
import com.example.data.model.MultistreamTab
import com.example.data.model.RetentionDuration
import com.example.data.model.StreamConnectionState
import com.example.data.model.StreamViewMode
import com.example.data.repository.LibraryRepository
import com.example.i18n.stringsFor
import com.example.network.KickApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class ChatSessionManager(
    private val context: Context,
    private val kickApiClient: KickApiClient,
    private val libraryRepository: LibraryRepository
) : PusherChatCallbacks {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val wsPool = PusherWsPool(scope, this)

    private val _tabs = MutableStateFlow<List<MultistreamTab>>(emptyList())
    val tabs: StateFlow<List<MultistreamTab>> = _tabs.asStateFlow()

    private val _activeTabSlug = MutableStateFlow<String?>(null)
    val activeTabSlug: StateFlow<String?> = _activeTabSlug.asStateFlow()

    private val _isAppInForeground = MutableStateFlow(true)
    val isAppInForeground: StateFlow<Boolean> = _isAppInForeground.asStateFlow()

    private val _sleepSecondsRemaining = MutableStateFlow(0)
    val sleepSecondsRemaining: StateFlow<Int> = _sleepSecondsRemaining.asStateFlow()

    private val _diagnosticLogs = MutableStateFlow<List<DiagnosticLogEntry>>(emptyList())
    val diagnosticLogs: StateFlow<List<DiagnosticLogEntry>> = _diagnosticLogs.asStateFlow()

    private val _sleepExpiredEvent = MutableStateFlow(0L)
    val sleepExpiredEvent: StateFlow<Long> = _sleepExpiredEvent.asStateFlow()

    private val _pendingChatMessages = ConcurrentHashMap<String, MutableList<ChatMessage>>()
    private var batchFlushJob: Job? = null
    private var sleepTimerJob: Job? = null

    @Volatile
    private var currentPrefs: AppPreferences = AppPreferences()

    @Volatile
    private var cachedKeywords: List<String> = emptyList()

    init {
        ensureNotificationChannel()
        startBatchLoop()
    }

    fun updatePreferences(prefs: AppPreferences) {
        currentPrefs = prefs
        wsPool.autoReconnect = prefs.autoReconnectChat
        wsPool.reconnectDelaySeconds = prefs.reconnectDelaySeconds

        if (!prefs.keepBackgroundTabChatsConnected) {
            val active = _activeTabSlug.value
            _tabs.value.forEach { tab ->
                if (tab.channelSlug != active) {
                    wsPool.disconnect(tab.channelSlug)
                }
            }
        } else {
            _tabs.value.forEach { tab ->
                tab.chatroomId?.let { wsPool.connect(tab.channelSlug, it) }
            }
        }
    }

    fun updateKeywords(keywords: List<String>) {
        cachedKeywords = keywords
    }

    fun setAppForeground(inForeground: Boolean) {
        _isAppInForeground.value = inForeground
        if (inForeground) {
            val active = _activeTabSlug.value
            if (active != null) {
                clearUnreadForTab(active)
            }
        }
    }

    suspend fun openOrFocusChannel(
        rawSlug: String,
        preferredMode: StreamViewMode? = null,
        focusTab: Boolean = true
    ): Result<MultistreamTab> {
        val slug = KickApiClient.sanitizeSlug(rawSlug)
        if (slug.isBlank()) return Result.failure(IllegalArgumentException("Invalid channel"))

        val existing = _tabs.value.firstOrNull { it.channelSlug == slug }
        if (existing != null) {
            if (preferredMode != null && preferredMode != existing.mode) {
                setTabMode(slug, preferredMode)
            }
            if (focusTab) selectTab(slug)
            return Result.success(_tabs.value.first { it.channelSlug == slug })
        }

        if (_tabs.value.size >= currentPrefs.maxMultistreamTabs) {
            return Result.failure(IllegalStateException("MAX_TABS"))
        }

        val initialMode = preferredMode ?: currentPrefs.defaultMode
        val persisted = if (currentPrefs.chatRetentionDuration != RetentionDuration.SESSION) {
            runCatching { libraryRepository.loadPersistedMessages(slug) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val placeholder = MultistreamTab(
            channelSlug = slug,
            displayName = slug,
            mode = initialMode,
            connectionState = StreamConnectionState.CONNECTING,
            chatConnectionState = StreamConnectionState.CONNECTING,
            messages = persisted
        )

        _tabs.update { it + placeholder }
        if (focusTab || _activeTabSlug.value == null) {
            _activeTabSlug.value = slug
        }

        onLog("CHANNEL", "Loading channel $slug")
        val result = kickApiClient.fetchChannel(slug)
        result.onSuccess { info ->
            val updated = _tabs.value.firstOrNull { it.channelSlug == slug }?.copy(
                displayName = info.displayName,
                avatarUrl = info.avatarUrl,
                chatroomId = info.chatroomId,
                broadcasterId = info.broadcasterId,
                playbackUrl = info.playbackUrl,
                streamTitle = info.streamTitle,
                categoryName = info.categoryName,
                viewerCount = info.viewerCount,
                isLive = info.isLive,
                connectionState = if (info.isLive && info.playbackUrl != null) {
                    StreamConnectionState.CONNECTED
                } else {
                    StreamConnectionState.OFFLINE
                },
                statusNote = null
            )
            if (updated != null) {
                replaceTab(updated)
                if (info.chatroomId != null) {
                    if (currentPrefs.keepBackgroundTabChatsConnected || _activeTabSlug.value == slug) {
                        wsPool.connect(slug, info.chatroomId)
                    }
                } else {
                    onLog("WS:$slug", "Chatroom ID missing", isError = true)
                }
                if (currentPrefs.saveWatchHistory) {
                    libraryRepository.recordWatch(
                        slug = info.slug,
                        displayName = info.displayName,
                        streamTitle = info.streamTitle,
                        categoryName = info.categoryName,
                        mode = initialMode
                    )
                }
                libraryRepository.updateFavoriteStatus(info)
            }
        }.onFailure { err ->
            onLog("API:$slug", "Fetch failed: ${err.message}", isError = true)
            _tabs.update { list ->
                list.map {
                    if (it.channelSlug == slug) {
                        it.copy(
                            connectionState = StreamConnectionState.ERROR,
                            chatConnectionState = StreamConnectionState.ERROR,
                            statusNote = err.message
                        )
                    } else it
                }
            }
        }

        return _tabs.value.firstOrNull { it.channelSlug == slug }
            ?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("Tab closed"))
    }

    suspend fun refreshTab(slug: String) {
        val info = kickApiClient.fetchChannel(slug).getOrNull() ?: run {
            _tabs.update { list ->
                list.map {
                    if (it.channelSlug == slug) it.copy(connectionState = StreamConnectionState.ERROR) else it
                }
            }
            return
        }
        _tabs.update { list ->
            list.map {
                if (it.channelSlug == slug) {
                    it.copy(
                        displayName = info.displayName,
                        avatarUrl = info.avatarUrl ?: it.avatarUrl,
                        chatroomId = info.chatroomId ?: it.chatroomId,
                        broadcasterId = info.broadcasterId ?: it.broadcasterId,
                        playbackUrl = info.playbackUrl,
                        streamTitle = info.streamTitle,
                        categoryName = info.categoryName,
                        viewerCount = info.viewerCount,
                        isLive = info.isLive,
                        connectionState = if (info.isLive && info.playbackUrl != null) {
                            StreamConnectionState.CONNECTED
                        } else StreamConnectionState.OFFLINE,
                        statusNote = null
                    )
                } else it
            }
        }
        info.chatroomId?.let { wsPool.connect(slug, it) }
        libraryRepository.updateFavoriteStatus(info)
    }

    fun selectTab(slug: String) {
        val tab = _tabs.value.firstOrNull { it.channelSlug == slug } ?: return
        _activeTabSlug.value = slug
        clearUnreadForTab(slug)
        if (!currentPrefs.keepBackgroundTabChatsConnected) {
            _tabs.value.forEach { other ->
                if (other.channelSlug != slug) wsPool.disconnect(other.channelSlug)
            }
            tab.chatroomId?.let { wsPool.connect(slug, it) }
        }
    }

    fun setTabMode(slug: String, mode: StreamViewMode) {
        _tabs.update { list ->
            list.map { if (it.channelSlug == slug) it.copy(mode = mode) else it }
        }
    }

    fun closeTab(slug: String) {
        wsPool.disconnect(slug)
        _pendingChatMessages.remove(slug)
        val remaining = _tabs.value.filterNot { it.channelSlug == slug }
        _tabs.value = remaining
        if (_activeTabSlug.value == slug) {
            _activeTabSlug.value = remaining.firstOrNull()?.channelSlug
        }
    }

    fun clearUnreadForTab(slug: String) {
        _tabs.update { list ->
            list.map {
                if (it.channelSlug == slug) it.copy(unreadCount = 0, unreadMentionCount = 0) else it
            }
        }
    }

    fun appendLocalSentMessage(slug: String, senderName: String, content: String) {
        val msg = ChatMessage(
            id = "local_${System.currentTimeMillis()}",
            channelSlug = slug,
            senderName = senderName.ifBlank { "Me" },
            senderColorHex = "#53FC18",
            content = content,
            timestamp = System.currentTimeMillis()
        )
        enqueueIncomingMessage(msg)
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepSecondsRemaining.value = 0
            return
        }
        _sleepSecondsRemaining.value = minutes * 60
        sleepTimerJob = scope.launch {
            while (_sleepSecondsRemaining.value > 0) {
                delay(1000L)
                _sleepSecondsRemaining.update { (it - 1).coerceAtLeast(0) }
            }
            onLog("SLEEP", "Sleep timer expired — stopping connections")
            wsPool.disconnectAll()
            _sleepExpiredEvent.value = System.currentTimeMillis()
        }
    }

    fun stopAll() {
        sleepTimerJob?.cancel()
        _sleepSecondsRemaining.value = 0
        wsPool.disconnectAll()
    }

    override fun onConnectionState(channelSlug: String, state: StreamConnectionState) {
        _tabs.update { list ->
            list.map { if (it.channelSlug == channelSlug) it.copy(chatConnectionState = state) else it }
        }
    }

    override fun onChatMessage(message: ChatMessage) {
        val prefs = currentPrefs
        if (message.isSystemMessage && !prefs.showSystemMessages &&
            message.moderationStatus == ModerationStatus.ACTIVE
        ) return
        if (message.moderationStatus != ModerationStatus.ACTIVE &&
            message.isSystemMessage && !prefs.showTimeoutBanEvents
        ) return

        val effectiveNick = prefs.customNickname.ifBlank { prefs.kickUsername }
        val match = MentionMatcher.evaluate(
            content = message.content,
            nickname = effectiveNick,
            keywords = cachedKeywords,
            caseSensitive = prefs.mentionCaseSensitive,
            wholeWordOnly = prefs.mentionWholeWordOnly
        )

        val enriched = message.copy(
            receivedInBackground = !_isAppInForeground.value,
            isMention = match.isMention && !message.isSystemMessage,
            matchedTerms = match.matchedTerms
        )

        enqueueIncomingMessage(enriched)

        if (enriched.isMention) {
            triggerMentionAlert(enriched, prefs)
        }
    }

    override fun onMessageModerated(channelSlug: String, messageId: String, status: ModerationStatus) {
        val now = System.currentTimeMillis()
        // Koskaan ei poisteta viestiä listasta — merkitään vain moderointitila!
        _tabs.update { list ->
            list.map { tab ->
                if (tab.channelSlug != channelSlug) return@map tab
                val updated = tab.messages.map { msg ->
                    if (msg.id == messageId) msg.copy(moderationStatus = status, moderatedAt = now)
                    else msg
                }
                tab.copy(messages = updated)
            }
        }
        scope.launch {
            libraryRepository.markPersistedMessageModerated(messageId, status, now)
        }
    }

    override fun onLog(tag: String, message: String, isError: Boolean) {
        _diagnosticLogs.update { list ->
            (listOf(DiagnosticLogEntry(System.currentTimeMillis(), tag, message, isError)) + list).take(80)
        }
    }

    private fun enqueueIncomingMessage(msg: ChatMessage) {
        if (currentPrefs.chatBatchIntervalMs <= 0) {
            flushMessages(mapOf(msg.channelSlug to listOf(msg)))
        } else {
            val list = _pendingChatMessages.getOrPut(msg.channelSlug) { mutableListOf() }
            synchronized(list) { list.add(msg) }
        }
    }

    private fun startBatchLoop() {
        batchFlushJob = scope.launch {
            while (true) {
                val interval = currentPrefs.chatBatchIntervalMs.coerceAtLeast(150).toLong()
                delay(interval)
                if (_pendingChatMessages.isNotEmpty()) {
                    val snapshot = mutableMapOf<String, List<ChatMessage>>()
                    for ((slug, list) in _pendingChatMessages) {
                        val copy = synchronized(list) {
                            val out = list.toList()
                            list.clear()
                            out
                        }
                        if (copy.isNotEmpty()) snapshot[slug] = copy
                    }
                    if (snapshot.isNotEmpty()) flushMessages(snapshot)
                }
            }
        }
    }

    private fun flushMessages(batchBySlug: Map<String, List<ChatMessage>>) {
        val prefs = currentPrefs
        val activeSlug = _activeTabSlug.value
        val inForeground = _isAppInForeground.value

        _tabs.update { currentTabs ->
            currentTabs.map { tab ->
                val incoming = batchBySlug[tab.channelSlug] ?: return@map tab
                val existingIds = tab.messages.asSequence().map { it.id }.toHashSet()
                val deduped = incoming.filter { it.id !in existingIds }
                if (deduped.isEmpty()) return@map tab

                val combined = pruneInMemory(
                    tab.messages + deduped,
                    prefs.maxChatMessagesPerChannel,
                    prefs.protectMentionsAndModFromPrune
                )
                val isHiddenOrBg = !inForeground || tab.channelSlug != activeSlug
                val addUnread = if (isHiddenOrBg) deduped.size else 0
                val addMentions = if (isHiddenOrBg) deduped.count { it.isMention } else 0

                val newSenders = (deduped.filter { !it.isSystemMessage }.map { it.senderName } + tab.recentSenders)
                    .distinct()
                    .take(100)

                if (prefs.chatRetentionDuration != RetentionDuration.SESSION) {
                    scope.launch {
                        libraryRepository.persistMessages(
                            slug = tab.channelSlug,
                            messages = deduped,
                            retention = prefs.chatRetentionDuration,
                            maxPerChannel = prefs.maxChatMessagesPerChannel,
                            protectImportant = prefs.protectMentionsAndModFromPrune
                        )
                    }
                }

                tab.copy(
                    messages = combined,
                    unreadCount = tab.unreadCount + addUnread,
                    unreadMentionCount = tab.unreadMentionCount + addMentions,
                    recentSenders = newSenders
                )
            }
        }
    }

    private fun pruneInMemory(
        messages: List<ChatMessage>,
        maxCount: Int,
        protectImportant: Boolean
    ): List<ChatMessage> {
        if (messages.size <= maxCount) return messages
        if (!protectImportant) return messages.takeLast(maxCount)

        val important = messages.filter { it.isMention || it.moderationStatus != ModerationStatus.ACTIVE }
        val normal = messages.filterNot { it.isMention || it.moderationStatus != ModerationStatus.ACTIVE }
        val normalBudget = (maxCount - important.size).coerceAtLeast(0)
        return (important + normal.takeLast(normalBudget)).sortedBy { it.timestamp }
    }

    private fun triggerMentionAlert(message: ChatMessage, prefs: AppPreferences) {
        if (prefs.mentionSoundEnabled && !prefs.batterySaverMode) {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            }
        }
        if (prefs.mentionVibrateEnabled) {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(70L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(70L)
                }
            }
        }
        if (prefs.mentionBackgroundNotification && !_isAppInForeground.value) {
            showMentionNotification(message, prefs)
        }
    }

    private fun showMentionNotification(message: ChatMessage, prefs: AppPreferences) {
        runCatching {
            val strings = stringsFor(prefs.language)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_channel_slug", message.channelSlug)
            }
            val pending = PendingIntent.getActivity(
                context,
                message.channelSlug.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, MENTION_CHANNEL_ID)
                .setSmallIcon(R.drawable.gstream_launcher_fg)
                .setContentTitle("${strings.notifMentionTitle} · #${message.channelSlug}")
                .setContentText("${message.senderName}: ${message.content}")
                .setAutoCancel(true)
                .setContentIntent(pending)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            context.getSystemService(NotificationManager::class.java)
                ?.notify(message.id.hashCode(), notif)
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                MENTION_CHANNEL_ID,
                "gStream Mentions",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when your nickname or highlight keywords appear in chat"
            }
            mgr.createNotificationChannel(channel)
        }
    }

    private fun replaceTab(updated: MultistreamTab) {
        _tabs.update { list ->
            list.map { if (it.channelSlug == updated.channelSlug) updated else it }
        }
    }

    companion object {
        private const val MENTION_CHANNEL_ID = "gstream_mentions"
    }
}
