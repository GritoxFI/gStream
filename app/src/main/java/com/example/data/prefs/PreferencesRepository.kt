package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.BackgroundAction
import com.example.data.model.ChatDensity
import com.example.data.model.DeletedBadgeStyle
import com.example.data.model.HlsBufferProfile
import com.example.data.model.LandscapeChatSide
import com.example.data.model.MentionHighlightColor
import com.example.data.model.RetentionDuration
import com.example.data.model.StartTab
import com.example.data.model.StreamViewMode
import com.example.data.model.ViewOrientationMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gStreamDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gstream_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val START_TAB = stringPreferencesKey("start_tab")
        val CONFIRM_EXIT = booleanPreferencesKey("confirm_exit")

        val DEFAULT_ORIENTATION = stringPreferencesKey("default_orientation")
        val AUTO_ROTATE = booleanPreferencesKey("auto_rotate")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val BACKGROUND_ACTION = stringPreferencesKey("background_action")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SLEEP_TIMER_DEFAULT = intPreferencesKey("sleep_timer_default")
        val SWIPE_GESTURES = booleanPreferencesKey("swipe_gestures")

        val CHAT_FONT_SIZE = intPreferencesKey("chat_font_size")
        val CHAT_DENSITY = stringPreferencesKey("chat_density")
        val SHOW_TIMESTAMPS = booleanPreferencesKey("show_timestamps")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SHOW_USER_COLORS = booleanPreferencesKey("show_user_colors")
        val SHOW_BADGES = booleanPreferencesKey("show_badges")
        val ALTERNATING_ROWS = booleanPreferencesKey("alternating_rows")
        val AUTO_SCROLL = booleanPreferencesKey("auto_scroll")
        val SHOW_BG_DIVIDER = booleanPreferencesKey("show_bg_divider")
        val LANDSCAPE_CHAT_WIDTH = intPreferencesKey("landscape_chat_width")
        val LANDSCAPE_CHAT_SIDE = stringPreferencesKey("landscape_chat_side")
        val MAX_MENTION_SUGGESTIONS = intPreferencesKey("max_mention_suggestions")
        val SHOW_EMOTES = booleanPreferencesKey("show_emotes")

        val MAX_CHAT_MESSAGES = intPreferencesKey("max_chat_messages")
        val CHAT_RETENTION = stringPreferencesKey("chat_retention")
        val PROTECT_IMPORTANT = booleanPreferencesKey("protect_important")
        val CHAT_BATCH_MS = intPreferencesKey("chat_batch_ms")
        val HW_DECODING = booleanPreferencesKey("hw_decoding")
        val HLS_BUFFER_PROFILE = stringPreferencesKey("hls_buffer_profile")
        val ANIMATE_EMOTES = booleanPreferencesKey("animate_emotes")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val MAX_IMAGE_CACHE_MB = intPreferencesKey("max_image_cache_mb")

        val DELETED_BADGE_STYLE = stringPreferencesKey("deleted_badge_style")
        val SHOW_TIMEOUT_BAN = booleanPreferencesKey("show_timeout_ban")
        val SHOW_SYSTEM_MESSAGES = booleanPreferencesKey("show_system_messages")
        val BLOCKED_WORDS = stringSetPreferencesKey("blocked_words")

        val CUSTOM_NICKNAME = stringPreferencesKey("custom_nickname")
        val MENTION_COLOR = stringPreferencesKey("mention_color")
        val MENTION_SOUND = booleanPreferencesKey("mention_sound")
        val MENTION_VIBRATE = booleanPreferencesKey("mention_vibrate")
        val MENTION_BG_NOTIF = booleanPreferencesKey("mention_bg_notif")
        val MENTION_CASE_SENSITIVE = booleanPreferencesKey("mention_case_sensitive")
        val MENTION_WHOLE_WORD = booleanPreferencesKey("mention_whole_word")

        val TAB_AUTO_HIDE_SEC = intPreferencesKey("tab_auto_hide_sec")
        val SWIPE_SWITCH_TABS = booleanPreferencesKey("swipe_switch_tabs")
        val KEEP_BG_TAB_CHATS = booleanPreferencesKey("keep_bg_tab_chats")
        val SHOW_TAB_BADGES = booleanPreferencesKey("show_tab_badges")
        val MAX_MULTISTREAM_TABS = intPreferencesKey("max_multistream_tabs")

        val KICK_USERNAME = stringPreferencesKey("kick_username")
        val SAVE_WATCH_HISTORY = booleanPreferencesKey("save_watch_history")

        val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
        val RECONNECT_DELAY_SEC = intPreferencesKey("reconnect_delay_sec")
    }

    val preferencesFlow: Flow<AppPreferences> = context.gStreamDataStore.data.map { p ->
        AppPreferences(
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: AppLanguage.FI.code),
            startTab = enumOrDefault(p[Keys.START_TAB], StartTab.HOME),
            confirmExit = p[Keys.CONFIRM_EXIT] ?: false,

            defaultOrientation = enumOrDefault(p[Keys.DEFAULT_ORIENTATION], ViewOrientationMode.PORTRAIT),
            autoRotateEnabled = p[Keys.AUTO_ROTATE] ?: false,
            defaultMode = enumOrDefault(p[Keys.DEFAULT_MODE], StreamViewMode.VIDEO),
            backgroundAction = enumOrDefault(p[Keys.BACKGROUND_ACTION], BackgroundAction.AUDIO),
            defaultQuality = p[Keys.DEFAULT_QUALITY] ?: "Auto",
            autoPlayOnOpen = p[Keys.AUTO_PLAY] ?: true,
            keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
            sleepTimerDefaultMinutes = p[Keys.SLEEP_TIMER_DEFAULT] ?: 0,
            swipeGesturesEnabled = p[Keys.SWIPE_GESTURES] ?: true,

            chatFontSizeSp = p[Keys.CHAT_FONT_SIZE] ?: 13,
            chatDensity = enumOrDefault(p[Keys.CHAT_DENSITY], ChatDensity.NORMAL),
            showTimestamps = p[Keys.SHOW_TIMESTAMPS] ?: true,
            use24HourFormat = p[Keys.USE_24H] ?: true,
            showUserColors = p[Keys.SHOW_USER_COLORS] ?: true,
            showBadges = p[Keys.SHOW_BADGES] ?: true,
            alternatingRows = p[Keys.ALTERNATING_ROWS] ?: true,
            autoScroll = p[Keys.AUTO_SCROLL] ?: true,
            showBackgroundDivider = p[Keys.SHOW_BG_DIVIDER] ?: true,
            landscapeChatWidthPercent = (p[Keys.LANDSCAPE_CHAT_WIDTH] ?: 32).coerceIn(25, 40),
            landscapeChatSide = enumOrDefault(p[Keys.LANDSCAPE_CHAT_SIDE], LandscapeChatSide.RIGHT),
            maxMentionSuggestions = (p[Keys.MAX_MENTION_SUGGESTIONS] ?: 6).coerceIn(3, 12),
            showEmotes = p[Keys.SHOW_EMOTES] ?: true,

            maxChatMessagesPerChannel = (p[Keys.MAX_CHAT_MESSAGES] ?: 2000).coerceIn(250, 10_000),
            chatRetentionDuration = enumOrDefault(p[Keys.CHAT_RETENTION], RetentionDuration.ONE_DAY),
            protectMentionsAndModFromPrune = p[Keys.PROTECT_IMPORTANT] ?: true,
            chatBatchIntervalMs = p[Keys.CHAT_BATCH_MS] ?: 0,
            hardwareDecodingEnabled = p[Keys.HW_DECODING] ?: true,
            hlsBufferProfile = enumOrDefault(p[Keys.HLS_BUFFER_PROFILE], HlsBufferProfile.BALANCED),
            animateEmotes = p[Keys.ANIMATE_EMOTES] ?: true,
            batterySaverMode = p[Keys.BATTERY_SAVER] ?: false,
            maxImageCacheMb = (p[Keys.MAX_IMAGE_CACHE_MB] ?: 100).coerceIn(25, 500),

            deletedBadgeStyle = enumOrDefault(p[Keys.DELETED_BADGE_STYLE], DeletedBadgeStyle.MUTED_TAG),
            showTimeoutBanEvents = p[Keys.SHOW_TIMEOUT_BAN] ?: true,
            showSystemMessages = p[Keys.SHOW_SYSTEM_MESSAGES] ?: true,
            blockedWords = p[Keys.BLOCKED_WORDS] ?: emptySet(),

            customNickname = p[Keys.CUSTOM_NICKNAME] ?: "",
            mentionHighlightColor = enumOrDefault(p[Keys.MENTION_COLOR], MentionHighlightColor.KICK_GREEN),
            mentionSoundEnabled = p[Keys.MENTION_SOUND] ?: true,
            mentionVibrateEnabled = p[Keys.MENTION_VIBRATE] ?: true,
            mentionBackgroundNotification = p[Keys.MENTION_BG_NOTIF] ?: true,
            mentionCaseSensitive = p[Keys.MENTION_CASE_SENSITIVE] ?: false,
            mentionWholeWordOnly = p[Keys.MENTION_WHOLE_WORD] ?: true,

            tabBarAutoHideSeconds = p[Keys.TAB_AUTO_HIDE_SEC] ?: 5,
            swipeToSwitchTabsEnabled = p[Keys.SWIPE_SWITCH_TABS] ?: true,
            keepBackgroundTabChatsConnected = p[Keys.KEEP_BG_TAB_CHATS] ?: true,
            showTabBadges = p[Keys.SHOW_TAB_BADGES] ?: true,
            maxMultistreamTabs = (p[Keys.MAX_MULTISTREAM_TABS] ?: 5).coerceIn(2, 6),

            kickUsername = p[Keys.KICK_USERNAME] ?: "",
            saveWatchHistory = p[Keys.SAVE_WATCH_HISTORY] ?: true,

            autoReconnectChat = p[Keys.AUTO_RECONNECT] ?: true,
            reconnectDelaySeconds = p[Keys.RECONNECT_DELAY_SEC] ?: 5
        )
    }

    suspend fun update(transform: (AppPreferences) -> AppPreferences) {
        context.gStreamDataStore.edit { p ->
            val current = readFrom(p)
            val next = transform(current)
            p[Keys.LANGUAGE] = next.language.code
            p[Keys.START_TAB] = next.startTab.name
            p[Keys.CONFIRM_EXIT] = next.confirmExit

            p[Keys.DEFAULT_ORIENTATION] = next.defaultOrientation.name
            p[Keys.AUTO_ROTATE] = next.autoRotateEnabled
            p[Keys.DEFAULT_MODE] = next.defaultMode.name
            p[Keys.BACKGROUND_ACTION] = next.backgroundAction.name
            p[Keys.DEFAULT_QUALITY] = next.defaultQuality
            p[Keys.AUTO_PLAY] = next.autoPlayOnOpen
            p[Keys.KEEP_SCREEN_ON] = next.keepScreenOn
            p[Keys.SLEEP_TIMER_DEFAULT] = next.sleepTimerDefaultMinutes
            p[Keys.SWIPE_GESTURES] = next.swipeGesturesEnabled

            p[Keys.CHAT_FONT_SIZE] = next.chatFontSizeSp
            p[Keys.CHAT_DENSITY] = next.chatDensity.name
            p[Keys.SHOW_TIMESTAMPS] = next.showTimestamps
            p[Keys.USE_24H] = next.use24HourFormat
            p[Keys.SHOW_USER_COLORS] = next.showUserColors
            p[Keys.SHOW_BADGES] = next.showBadges
            p[Keys.ALTERNATING_ROWS] = next.alternatingRows
            p[Keys.AUTO_SCROLL] = next.autoScroll
            p[Keys.SHOW_BG_DIVIDER] = next.showBackgroundDivider
            p[Keys.LANDSCAPE_CHAT_WIDTH] = next.landscapeChatWidthPercent.coerceIn(25, 40)
            p[Keys.LANDSCAPE_CHAT_SIDE] = next.landscapeChatSide.name
            p[Keys.MAX_MENTION_SUGGESTIONS] = next.maxMentionSuggestions.coerceIn(3, 12)
            p[Keys.SHOW_EMOTES] = next.showEmotes

            p[Keys.MAX_CHAT_MESSAGES] = next.maxChatMessagesPerChannel.coerceIn(250, 10_000)
            p[Keys.CHAT_RETENTION] = next.chatRetentionDuration.name
            p[Keys.PROTECT_IMPORTANT] = next.protectMentionsAndModFromPrune
            p[Keys.CHAT_BATCH_MS] = next.chatBatchIntervalMs
            p[Keys.HW_DECODING] = next.hardwareDecodingEnabled
            p[Keys.HLS_BUFFER_PROFILE] = next.hlsBufferProfile.name
            p[Keys.ANIMATE_EMOTES] = next.animateEmotes
            p[Keys.BATTERY_SAVER] = next.batterySaverMode
            p[Keys.MAX_IMAGE_CACHE_MB] = next.maxImageCacheMb.coerceIn(25, 500)

            p[Keys.DELETED_BADGE_STYLE] = next.deletedBadgeStyle.name
            p[Keys.SHOW_TIMEOUT_BAN] = next.showTimeoutBanEvents
            p[Keys.SHOW_SYSTEM_MESSAGES] = next.showSystemMessages
            p[Keys.BLOCKED_WORDS] = next.blockedWords

            p[Keys.CUSTOM_NICKNAME] = next.customNickname
            p[Keys.MENTION_COLOR] = next.mentionHighlightColor.name
            p[Keys.MENTION_SOUND] = next.mentionSoundEnabled
            p[Keys.MENTION_VIBRATE] = next.mentionVibrateEnabled
            p[Keys.MENTION_BG_NOTIF] = next.mentionBackgroundNotification
            p[Keys.MENTION_CASE_SENSITIVE] = next.mentionCaseSensitive
            p[Keys.MENTION_WHOLE_WORD] = next.mentionWholeWordOnly

            p[Keys.TAB_AUTO_HIDE_SEC] = next.tabBarAutoHideSeconds
            p[Keys.SWIPE_SWITCH_TABS] = next.swipeToSwitchTabsEnabled
            p[Keys.KEEP_BG_TAB_CHATS] = next.keepBackgroundTabChatsConnected
            p[Keys.SHOW_TAB_BADGES] = next.showTabBadges
            p[Keys.MAX_MULTISTREAM_TABS] = next.maxMultistreamTabs.coerceIn(2, 6)

            p[Keys.KICK_USERNAME] = next.kickUsername
            p[Keys.SAVE_WATCH_HISTORY] = next.saveWatchHistory

            p[Keys.AUTO_RECONNECT] = next.autoReconnectChat
            p[Keys.RECONNECT_DELAY_SEC] = next.reconnectDelaySeconds
        }
    }

    private fun readFrom(p: Preferences): AppPreferences = AppPreferences(
        language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: AppLanguage.FI.code),
        startTab = enumOrDefault(p[Keys.START_TAB], StartTab.HOME),
        confirmExit = p[Keys.CONFIRM_EXIT] ?: false,
        defaultOrientation = enumOrDefault(p[Keys.DEFAULT_ORIENTATION], ViewOrientationMode.PORTRAIT),
        autoRotateEnabled = p[Keys.AUTO_ROTATE] ?: false,
        defaultMode = enumOrDefault(p[Keys.DEFAULT_MODE], StreamViewMode.VIDEO),
        backgroundAction = enumOrDefault(p[Keys.BACKGROUND_ACTION], BackgroundAction.AUDIO),
        defaultQuality = p[Keys.DEFAULT_QUALITY] ?: "Auto",
        autoPlayOnOpen = p[Keys.AUTO_PLAY] ?: true,
        keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
        sleepTimerDefaultMinutes = p[Keys.SLEEP_TIMER_DEFAULT] ?: 0,
        swipeGesturesEnabled = p[Keys.SWIPE_GESTURES] ?: true,
        chatFontSizeSp = p[Keys.CHAT_FONT_SIZE] ?: 13,
        chatDensity = enumOrDefault(p[Keys.CHAT_DENSITY], ChatDensity.NORMAL),
        showTimestamps = p[Keys.SHOW_TIMESTAMPS] ?: true,
        use24HourFormat = p[Keys.USE_24H] ?: true,
        showUserColors = p[Keys.SHOW_USER_COLORS] ?: true,
        showBadges = p[Keys.SHOW_BADGES] ?: true,
        alternatingRows = p[Keys.ALTERNATING_ROWS] ?: true,
        autoScroll = p[Keys.AUTO_SCROLL] ?: true,
        showBackgroundDivider = p[Keys.SHOW_BG_DIVIDER] ?: true,
        landscapeChatWidthPercent = (p[Keys.LANDSCAPE_CHAT_WIDTH] ?: 32).coerceIn(25, 40),
        landscapeChatSide = enumOrDefault(p[Keys.LANDSCAPE_CHAT_SIDE], LandscapeChatSide.RIGHT),
        maxMentionSuggestions = (p[Keys.MAX_MENTION_SUGGESTIONS] ?: 6).coerceIn(3, 12),
        showEmotes = p[Keys.SHOW_EMOTES] ?: true,
        maxChatMessagesPerChannel = (p[Keys.MAX_CHAT_MESSAGES] ?: 2000).coerceIn(250, 10_000),
        chatRetentionDuration = enumOrDefault(p[Keys.CHAT_RETENTION], RetentionDuration.ONE_DAY),
        protectMentionsAndModFromPrune = p[Keys.PROTECT_IMPORTANT] ?: true,
        chatBatchIntervalMs = p[Keys.CHAT_BATCH_MS] ?: 0,
        hardwareDecodingEnabled = p[Keys.HW_DECODING] ?: true,
        hlsBufferProfile = enumOrDefault(p[Keys.HLS_BUFFER_PROFILE], HlsBufferProfile.BALANCED),
        animateEmotes = p[Keys.ANIMATE_EMOTES] ?: true,
        batterySaverMode = p[Keys.BATTERY_SAVER] ?: false,
        maxImageCacheMb = (p[Keys.MAX_IMAGE_CACHE_MB] ?: 100).coerceIn(25, 500),
        deletedBadgeStyle = enumOrDefault(p[Keys.DELETED_BADGE_STYLE], DeletedBadgeStyle.MUTED_TAG),
        showTimeoutBanEvents = p[Keys.SHOW_TIMEOUT_BAN] ?: true,
        showSystemMessages = p[Keys.SHOW_SYSTEM_MESSAGES] ?: true,
        blockedWords = p[Keys.BLOCKED_WORDS] ?: emptySet(),
        customNickname = p[Keys.CUSTOM_NICKNAME] ?: "",
        mentionHighlightColor = enumOrDefault(p[Keys.MENTION_COLOR], MentionHighlightColor.KICK_GREEN),
        mentionSoundEnabled = p[Keys.MENTION_SOUND] ?: true,
        mentionVibrateEnabled = p[Keys.MENTION_VIBRATE] ?: true,
        mentionBackgroundNotification = p[Keys.MENTION_BG_NOTIF] ?: true,
        mentionCaseSensitive = p[Keys.MENTION_CASE_SENSITIVE] ?: false,
        mentionWholeWordOnly = p[Keys.MENTION_WHOLE_WORD] ?: true,
        tabBarAutoHideSeconds = p[Keys.TAB_AUTO_HIDE_SEC] ?: 5,
        swipeToSwitchTabsEnabled = p[Keys.SWIPE_SWITCH_TABS] ?: true,
        keepBackgroundTabChatsConnected = p[Keys.KEEP_BG_TAB_CHATS] ?: true,
        showTabBadges = p[Keys.SHOW_TAB_BADGES] ?: true,
        maxMultistreamTabs = (p[Keys.MAX_MULTISTREAM_TABS] ?: 5).coerceIn(2, 6),
        kickUsername = p[Keys.KICK_USERNAME] ?: "",
        saveWatchHistory = p[Keys.SAVE_WATCH_HISTORY] ?: true,
        autoReconnectChat = p[Keys.AUTO_RECONNECT] ?: true,
        reconnectDelaySeconds = p[Keys.RECONNECT_DELAY_SEC] ?: 5
    )

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
        name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
