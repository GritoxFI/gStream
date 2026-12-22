package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.HighlightKeywordEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.BackgroundAction
import com.example.data.model.ChatDensity
import com.example.data.model.DeletedBadgeStyle
import com.example.data.model.DiagnosticLogEntry
import com.example.data.model.HlsBufferProfile
import com.example.data.model.LandscapeChatSide
import com.example.data.model.MentionHighlightColor
import com.example.data.model.RetentionDuration
import com.example.data.model.StartTab
import com.example.data.model.StreamViewMode
import com.example.data.model.ViewOrientationMode
import com.example.i18n.appStrings
import com.example.ui.theme.KickGreen
import com.example.ui.theme.ModAmber
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnKickGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    keywords: List<HighlightKeywordEntity>,
    diagnosticLogs: List<DiagnosticLogEntry>,
    isSignedIn: Boolean,
    isOAuthConfigured: Boolean,
    onUpdatePrefs: ((AppPreferences) -> AppPreferences) -> Unit,
    onAddKeyword: (String) -> Unit,
    onDeleteKeyword: (Long) -> Unit,
    onAddBlockedWord: (String) -> Unit,
    onRemoveBlockedWord: (String) -> Unit,
    onSignInKick: () -> Unit,
    onSignOutKick: () -> Unit,
    onClearHistory: () -> Unit,
    onClearBookmarks: () -> Unit,
    onClearFavorites: () -> Unit,
    onClearCache: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    var expandedCat by remember { mutableStateOf("general") }
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    fun toggle(key: String) {
        expandedCat = if (expandedCat == key) "" else key
    }

    Box(
        modifier = modifier.fillMaxSize().background(OledBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            // ── Group 1: Basics ──────────────────────────────────────────
            item { SettingsGroupHeading(s.settingsGroupCore) }

            // General & Language
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.Language,
                    title = s.catGeneral,
                    subtitle = s.catGeneralSub,
                    expanded = expandedCat == "general",
                    onToggle = { toggle("general") },
                    testTag = "settings_cat_general"
                ) {
                    SettingsChipChoiceRow(
                        title = s.setLangName,
                        description = s.setLangDesc,
                        options = AppLanguage.entries.map { it to it.nativeLabel },
                        selected = prefs.language,
                        onSelect = { lang -> onUpdatePrefs { it.copy(language = lang) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setStartTabName,
                        description = s.setStartTabDesc,
                        options = listOf(
                            StartTab.HOME to s.navHome,
                            StartTab.FAVORITES to s.navFavorites,
                            StartTab.HISTORY to s.navHistory
                        ),
                        selected = prefs.startTab,
                        onSelect = { tab -> onUpdatePrefs { it.copy(startTab = tab) } }
                    )
                    SettingsSwitchRow(
                        title = s.setConfirmExitName,
                        description = s.setConfirmExitDesc,
                        checked = prefs.confirmExit,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(confirmExit = v) } }
                    )
                }
            }

            // Playback & Display
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.PlayCircle,
                    title = s.catPlayback,
                    subtitle = s.catPlaybackSub,
                    expanded = expandedCat == "playback",
                    onToggle = { toggle("playback") },
                    testTag = "settings_cat_playback"
                ) {
                    SettingsSectionHeader(s.subPlaybackMain, showTopDivider = false)
                    SettingsChipChoiceRow(
                        title = s.setDefaultModeName,
                        description = s.setDefaultModeDesc,
                        options = listOf(
                            StreamViewMode.VIDEO to s.modeVideo,
                            StreamViewMode.AUDIO_ONLY to s.modeAudio,
                            StreamViewMode.CHAT_ONLY to s.modeChatOnly
                        ),
                        selected = prefs.defaultMode,
                        onSelect = { m -> onUpdatePrefs { it.copy(defaultMode = m) } }
                    )
                    SettingsSwitchRow(
                        title = s.setAutoPlayName,
                        description = s.setAutoPlayDesc,
                        checked = prefs.autoPlayOnOpen,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(autoPlayOnOpen = v) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setDefaultQualityName,
                        description = s.setDefaultQualityDesc,
                        options = listOf("Auto", "1080p", "720p", "480p", "360p").map { it to it },
                        selected = prefs.defaultQuality,
                        onSelect = { q -> onUpdatePrefs { it.copy(defaultQuality = q) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setBgActionName,
                        description = s.setBgActionDesc,
                        options = listOf(
                            BackgroundAction.PIP to s.bgPip,
                            BackgroundAction.AUDIO to s.bgAudio,
                            BackgroundAction.STOP to s.bgStop
                        ),
                        selected = prefs.backgroundAction,
                        onSelect = { b -> onUpdatePrefs { it.copy(backgroundAction = b) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setSleepDefaultName,
                        description = s.setSleepDefaultDesc,
                        options = listOf(0, 15, 30, 45, 60, 90).map {
                            it to if (it == 0) s.sleepTimerOff else "$it ${s.minutesShort}"
                        },
                        selected = prefs.sleepTimerDefaultMinutes,
                        onSelect = { m -> onUpdatePrefs { it.copy(sleepTimerDefaultMinutes = m) } }
                    )

                    SettingsSectionHeader(s.subDisplayGestures)
                    SettingsChipChoiceRow(
                        title = s.setDefaultOrientName,
                        description = s.setDefaultOrientDesc,
                        options = listOf(
                            ViewOrientationMode.PORTRAIT to s.rotatePortrait,
                            ViewOrientationMode.LANDSCAPE to s.rotateLandscape
                        ),
                        selected = prefs.defaultOrientation,
                        onSelect = { o -> onUpdatePrefs { it.copy(defaultOrientation = o) } }
                    )
                    SettingsSwitchRow(
                        title = s.setAutoRotateName,
                        description = s.setAutoRotateDesc,
                        checked = prefs.autoRotateEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(autoRotateEnabled = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setKeepScreenName,
                        description = s.setKeepScreenDesc,
                        checked = prefs.keepScreenOn,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(keepScreenOn = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setSwipeGesturesName,
                        description = s.setSwipeGesturesDesc,
                        checked = prefs.swipeGesturesEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(swipeGesturesEnabled = v) } }
                    )
                }
            }

            // ── Group 2: Chat & Experience ───────────────────────────────
            item { SettingsGroupHeading(s.settingsGroupExperience) }

            // Chat (behavior, content, anti-delete & word filter)
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.ChatBubble,
                    title = s.catChat,
                    subtitle = s.catChatSub,
                    expanded = expandedCat == "chat",
                    onToggle = { toggle("chat") },
                    testTag = "settings_cat_chat"
                ) {
                    SettingsSectionHeader(s.subChatBehavior, showTopDivider = false)
                    SettingsSwitchRow(
                        title = s.setAutoScrollName,
                        description = s.setAutoScrollDesc,
                        checked = prefs.autoScroll,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(autoScroll = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setBgDividerName,
                        description = s.setBgDividerDesc,
                        checked = prefs.showBackgroundDivider,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showBackgroundDivider = v) } }
                    )
                    SettingsSliderRow(
                        title = s.setMaxSuggestionsName,
                        description = s.setMaxSuggestionsDesc,
                        valueLabel = "${prefs.maxMentionSuggestions}",
                        value = prefs.maxMentionSuggestions.toFloat(),
                        range = 3f..12f,
                        steps = 8,
                        onValueChange = { v -> onUpdatePrefs { it.copy(maxMentionSuggestions = v.toInt()) } }
                    )

                    SettingsSectionHeader(s.subChatContent)
                    SettingsSwitchRow(
                        title = s.setTimestampsName,
                        description = s.setTimestampsDesc,
                        checked = prefs.showTimestamps,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showTimestamps = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.set24hName,
                        description = s.set24hDesc,
                        checked = prefs.use24HourFormat,
                        enabled = prefs.showTimestamps,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(use24HourFormat = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setShowEmotesName,
                        description = s.setShowEmotesDesc,
                        checked = prefs.showEmotes,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showEmotes = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setShowSystemName,
                        description = s.setShowSystemDesc,
                        checked = prefs.showSystemMessages,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showSystemMessages = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setShowModEventsName,
                        description = s.setShowModEventsDesc,
                        checked = prefs.showTimeoutBanEvents,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showTimeoutBanEvents = v) } }
                    )

                    SettingsSectionHeader(s.subChatDeletedFilter)
                    SettingsSwitchRow(
                        title = s.setKeepDeletedName,
                        description = s.setKeepDeletedDesc,
                        checked = true,
                        onCheckedChange = {},
                        enabled = false
                    )
                    SettingsWordListEditor(
                        title = s.setBlockedWordsName,
                        description = s.setBlockedWordsDesc,
                        hint = s.addWordHint,
                        words = prefs.blockedWords.sorted().map { it to ModAmber },
                        onAdd = onAddBlockedWord,
                        onRemove = onRemoveBlockedWord,
                        testTag = "blocked_words"
                    )
                }
            }

            // Appearance (typography, density, colors, markers, split layout)
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.Palette,
                    title = s.catAppearance,
                    subtitle = s.catAppearanceSub,
                    expanded = expandedCat == "appearance",
                    onToggle = { toggle("appearance") },
                    testTag = "settings_cat_appearance"
                ) {
                    SettingsSectionHeader(s.subAppearanceText, showTopDivider = false)
                    SettingsSliderRow(
                        title = s.setFontSizeName,
                        description = s.setFontSizeDesc,
                        valueLabel = "${prefs.chatFontSizeSp} sp",
                        value = prefs.chatFontSizeSp.toFloat(),
                        range = 10f..20f,
                        steps = 9,
                        onValueChange = { v -> onUpdatePrefs { it.copy(chatFontSizeSp = v.toInt()) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setDensityName,
                        description = s.setDensityDesc,
                        options = listOf(
                            ChatDensity.COMPACT to s.densityCompact,
                            ChatDensity.NORMAL to s.densityNormal,
                            ChatDensity.RELAXED to s.densityRelaxed
                        ),
                        selected = prefs.chatDensity,
                        onSelect = { d -> onUpdatePrefs { it.copy(chatDensity = d) } }
                    )
                    SettingsSwitchRow(
                        title = s.setAltRowsName,
                        description = s.setAltRowsDesc,
                        checked = prefs.alternatingRows,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(alternatingRows = v) } }
                    )

                    SettingsSectionHeader(s.subAppearanceMarkers)
                    SettingsSwitchRow(
                        title = s.setUserColorsName,
                        description = s.setUserColorsDesc,
                        checked = prefs.showUserColors,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showUserColors = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setBadgesName,
                        description = s.setBadgesDesc,
                        checked = prefs.showBadges,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showBadges = v) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setDeletedStyleName,
                        description = s.setDeletedStyleDesc,
                        options = listOf(
                            DeletedBadgeStyle.MUTED_TAG to s.styleMutedTag,
                            DeletedBadgeStyle.BORDER to s.styleBorder,
                            DeletedBadgeStyle.NONE to s.styleNone
                        ),
                        selected = prefs.deletedBadgeStyle,
                        onSelect = { st -> onUpdatePrefs { it.copy(deletedBadgeStyle = st) } }
                    )

                    SettingsSectionHeader(s.subAppearanceLayout)
                    SettingsChipChoiceRow(
                        title = s.setChatSideName,
                        description = s.setChatSideDesc,
                        options = listOf(
                            LandscapeChatSide.RIGHT to s.sideRight,
                            LandscapeChatSide.LEFT to s.sideLeft
                        ),
                        selected = prefs.landscapeChatSide,
                        onSelect = { side -> onUpdatePrefs { it.copy(landscapeChatSide = side) } }
                    )
                    SettingsSliderRow(
                        title = s.setChatWidthName,
                        description = s.setChatWidthDesc,
                        valueLabel = "${prefs.landscapeChatWidthPercent}%",
                        value = prefs.landscapeChatWidthPercent.toFloat(),
                        range = 25f..40f,
                        steps = 14,
                        onValueChange = { v -> onUpdatePrefs { it.copy(landscapeChatWidthPercent = v.toInt()) } }
                    )
                }
            }

            // Alerts & Highlights
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = s.catAlerts,
                    subtitle = s.catAlertsSub,
                    expanded = expandedCat == "alerts",
                    onToggle = { toggle("alerts") },
                    testTag = "settings_cat_alerts"
                ) {
                    SettingsSectionHeader(s.subAlertsMatching, showTopDivider = false)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.setNicknameName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = s.setNicknameDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = prefs.customNickname,
                            onValueChange = { nick -> onUpdatePrefs { it.copy(customNickname = nick) } },
                            placeholder = { Text(prefs.kickUsername.ifBlank { "@nickname" }) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("mention_nickname_input")
                        )
                    }
                    SettingsWordListEditor(
                        title = s.setKeywordsName,
                        description = s.setKeywordsDesc,
                        hint = s.addWordHint,
                        words = keywords.map { it.term to Color(prefs.mentionHighlightColor.hex) },
                        onAdd = onAddKeyword,
                        onRemove = { term ->
                            keywords.firstOrNull { it.term == term }?.let { onDeleteKeyword(it.id) }
                        },
                        testTag = "highlight_keywords"
                    )
                    SettingsSwitchRow(
                        title = s.setCaseSensitiveLabel,
                        description = s.setCaseSensitiveDesc,
                        checked = prefs.mentionCaseSensitive,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(mentionCaseSensitive = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setWholeWordLabel,
                        description = s.setWholeWordDesc,
                        checked = prefs.mentionWholeWordOnly,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(mentionWholeWordOnly = v) } }
                    )

                    SettingsSectionHeader(s.subAlertsDelivery)
                    SettingsChipChoiceRow(
                        title = s.setHighlightColorName,
                        description = s.setHighlightColorDesc,
                        options = listOf(
                            MentionHighlightColor.KICK_GREEN to s.colorKickGreen,
                            MentionHighlightColor.AMBER to s.colorAmber,
                            MentionHighlightColor.CYAN to s.colorCyan,
                            MentionHighlightColor.PURPLE to s.colorPurple
                        ),
                        selected = prefs.mentionHighlightColor,
                        onSelect = { c -> onUpdatePrefs { it.copy(mentionHighlightColor = c) } },
                        swatchColor = { Color(it.hex) }
                    )
                    SettingsSwitchRow(
                        title = s.setMentionSoundName,
                        description = s.setMentionSoundDesc,
                        checked = prefs.mentionSoundEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(mentionSoundEnabled = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setMentionVibrateName,
                        description = s.setMentionVibrateDesc,
                        checked = prefs.mentionVibrateEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(mentionVibrateEnabled = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setMentionBgNotifName,
                        description = s.setMentionBgNotifDesc,
                        checked = prefs.mentionBackgroundNotification,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(mentionBackgroundNotification = v) } }
                    )
                }
            }

            // Multistream
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.Tab,
                    title = s.catMultistream,
                    subtitle = s.catMultistreamSub,
                    expanded = expandedCat == "multistream",
                    onToggle = { toggle("multistream") },
                    testTag = "settings_cat_multistream"
                ) {
                    SettingsChipChoiceRow(
                        title = s.setTabAutoHideName,
                        description = s.setTabAutoHideDesc,
                        options = listOf(0 to s.alwaysVisible, 3 to "3 s", 5 to "5 s", 8 to "8 s"),
                        selected = prefs.tabBarAutoHideSeconds,
                        onSelect = { sec -> onUpdatePrefs { it.copy(tabBarAutoHideSeconds = sec) } }
                    )
                    SettingsSwitchRow(
                        title = s.setSwipeTabsName,
                        description = s.setSwipeTabsDesc,
                        checked = prefs.swipeToSwitchTabsEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(swipeToSwitchTabsEnabled = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setKeepBgChatsName,
                        description = s.setKeepBgChatsDesc,
                        checked = prefs.keepBackgroundTabChatsConnected,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(keepBackgroundTabChatsConnected = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setTabBadgesName,
                        description = s.setTabBadgesDesc,
                        checked = prefs.showTabBadges,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(showTabBadges = v) } }
                    )
                    SettingsSliderRow(
                        title = s.setMaxTabsName,
                        description = s.setMaxTabsDesc,
                        valueLabel = "${prefs.maxMultistreamTabs}",
                        value = prefs.maxMultistreamTabs.toFloat(),
                        range = 2f..6f,
                        steps = 3,
                        onValueChange = { v -> onUpdatePrefs { it.copy(maxMultistreamTabs = v.toInt()) } }
                    )
                }
            }

            // ── Group 3: System & Account ────────────────────────────────
            item { SettingsGroupHeading(s.settingsGroupSystem) }

            // Performance & Memory
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.Memory,
                    title = s.catPerformance,
                    subtitle = s.catPerformanceSub,
                    expanded = expandedCat == "performance",
                    onToggle = { toggle("performance") },
                    testTag = "settings_cat_performance"
                ) {
                    SettingsSectionHeader(s.subPerfHistory, showTopDivider = false)
                    SettingsChipChoiceRow(
                        title = s.setMaxMessagesName,
                        description = s.setMaxMessagesDesc,
                        options = listOf(250, 500, 1000, 2000, 5000, 10000).map { it to "$it" },
                        selected = prefs.maxChatMessagesPerChannel,
                        onSelect = { n -> onUpdatePrefs { it.copy(maxChatMessagesPerChannel = n) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setRetentionName,
                        description = s.setRetentionDesc,
                        options = listOf(
                            RetentionDuration.SESSION to s.retSession,
                            RetentionDuration.ONE_HOUR to s.ret1h,
                            RetentionDuration.SIX_HOURS to s.ret6h,
                            RetentionDuration.ONE_DAY to s.ret24h,
                            RetentionDuration.SEVEN_DAYS to s.ret7d,
                            RetentionDuration.FOREVER to s.retForever
                        ),
                        selected = prefs.chatRetentionDuration,
                        onSelect = { r -> onUpdatePrefs { it.copy(chatRetentionDuration = r) } }
                    )
                    SettingsSwitchRow(
                        title = s.setProtectImpName,
                        description = s.setProtectImpDesc,
                        checked = prefs.protectMentionsAndModFromPrune,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(protectMentionsAndModFromPrune = v) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setBatchName,
                        description = s.setBatchDesc,
                        options = listOf(0 to s.batchRealtime, 150 to "150 ms", 300 to "300 ms"),
                        selected = prefs.chatBatchIntervalMs,
                        onSelect = { b -> onUpdatePrefs { it.copy(chatBatchIntervalMs = b) } }
                    )

                    SettingsSectionHeader(s.subPerfVideo)
                    SettingsSwitchRow(
                        title = s.setHwDecodeName,
                        description = s.setHwDecodeDesc,
                        checked = prefs.hardwareDecodingEnabled,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(hardwareDecodingEnabled = v) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setHlsBufferName,
                        description = s.setHlsBufferDesc,
                        options = listOf(
                            HlsBufferProfile.LOW_LATENCY to s.bufLow,
                            HlsBufferProfile.BALANCED to s.bufBalanced,
                            HlsBufferProfile.STABLE to s.bufStable
                        ),
                        selected = prefs.hlsBufferProfile,
                        onSelect = { p -> onUpdatePrefs { it.copy(hlsBufferProfile = p) } }
                    )
                    SettingsSwitchRow(
                        title = s.setAnimEmotesName,
                        description = s.setAnimEmotesDesc,
                        checked = prefs.animateEmotes,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(animateEmotes = v) } }
                    )
                    SettingsSwitchRow(
                        title = s.setBatterySaverName,
                        description = s.setBatterySaverDesc,
                        checked = prefs.batterySaverMode,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(batterySaverMode = v) } }
                    )

                    SettingsSectionHeader(s.subPerfCache)
                    SettingsSliderRow(
                        title = s.setCacheSizeName,
                        description = s.setCacheSizeDesc,
                        valueLabel = "${prefs.maxImageCacheMb} MB",
                        value = prefs.maxImageCacheMb.toFloat(),
                        range = 25f..500f,
                        onValueChange = { v -> onUpdatePrefs { it.copy(maxImageCacheMb = v.toInt()) } }
                    )
                    OutlinedButton(
                        onClick = onClearCache,
                        modifier = Modifier.fillMaxWidth().testTag("clear_cache_btn")
                    ) {
                        Text(s.clearCacheBtn)
                    }
                }
            }

            // Account & Privacy
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.AccountCircle,
                    title = s.catAccount,
                    subtitle = s.catAccountSub,
                    expanded = expandedCat == "account",
                    onToggle = { toggle("account") },
                    testTag = "settings_cat_account"
                ) {
                    SettingsSectionHeader(s.subAccountKick, showTopDivider = false)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isSignedIn) "${s.setKickAccountDescConnected} ${prefs.kickUsername.ifBlank { "Kick" }}"
                            else s.setKickAccountDescDisconnected,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isSignedIn) {
                            OutlinedButton(onClick = onSignOutKick, modifier = Modifier.fillMaxWidth()) {
                                Text(s.signOutKick)
                            }
                        } else {
                            Button(
                                onClick = onSignInKick,
                                colors = ButtonDefaults.buttonColors(containerColor = KickGreen, contentColor = OnKickGreen),
                                modifier = Modifier.fillMaxWidth().testTag("settings_kick_signin_btn")
                            ) {
                                Text(s.signInKick)
                            }
                        }
                    }

                    SettingsSectionHeader(s.subAccountData)
                    SettingsSwitchRow(
                        title = s.setSaveHistoryName,
                        description = s.setSaveHistoryDesc,
                        checked = prefs.saveWatchHistory,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(saveWatchHistory = v) } }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onClearHistory, modifier = Modifier.weight(1f)) {
                            Text(s.clearHistoryBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onClearBookmarks, modifier = Modifier.weight(1f)) {
                            Text(s.clearBookmarksBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(onClick = onClearFavorites, modifier = Modifier.fillMaxWidth()) {
                        Text(s.clearFavoritesBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    SettingsSectionHeader(s.subAccountBackup)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                            Text(s.backupExportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                            Text(s.backupImportBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Connection & Diagnostics
            item {
                SettingsCategoryCard(
                    icon = Icons.Filled.BugReport,
                    title = s.catConnection,
                    subtitle = s.catConnectionSub,
                    expanded = expandedCat == "connection",
                    onToggle = { toggle("connection") },
                    testTag = "settings_cat_connection"
                ) {
                    SettingsSectionHeader(s.subConnReconnect, showTopDivider = false)
                    SettingsSwitchRow(
                        title = s.setAutoReconnectName,
                        description = s.setAutoReconnectDesc,
                        checked = prefs.autoReconnectChat,
                        onCheckedChange = { v -> onUpdatePrefs { it.copy(autoReconnectChat = v) } }
                    )
                    SettingsChipChoiceRow(
                        title = s.setReconnectDelayName,
                        description = s.setReconnectDelayDesc,
                        options = listOf(2, 5, 10, 30).map { it to "$it s" },
                        selected = prefs.reconnectDelaySeconds,
                        enabled = prefs.autoReconnectChat,
                        onSelect = { sec -> onUpdatePrefs { it.copy(reconnectDelaySeconds = sec) } }
                    )

                    SettingsSectionHeader(s.subConnDiagnostics)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.setApiStatusName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isOAuthConfigured) s.apiConfigured else s.apiNotConfigured,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOAuthConfigured) KickGreen else ModAmber
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.setDiagLogName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = s.setDiagLogDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = OledBlack,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (diagnosticLogs.isEmpty()) {
                                    Text(
                                        "—",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    diagnosticLogs.take(12).forEach { entry ->
                                        Text(
                                            text = "${timeFmt.format(Date(entry.timestamp))} [${entry.tag}] ${entry.message}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (entry.isError) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.setAboutName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = s.setAboutDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
