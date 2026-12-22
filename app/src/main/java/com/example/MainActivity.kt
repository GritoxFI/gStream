package com.example

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BackgroundAction
import com.example.data.model.StreamViewMode
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.service.StreamPlaybackService
import com.example.ui.MainViewModel
import com.example.ui.RootDestination
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerMultistreamScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GStreamTheme
import com.example.ui.theme.KickGreen
import com.example.ui.theme.KickGreenContainer
import com.example.ui.theme.OledBlack
import com.example.ui.theme.OnKickGreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val isInPipState = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val strings = remember(prefs.language) { stringsFor(prefs.language) }
            val isInPip by isInPipState.collectAsStateWithLifecycle()

            LaunchedEffect(prefs.autoRotateEnabled) {
                if (prefs.autoRotateEnabled) {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }

            LaunchedEffect(Unit) {
                viewModel.orientationRequest.collect { landscape ->
                    requestedOrientation = if (landscape) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    }
                }
            }

            LaunchedEffect(Unit) {
                viewModel.oauthManager.openBrowserEvents.collect { authUri ->
                    viewModel.oauthManager.openBrowser(this@MainActivity, authUri, inNewTask = false)
                }
            }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                GStreamTheme {
                    GStreamRootApp(
                        viewModel = viewModel,
                        isInPipMode = isInPip,
                        onRequestPip = { tryEnterPip() },
                        onExitApp = { finish() }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setAppForeground(true)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAuthState()
    }

    override fun onStop() {
        super.onStop()
        viewModel.setAppForeground(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
        viewModel.refreshAuthState()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent?.getStringExtra("open_channel_slug")?.takeIf { it.isNotBlank() }?.let { slug ->
            viewModel.openChannel(slug, navigateToPlayer = true)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val prefs = viewModel.preferences.value
        val active = viewModel.activeTab.value
        if (viewModel.currentDestination.value == RootDestination.PLAYER &&
            active != null && active.mode == StreamViewMode.VIDEO && active.isLive
        ) {
            when (prefs.backgroundAction) {
                BackgroundAction.PIP -> tryEnterPip()
                BackgroundAction.AUDIO -> viewModel.setActiveTabMode(StreamViewMode.AUDIO_ONLY)
                BackgroundAction.STOP -> {
                    StreamPlaybackService.instance?.playStream("", "", "", null, StreamViewMode.CHAT_ONLY, false, true, prefs.hlsBufferProfile)
                }
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipState.value = isInPictureInPictureMode
    }

    private fun tryEnterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching { enterPictureInPictureMode(params) }
        }
    }
}

@Composable
private fun GStreamRootApp(
    viewModel: MainViewModel,
    isInPipMode: Boolean,
    onRequestPip: () -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = stringsFor(viewModel.preferences.collectAsStateWithLifecycle().value.language)
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val dest by viewModel.currentDestination.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val keywords by viewModel.keywords.collectAsStateWithLifecycle()
    val tabs by viewModel.tabs.collectAsStateWithLifecycle()
    val activeTabSlug by viewModel.activeTabSlug.collectAsStateWithLifecycle()
    val searchResult by viewModel.searchResult.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearchingChannel.collectAsStateWithLifecycle()
    val searchError by viewModel.searchError.collectAsStateWithLifecycle()
    val chatSearch by viewModel.chatSearch.collectAsStateWithLifecycle()
    val isLandscape by viewModel.isLandscapeMode.collectAsStateWithLifecycle()
    val isChatVisibleInLandscape by viewModel.isChatVisibleInLandscape.collectAsStateWithLifecycle()
    val sleepSeconds by viewModel.sleepSecondsRemaining.collectAsStateWithLifecycle()
    val isSignedIn by viewModel.isSignedIn.collectAsStateWithLifecycle()
    val diagnosticLogs by viewModel.diagnosticLogs.collectAsStateWithLifecycle()

    val player by StreamPlaybackService.playerFlow.collectAsStateWithLifecycle()
    val isBuffering by StreamPlaybackService.isBuffering.collectAsStateWithLifecycle()
    val playerError by StreamPlaybackService.playerError.collectAsStateWithLifecycle()

    val snackbarHost = remember { SnackbarHostState() }
    var showExitConfirm by remember { mutableStateOf(false) }

    // Android 13+ notification runtime permission for background & mention alerts
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // SAF JSON Backup Export & Import
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                snackbarHost.showSnackbar(s.backupDoneToast)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!raw.isNullOrBlank()) viewModel.importBackupJson(raw)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { code ->
            val msg = when {
                code == "MAX_TABS" -> s.maxTabsReached
                code == "BOOKMARK_SAVED" -> s.bookmarkSaved
                code == "HIGHLIGHT_ADDED" -> s.addedHighlightToast
                code == "BLOCKED_ADDED" -> s.addedBlockedToast
                code == "NO_CLIENT_ID" -> s.sendFailedNoClientId
                code == "NEED_SIGN_IN" -> s.chatSignInPrompt
                code == "DATA_CLEARED" -> s.dataClearedToast
                code == "CACHE_CLEARED" -> s.cacheClearedToast
                code == "BACKUP_DONE" -> s.backupDoneToast
                code.startsWith("SEND_FAILED") -> s.sendFailedError
                else -> code
            }
            snackbarHost.showSnackbar(msg)
        }
    }

    BackHandler(enabled = dest != RootDestination.PLAYER && prefs.confirmExit) {
        showExitConfirm = true
    }

    val favSlugs = remember(favorites) { favorites.map { it.slug }.toSet() }
    val handleSignIn: () -> Unit = {
        val launched = viewModel.startKickSignIn(context)
        if (!launched) {
            Toast.makeText(context, s.sendFailedNoClientId, Toast.LENGTH_LONG).show()
        }
    }

    val navItems = listOf(
        Triple(RootDestination.HOME, s.navHome, Icons.Filled.Home to Icons.Outlined.Home),
        Triple(RootDestination.FAVORITES, s.navFavorites, Icons.Filled.Favorite to Icons.Outlined.FavoriteBorder),
        Triple(RootDestination.HISTORY, s.navHistory, Icons.Filled.History to Icons.Filled.History),
        Triple(RootDestination.SETTINGS, s.navSettings, Icons.Filled.Settings to Icons.Outlined.Settings)
    )

    if (dest == RootDestination.PLAYER) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHost) },
            containerColor = OledBlack,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            PlayerMultistreamScreen(
                tabs = tabs,
                activeTabSlug = activeTabSlug,
                favoriteSlugs = favSlugs,
                prefs = prefs,
                player = player,
                isBuffering = isBuffering,
                playerError = playerError,
                sleepSecondsRemaining = sleepSeconds,
                isLandscapeMode = isLandscape,
                isChatVisibleInLandscape = isChatVisibleInLandscape,
                isInPipMode = isInPipMode,
                chatSearch = chatSearch,
                isSignedIn = isSignedIn,
                onSelectTab = viewModel::selectTab,
                onCloseTab = viewModel::closeTab,
                onAddChannel = { slug -> viewModel.openChannel(slug, navigateToPlayer = false, focusTab = true) },
                onSetMode = viewModel::setActiveTabMode,
                onToggleLandscape = viewModel::setLandscape,
                onToggleChatInLandscape = viewModel::toggleChatVisibleInLandscape,
                onEnterPip = onRequestPip,
                onToggleFavorite = { tab ->
                    viewModel.toggleFavorite(tab.channelSlug, tab.displayName, tab.avatarUrl, tab.categoryName, tab.isLive, tab.viewerCount)
                },
                onRefreshTab = viewModel::refreshActiveTab,
                onSelectSleepMinutes = viewModel::startSleepTimer,
                onAddBookmark = viewModel::addBookmark,
                onToggleChatSearch = viewModel::toggleChatSearch,
                onChatSearchQuery = viewModel::updateChatSearchQuery,
                onChatSearchFilter = viewModel::updateChatSearchFilter,
                onChatSearchStep = viewModel::stepChatSearchMatch,
                onSendMessage = viewModel::sendChatMessage,
                onSignInClick = handleSignIn,
                onAddHighlight = viewModel::addHighlightKeyword,
                onAddBlockedWord = viewModel::addBlockedWord,
                onCopiedFeedback = { scope.launch { snackbarHost.showSnackbar(s.copiedToast) } },
                onBack = viewModel::navigateBackFromPlayer,
                modifier = if (isInPipMode) Modifier.fillMaxSize() else Modifier.padding(innerPadding)
            )
        }
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(OledBlack)) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHost) },
                containerColor = OledBlack,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { (itemDest, label, icons) ->
                                val selected = dest == itemDest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(itemDest) },
                                    icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = KickGreen,
                                        selectedTextColor = KickGreen,
                                        indicatorColor = KickGreenContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${itemDest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            navItems.forEach { (itemDest, label, icons) ->
                                val selected = dest == itemDest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(itemDest) },
                                    icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    val contentMod = Modifier.weight(1f).fillMaxSize()
                    when (dest) {
                        RootDestination.HOME -> HomeScreen(
                            favorites = favorites,
                            history = history,
                            bookmarks = bookmarks,
                            openTabs = tabs,
                            searchResult = searchResult,
                            isSearching = isSearching,
                            searchError = searchError,
                            onSearchChannel = viewModel::lookupChannel,
                            onClearSearch = viewModel::clearChannelSearch,
                            onOpenChannel = { slug, mode, openPlayer ->
                                viewModel.openChannel(slug, mode, navigateToPlayer = openPlayer, focusTab = openPlayer)
                            },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onReturnToPlayer = { viewModel.navigateTo(RootDestination.PLAYER) },
                            modifier = contentMod
                        )

                        RootDestination.FAVORITES -> FavoritesScreen(
                            favorites = favorites,
                            onRefresh = viewModel::refreshFavoritesStatus,
                            onOpenChannel = { slug, mode, openPlayer ->
                                viewModel.openChannel(slug, mode, navigateToPlayer = openPlayer, focusTab = openPlayer)
                            },
                            onRemoveFavorite = viewModel::removeFavorite,
                            modifier = contentMod
                        )

                        RootDestination.HISTORY -> HistoryScreen(
                            history = history,
                            bookmarks = bookmarks,
                            onOpenChannel = { slug -> viewModel.openChannel(slug, navigateToPlayer = true) },
                            onDeleteHistory = viewModel::deleteHistoryItem,
                            onDeleteBookmark = viewModel::deleteBookmark,
                            modifier = contentMod
                        )

                        RootDestination.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            keywords = keywords,
                            diagnosticLogs = diagnosticLogs,
                            isSignedIn = isSignedIn,
                            isOAuthConfigured = viewModel.isOAuthConfigured,
                            onUpdatePrefs = viewModel::updatePreferences,
                            onAddKeyword = viewModel::addHighlightKeyword,
                            onDeleteKeyword = viewModel::deleteHighlightKeyword,
                            onAddBlockedWord = viewModel::addBlockedWord,
                            onRemoveBlockedWord = viewModel::removeBlockedWord,
                            onSignInKick = handleSignIn,
                            onSignOutKick = viewModel::signOutKick,
                            onClearHistory = viewModel::clearHistory,
                            onClearBookmarks = viewModel::clearBookmarks,
                            onClearFavorites = viewModel::clearFavorites,
                            onClearCache = viewModel::clearCache,
                            onExportBackup = { exportLauncher.launch("gstream_backup.json") },
                            onImportBackup = { importLauncher.launch(arrayOf("application/json")) },
                            modifier = contentMod
                        )

                        RootDestination.PLAYER -> Unit
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = { Text(s.exitConfirmTitle) },
            text = { Text(s.exitConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.chatManager.stopAll()
                        showExitConfirm = false
                        onExitApp()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KickGreen, contentColor = OnKickGreen)
                ) { Text(s.exitConfirmYes) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text(s.cancel) }
            }
        )
    }
}
