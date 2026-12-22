package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val nativeLabel: String) {
    FI("fi", "Suomi"),
    SV("sv", "Svenska"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: FI
    }
}

enum class StartTab {
    HOME, FAVORITES, HISTORY
}

enum class ViewOrientationMode {
    PORTRAIT, LANDSCAPE
}

enum class StreamViewMode {
    VIDEO, AUDIO_ONLY, CHAT_ONLY
}

enum class BackgroundAction {
    PIP, AUDIO, STOP
}

enum class ChatDensity {
    COMPACT, NORMAL, RELAXED
}

enum class DeletedBadgeStyle {
    MUTED_TAG, BORDER, NONE
}

enum class MentionHighlightColor(val hex: Long) {
    KICK_GREEN(0xFF53FC18),
    AMBER(0xFFF59E0B),
    CYAN(0xFF22D3EE),
    PURPLE(0xFFC084FC)
}

enum class HlsBufferProfile {
    LOW_LATENCY, BALANCED, STABLE
}

enum class RetentionDuration(val millis: Long?) {
    SESSION(0L),
    ONE_HOUR(3_600_000L),
    SIX_HOURS(21_600_000L),
    ONE_DAY(86_400_000L),
    SEVEN_DAYS(604_800_000L),
    FOREVER(null)
}

enum class LandscapeChatSide {
    RIGHT, LEFT
}

enum class ChatSearchFilter {
    ALL, MENTIONS, DELETED, BACKGROUND
}

enum class ModerationStatus {
    ACTIVE, DELETED_BY_MOD, USER_TIMED_OUT, USER_BANNED
}

enum class StreamConnectionState {
    IDLE, CONNECTING, CONNECTED, RECONNECTING, OFFLINE, ERROR
}

@Immutable
data class ChatMessage(
    val id: String,
    val channelSlug: String,
    val senderName: String,
    val senderColorHex: String = "#53FC18",
    val badges: List<String> = emptyList(),
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val receivedInBackground: Boolean = false,
    val isMention: Boolean = false,
    val matchedTerms: List<String> = emptyList(),
    val isSystemMessage: Boolean = false,
    val moderationStatus: ModerationStatus = ModerationStatus.ACTIVE,
    val moderatedAt: Long? = null
)

@Immutable
data class ChatSearchState(
    val isOpen: Boolean = false,
    val query: String = "",
    val filter: ChatSearchFilter = ChatSearchFilter.ALL,
    val matchIds: List<String> = emptyList(),
    val currentMatchIndex: Int = 0
)

@Immutable
data class KickChannelInfo(
    val slug: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val bannerUrl: String? = null,
    val chatroomId: Long? = null,
    val playbackUrl: String? = null,
    val streamTitle: String = "",
    val categoryName: String = "",
    val viewerCount: Int = 0,
    val isLive: Boolean = false,
    val broadcasterId: Long? = null,
    val fetchError: String? = null
)

@Immutable
data class MultistreamTab(
    val channelSlug: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val chatroomId: Long? = null,
    val broadcasterId: Long? = null,
    val playbackUrl: String? = null,
    val streamTitle: String = "",
    val categoryName: String = "",
    val viewerCount: Int = 0,
    val isLive: Boolean = false,
    val mode: StreamViewMode = StreamViewMode.VIDEO,
    val connectionState: StreamConnectionState = StreamConnectionState.IDLE,
    val chatConnectionState: StreamConnectionState = StreamConnectionState.IDLE,
    val unreadCount: Int = 0,
    val unreadMentionCount: Int = 0,
    val recentSenders: List<String> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val statusNote: String? = null,
    val sessionStartedAt: Long = System.currentTimeMillis()
)

@Immutable
data class DiagnosticLogEntry(
    val timestamp: Long,
    val tag: String,
    val message: String,
    val isError: Boolean = false
)

@Immutable
data class AppPreferences(
    // 1. General & Language
    val language: AppLanguage = AppLanguage.FI,
    val startTab: StartTab = StartTab.HOME,
    val confirmExit: Boolean = false,

    // 2. Playback & Display
    val defaultOrientation: ViewOrientationMode = ViewOrientationMode.PORTRAIT,
    val autoRotateEnabled: Boolean = false,
    val defaultMode: StreamViewMode = StreamViewMode.VIDEO,
    val backgroundAction: BackgroundAction = BackgroundAction.AUDIO,
    val defaultQuality: String = "Auto",
    val autoPlayOnOpen: Boolean = true,
    val keepScreenOn: Boolean = true,
    val sleepTimerDefaultMinutes: Int = 0,
    val swipeGesturesEnabled: Boolean = true,

    // 3. Chat & Appearance
    val chatFontSizeSp: Int = 13,
    val chatDensity: ChatDensity = ChatDensity.NORMAL,
    val showTimestamps: Boolean = true,
    val use24HourFormat: Boolean = true,
    val showUserColors: Boolean = true,
    val showBadges: Boolean = true,
    val alternatingRows: Boolean = true,
    val autoScroll: Boolean = true,
    val showBackgroundDivider: Boolean = true,
    val landscapeChatWidthPercent: Int = 32,
    val landscapeChatSide: LandscapeChatSide = LandscapeChatSide.RIGHT,
    val maxMentionSuggestions: Int = 6,
    val showEmotes: Boolean = true,

    // 4. Performance & Memory
    val maxChatMessagesPerChannel: Int = 2000,
    val chatRetentionDuration: RetentionDuration = RetentionDuration.ONE_DAY,
    val protectMentionsAndModFromPrune: Boolean = true,
    val chatBatchIntervalMs: Int = 0,
    val hardwareDecodingEnabled: Boolean = true,
    val hlsBufferProfile: HlsBufferProfile = HlsBufferProfile.BALANCED,
    val animateEmotes: Boolean = true,
    val batterySaverMode: Boolean = false,
    val maxImageCacheMb: Int = 100,

    // 5. Moderation & Filtering
    val deletedBadgeStyle: DeletedBadgeStyle = DeletedBadgeStyle.MUTED_TAG,
    val showTimeoutBanEvents: Boolean = true,
    val showSystemMessages: Boolean = true,
    val blockedWords: Set<String> = emptySet(),

    // 6. Alerts & Highlights
    val customNickname: String = "",
    val mentionHighlightColor: MentionHighlightColor = MentionHighlightColor.KICK_GREEN,
    val mentionSoundEnabled: Boolean = true,
    val mentionVibrateEnabled: Boolean = true,
    val mentionBackgroundNotification: Boolean = true,
    val mentionCaseSensitive: Boolean = false,
    val mentionWholeWordOnly: Boolean = true,

    // 7. Multistream
    val tabBarAutoHideSeconds: Int = 5,
    val swipeToSwitchTabsEnabled: Boolean = true,
    val keepBackgroundTabChatsConnected: Boolean = true,
    val showTabBadges: Boolean = true,
    val maxMultistreamTabs: Int = 5,

    // 8. Account & Privacy
    val kickUsername: String = "",
    val saveWatchHistory: Boolean = true,

    // 9. Connection & Diagnostics
    val autoReconnectChat: Boolean = true,
    val reconnectDelaySeconds: Int = 5
)
