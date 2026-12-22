package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.AppPreferences
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSearchFilter
import com.example.data.model.ChatSearchState
import com.example.data.model.LandscapeChatSide
import com.example.data.model.MultistreamTab
import com.example.data.model.StreamViewMode
import com.example.i18n.appStrings
import com.example.ui.components.AddBookmarkDialog
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.SleepTimerDialog
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatDuration
import com.example.ui.theme.KickGreen
import com.example.ui.theme.KickGreenContainer
import com.example.ui.theme.ModAmber
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnKickGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PlayerMultistreamScreen(
    tabs: List<MultistreamTab>,
    activeTabSlug: String?,
    favoriteSlugs: Set<String>,
    prefs: AppPreferences,
    player: ExoPlayer?,
    isBuffering: Boolean,
    playerError: String?,
    sleepSecondsRemaining: Int,
    isLandscapeMode: Boolean,
    isChatVisibleInLandscape: Boolean,
    isInPipMode: Boolean,
    chatSearch: ChatSearchState,
    isSignedIn: Boolean,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onAddChannel: (String) -> Unit,
    onSetMode: (StreamViewMode) -> Unit,
    onToggleLandscape: (Boolean) -> Unit,
    onToggleChatInLandscape: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleFavorite: (MultistreamTab) -> Unit,
    onRefreshTab: () -> Unit,
    onSelectSleepMinutes: (Int) -> Unit,
    onAddBookmark: (String, ChatMessage?) -> Unit,
    onToggleChatSearch: (Boolean) -> Unit,
    onChatSearchQuery: (String) -> Unit,
    onChatSearchFilter: (ChatSearchFilter) -> Unit,
    onChatSearchStep: (Int) -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onSignInClick: () -> Unit,
    onAddHighlight: (String) -> Unit,
    onAddBlockedWord: (String) -> Unit,
    onCopiedFeedback: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    BackHandler {
        if (isLandscapeMode) onToggleLandscape(false) else onBack()
    }

    // Pidä näyttö päällä asetuksen mukaan
    DisposableEffect(prefs.keepScreenOn) {
        view.keepScreenOn = prefs.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    var showTabBar by remember { mutableStateOf(true) }
    var lastTabInteraction by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAddTabDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showBookmarkDialog by remember { mutableStateOf(false) }
    var bookmarkMessage by remember { mutableStateOf<ChatMessage?>(null) }

    // Automaattinen välilehtipalkin piilotus
    LaunchedEffect(showTabBar, lastTabInteraction, prefs.tabBarAutoHideSeconds, tabs.size) {
        val hideSec = prefs.tabBarAutoHideSeconds
        if (showTabBar && hideSec > 0 && tabs.isNotEmpty()) {
            delay(hideSec * 1000L)
            showTabBar = false
        }
    }

    val activeTab = tabs.firstOrNull { it.channelSlug == activeTabSlug } ?: tabs.firstOrNull()
    if (activeTab == null) {
        Box(modifier = modifier.fillMaxSize().background(OledBlack), contentAlignment = Alignment.Center) {
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = KickGreen, contentColor = OnKickGreen)) {
                Text(s.navHome)
            }
        }
        return
    }

    val hasHiddenMention = tabs.any { it.channelSlug != activeTab.channelSlug && it.unreadMentionCount > 0 }

    // PiP-tila näyttää puhtaasti videopinnan
    if (isInPipMode) {
        Box(modifier = Modifier.fillMaxSize().background(OledBlack)) {
            VideoSurfaceArea(
                tab = activeTab,
                player = player,
                isBuffering = isBuffering,
                playerError = playerError,
                swipeGestures = false,
                onRetry = onRefreshTab,
                onTapSurface = {}
            )
        }
        return
    }

    val activeIndex = tabs.indexOfFirst { it.channelSlug == activeTab.channelSlug }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = activeIndex) { tabs.size }

    LaunchedEffect(activeIndex) {
        if (pagerState.currentPage != activeIndex && activeIndex in 0 until tabs.size) {
            pagerState.animateScrollToPage(activeIndex)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        val slug = tabs.getOrNull(pagerState.currentPage)?.channelSlug
        if (slug != null && slug != activeTab.channelSlug) {
            onSelectTab(slug)
            showTabBar = true
            lastTabInteraction = System.currentTimeMillis()
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(OledBlack)) {
        val useSplit = isLandscapeMode || maxWidth >= 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Auto-hiding Multistream Tab Bar
            AnimatedVisibility(
                visible = showTabBar,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.navHome)
                        }
                        Row(
                            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEach { tab ->
                                val selected = tab.channelSlug == activeTab.channelSlug
                                Surface(
                                    onClick = {
                                        onSelectTab(tab.channelSlug)
                                        lastTabInteraction = System.currentTimeMillis()
                                    },
                                    color = if (selected) KickGreenContainer else MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            selected -> KickGreen
                                            tab.unreadMentionCount > 0 -> ModAmber
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier.testTag("stream_tab_${tab.channelSlug}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (tab.isLive) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                                        )
                                        Text(
                                            text = tab.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) KickGreen else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (prefs.showTabBadges && !selected) {
                                            if (tab.unreadMentionCount > 0) {
                                                Surface(color = ModAmber, shape = CircleShape) {
                                                    Text(
                                                        text = "@${tab.unreadMentionCount}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = OledBlack,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            } else if (tab.unreadCount > 0) {
                                                Text(
                                                    text = if (tab.unreadCount > 99) "99+" else "${tab.unreadCount}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = KickGreen
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onCloseTab(tab.channelSlug) },
                                            modifier = Modifier.testTag("close_tab_${tab.channelSlug}")
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = s.closeTab, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                showAddTabDialog = true
                                lastTabInteraction = System.currentTimeMillis()
                            },
                            modifier = Modifier.testTag("add_multistream_tab_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = s.addTab, tint = KickGreen)
                        }
                    }
                }
            }

            // Thin reveal handle when tab bar is hidden (pulses amber if another tab has a mention!)
            if (!showTabBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (hasHiddenMention) ModAmber.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable {
                            showTabBar = true
                            lastTabInteraction = System.currentTimeMillis()
                        }
                        .padding(vertical = 4.dp)
                        .testTag("reveal_tabs_handle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (hasHiddenMention) 64.dp else 40.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (hasHiddenMention) ModAmber else MaterialTheme.colorScheme.outline)
                    )
                }
            }

            // Main Split / Stacked Body
            if (useSplit) {
                val chatFraction = (prefs.landscapeChatWidthPercent.coerceIn(25, 40)) / 100f
                val videoFraction = 1f - chatFraction
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val chatContent: @Composable () -> Unit = {
                        Box(modifier = Modifier.weight(chatFraction).fillMaxHeight()) {
                            SwipeableChatContainer(
                                tabs = tabs,
                                pagerState = pagerState,
                                swipeEnabled = prefs.swipeToSwitchTabsEnabled && tabs.size > 1,
                                prefs = prefs,
                                chatSearch = chatSearch,
                                isSignedIn = isSignedIn,
                                onToggleChatSearch = onToggleChatSearch,
                                onChatSearchQuery = onChatSearchQuery,
                                onChatSearchFilter = onChatSearchFilter,
                                onChatSearchStep = onChatSearchStep,
                                onSendMessage = onSendMessage,
                                onSignInClick = onSignInClick,
                                onAddHighlight = onAddHighlight,
                                onAddBlockedWord = onAddBlockedWord,
                                onBookmarkMessage = {
                                    bookmarkMessage = it
                                    showBookmarkDialog = true
                                },
                                onCopiedFeedback = onCopiedFeedback
                            )
                        }
                    }

                    val playerContent: @Composable () -> Unit = {
                        Column(modifier = Modifier.weight(if (isChatVisibleInLandscape) videoFraction else 1f).fillMaxHeight()) {
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                VideoSurfaceArea(
                                    tab = activeTab,
                                    player = player,
                                    isBuffering = isBuffering,
                                    playerError = playerError,
                                    swipeGestures = prefs.swipeGesturesEnabled,
                                    onRetry = onRefreshTab,
                                    onTapSurface = {
                                        showTabBar = !showTabBar
                                        lastTabInteraction = System.currentTimeMillis()
                                    }
                                )
                            }
                            PlayerActionToolbar(
                                tab = activeTab,
                                isFavorite = activeTab.channelSlug in favoriteSlugs,
                                isLandscape = true,
                                isChatVisibleInLandscape = isChatVisibleInLandscape,
                                sleepSecondsRemaining = sleepSecondsRemaining,
                                onSetMode = onSetMode,
                                onToggleLandscape = { onToggleLandscape(false) },
                                onToggleChatVisible = onToggleChatInLandscape,
                                onEnterPip = onEnterPip,
                                onToggleFavorite = { onToggleFavorite(activeTab) },
                                onOpenSleepTimer = { showSleepDialog = true },
                                onOpenBookmark = {
                                    bookmarkMessage = null
                                    showBookmarkDialog = true
                                }
                            )
                        }
                    }

                    if (isChatVisibleInLandscape && prefs.landscapeChatSide == LandscapeChatSide.LEFT) {
                        chatContent()
                        playerContent()
                    } else {
                        playerContent()
                        if (isChatVisibleInLandscape) chatContent()
                    }
                }
            } else {
                // Default Portrait Layout: 16:9 Stream on top, Action Bar, Chat below
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (activeTab.mode != StreamViewMode.CHAT_ONLY) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(OledBlack)
                        ) {
                            VideoSurfaceArea(
                                tab = activeTab,
                                player = player,
                                isBuffering = isBuffering,
                                playerError = playerError,
                                swipeGestures = prefs.swipeGesturesEnabled,
                                onRetry = onRefreshTab,
                                onTapSurface = {
                                    showTabBar = !showTabBar
                                    lastTabInteraction = System.currentTimeMillis()
                                }
                            )
                        }
                    }

                    PlayerActionToolbar(
                        tab = activeTab,
                        isFavorite = activeTab.channelSlug in favoriteSlugs,
                        isLandscape = false,
                        isChatVisibleInLandscape = true,
                        sleepSecondsRemaining = sleepSecondsRemaining,
                        onSetMode = onSetMode,
                        onToggleLandscape = { onToggleLandscape(true) },
                        onToggleChatVisible = {},
                        onEnterPip = onEnterPip,
                        onToggleFavorite = { onToggleFavorite(activeTab) },
                        onOpenSleepTimer = { showSleepDialog = true },
                        onOpenBookmark = {
                            bookmarkMessage = null
                            showBookmarkDialog = true
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        SwipeableChatContainer(
                            tabs = tabs,
                            pagerState = pagerState,
                            swipeEnabled = prefs.swipeToSwitchTabsEnabled && tabs.size > 1,
                            prefs = prefs,
                            chatSearch = chatSearch,
                            isSignedIn = isSignedIn,
                            onToggleChatSearch = onToggleChatSearch,
                            onChatSearchQuery = onChatSearchQuery,
                            onChatSearchFilter = onChatSearchFilter,
                            onChatSearchStep = onChatSearchStep,
                            onSendMessage = onSendMessage,
                            onSignInClick = onSignInClick,
                            onAddHighlight = onAddHighlight,
                            onAddBlockedWord = onAddBlockedWord,
                            onBookmarkMessage = {
                                bookmarkMessage = it
                                showBookmarkDialog = true
                            },
                            onCopiedFeedback = onCopiedFeedback
                        )
                    }
                }
            }
        }
    }

    if (showAddTabDialog) {
        var newSlug by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTabDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text(s.addTab, style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = newSlug,
                    onValueChange = { newSlug = it },
                    placeholder = { Text(s.searchChannelHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_tab_slug_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSlug.isNotBlank()) {
                            onAddChannel(newSlug)
                            showAddTabDialog = false
                            lastTabInteraction = System.currentTimeMillis()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KickGreen, contentColor = OnKickGreen)
                ) { Text(s.openStream) }
            },
            dismissButton = { TextButton(onClick = { showAddTabDialog = false }) { Text(s.cancel) } }
        )
    }

    if (showSleepDialog) {
        SleepTimerDialog(
            remainingSeconds = sleepSecondsRemaining,
            onSelectMinutes = onSelectSleepMinutes,
            onDismiss = { showSleepDialog = false }
        )
    }

    if (showBookmarkDialog) {
        AddBookmarkDialog(
            initialNote = bookmarkMessage?.content?.take(80).orEmpty(),
            onConfirm = { note ->
                onAddBookmark(note, bookmarkMessage)
                showBookmarkDialog = false
                bookmarkMessage = null
            },
            onDismiss = {
                showBookmarkDialog = false
                bookmarkMessage = null
            }
        )
    }
}

@Composable
private fun SwipeableChatContainer(
    tabs: List<MultistreamTab>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    swipeEnabled: Boolean,
    prefs: AppPreferences,
    chatSearch: ChatSearchState,
    isSignedIn: Boolean,
    onToggleChatSearch: (Boolean) -> Unit,
    onChatSearchQuery: (String) -> Unit,
    onChatSearchFilter: (ChatSearchFilter) -> Unit,
    onChatSearchStep: (Int) -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onSignInClick: () -> Unit,
    onAddHighlight: (String) -> Unit,
    onAddBlockedWord: (String) -> Unit,
    onBookmarkMessage: (ChatMessage) -> Unit,
    onCopiedFeedback: () -> Unit
) {
    HorizontalPager(
        state = pagerState,
        userScrollEnabled = swipeEnabled && !chatSearch.isOpen,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val tab = tabs[page]
        ChatPanel(
            tab = tab,
            prefs = prefs,
            searchState = chatSearch,
            isSignedIn = isSignedIn,
            onToggleSearch = onToggleChatSearch,
            onSearchQueryChange = onChatSearchQuery,
            onSearchFilterChange = onChatSearchFilter,
            onSearchStep = onChatSearchStep,
            onSendMessage = onSendMessage,
            onSignInClick = onSignInClick,
            onAddHighlight = onAddHighlight,
            onAddBlockedWord = onAddBlockedWord,
            onBookmarkMessage = onBookmarkMessage,
            onCopiedFeedback = onCopiedFeedback
        )
    }
}

@Composable
private fun VideoSurfaceArea(
    tab: MultistreamTab,
    player: ExoPlayer?,
    isBuffering: Boolean,
    playerError: String?,
    swipeGestures: Boolean,
    onRetry: () -> Unit,
    onTapSurface: () -> Unit
) {
    val s = appStrings
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val gestureMod = if (swipeGestures && tab.mode == StreamViewMode.VIDEO) {
        Modifier.pointerInput(tab.channelSlug) {
            detectVerticalDragGestures { change, dragAmount ->
                val isLeft = change.position.x < size.width / 2f
                val delta = -dragAmount / size.height.coerceAtLeast(1)
                if (isLeft && activity != null) {
                    val attrs = activity.window.attributes
                    val cur = if (attrs.screenBrightness < 0f) 0.5f else attrs.screenBrightness
                    attrs.screenBrightness = (cur + delta).coerceIn(0.05f, 1f)
                    activity.window.attributes = attrs
                } else {
                    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    val step = if (delta > 0.04f) 1 else if (delta < -0.04f) -1 else 0
                    if (step != 0) {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (cur + step).coerceIn(0, max), 0)
                    }
                }
            }
        }
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
            .clickable { onTapSurface() }
            .then(gestureMod)
    ) {
        when {
            tab.mode == StreamViewMode.AUDIO_ONLY -> {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_oled_wave),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0x99000000), Color(0xDD000000)))
                    )
                )
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = KickGreen, modifier = Modifier.size(44.dp))
                    Text(s.audioOnlyHeadline, style = MaterialTheme.typography.titleMedium, color = KickGreen)
                    Text(
                        text = tab.displayName + if (tab.viewerCount > 0) " · ${formatCompactCount(tab.viewerCount)}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            !tab.isLive || tab.playbackUrl.isNullOrBlank() -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = playerError ?: tab.statusNote ?: s.channelOfflineNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = KickGreen, contentColor = OnKickGreen),
                        modifier = Modifier.testTag("player_retry_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.retry)
                    }
                }
            }

            player != null -> {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = true
                            this.player = player
                            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        }
                    },
                    update = { pv -> if (pv.player != player) pv.player = player },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (isBuffering && tab.mode == StreamViewMode.VIDEO && tab.isLive) {
            CircularProgressIndicator(
                color = KickGreen,
                modifier = Modifier.align(Alignment.Center).size(36.dp)
            )
        }
    }
}

@Composable
private fun PlayerActionToolbar(
    tab: MultistreamTab,
    isFavorite: Boolean,
    isLandscape: Boolean,
    isChatVisibleInLandscape: Boolean,
    sleepSecondsRemaining: Int,
    onSetMode: (StreamViewMode) -> Unit,
    onToggleLandscape: () -> Unit,
    onToggleChatVisible: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenBookmark: () -> Unit
) {
    val s = appStrings
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LiveBadgePill(
                label = if (tab.isLive) s.liveBadge else s.offline,
                isLive = tab.isLive
            )
            if (tab.isLive && tab.viewerCount > 0) {
                Text(
                    text = formatCompactCount(tab.viewerCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = KickGreen,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            if (sleepSecondsRemaining > 0) {
                Text(
                    text = formatDuration(sleepSecondsRemaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = ModAmber,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            Spacer(Modifier.width(4.dp))

            // Mode switch: Video / Audio / Chat-only
            IconButton(
                onClick = { onSetMode(StreamViewMode.VIDEO) },
                modifier = Modifier.testTag("mode_video_btn")
            ) {
                Icon(
                    Icons.Filled.Videocam,
                    contentDescription = s.modeVideo,
                    tint = if (tab.mode == StreamViewMode.VIDEO) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onSetMode(StreamViewMode.AUDIO_ONLY) },
                modifier = Modifier.testTag("mode_audio_btn")
            ) {
                Icon(
                    Icons.Filled.Headphones,
                    contentDescription = s.modeAudio,
                    tint = if (tab.mode == StreamViewMode.AUDIO_ONLY) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onSetMode(StreamViewMode.CHAT_ONLY) },
                modifier = Modifier.testTag("mode_chat_only_btn")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Chat,
                    contentDescription = s.modeChatOnly,
                    tint = if (tab.mode == StreamViewMode.CHAT_ONLY) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleLandscape,
                modifier = Modifier.testTag("rotate_orientation_btn")
            ) {
                Icon(
                    Icons.Filled.ScreenRotation,
                    contentDescription = if (isLandscape) s.rotatePortrait else s.rotateLandscape,
                    tint = if (isLandscape) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isLandscape) {
                IconButton(
                    onClick = onToggleChatVisible,
                    modifier = Modifier.testTag("toggle_landscape_chat_btn")
                ) {
                    Icon(
                        Icons.Filled.ChatBubbleOutline,
                        contentDescription = if (isChatVisibleInLandscape) s.hideChat else s.showChat,
                        tint = if (isChatVisibleInLandscape) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (tab.mode != StreamViewMode.CHAT_ONLY) {
                IconButton(onClick = onEnterPip, modifier = Modifier.testTag("enter_pip_btn")) {
                    Icon(Icons.Filled.PictureInPictureAlt, contentDescription = s.pipMode)
                }
            }
            IconButton(onClick = onOpenBookmark, modifier = Modifier.testTag("add_bookmark_btn")) {
                Icon(Icons.Filled.BookmarkAdd, contentDescription = s.addBookmarkTitle)
            }
            IconButton(onClick = onOpenSleepTimer, modifier = Modifier.testTag("sleep_timer_btn")) {
                Icon(
                    Icons.Filled.NightlightRound,
                    contentDescription = s.sleepTimer,
                    tint = if (sleepSecondsRemaining > 0) ModAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("player_favorite_btn")) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = s.navFavorites,
                    tint = if (isFavorite) KickGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
