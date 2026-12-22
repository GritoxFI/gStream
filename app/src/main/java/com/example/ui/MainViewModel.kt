package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.GStreamApplication
import com.example.data.db.FavoriteChannelEntity
import com.example.data.db.HighlightKeywordEntity
import com.example.data.db.StreamBookmarkEntity
import com.example.data.db.WatchHistoryEntity
import com.example.data.model.AppPreferences
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSearchFilter
import com.example.data.model.ChatSearchState
import com.example.data.model.DiagnosticLogEntry
import com.example.data.model.KickChannelInfo
import com.example.data.model.MultistreamTab
import com.example.data.model.StartTab
import com.example.data.model.StreamViewMode
import com.example.network.KickApiClient
import com.example.service.OAuthCallbackService
import com.example.service.StreamPlaybackService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RootDestination {
    HOME, FAVORITES, HISTORY, SETTINGS, PLAYER
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as GStreamApplication
    val prefsRepo = app.preferencesRepository
    val libraryRepo = app.libraryRepository
    val chatManager = app.chatSessionManager
    val oauthManager = app.kickOAuthManager
    private val kickApi = app.kickApiClient

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val favorites: StateFlow<List<FavoriteChannelEntity>> = libraryRepo.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<WatchHistoryEntity>> = libraryRepo.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<StreamBookmarkEntity>> = libraryRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val keywords: StateFlow<List<HighlightKeywordEntity>> = libraryRepo.keywords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tabs: StateFlow<List<MultistreamTab>> = chatManager.tabs
    val activeTabSlug: StateFlow<String?> = chatManager.activeTabSlug
    val sleepSecondsRemaining: StateFlow<Int> = chatManager.sleepSecondsRemaining
    val diagnosticLogs: StateFlow<List<DiagnosticLogEntry>> = chatManager.diagnosticLogs

    private val _currentDestination = MutableStateFlow(RootDestination.HOME)
    val currentDestination: StateFlow<RootDestination> = _currentDestination.asStateFlow()

    private val _lastMainDestination = MutableStateFlow(RootDestination.HOME)
    val lastMainDestination: StateFlow<RootDestination> = _lastMainDestination.asStateFlow()

    private val _searchResult = MutableStateFlow<KickChannelInfo?>(null)
    val searchResult: StateFlow<KickChannelInfo?> = _searchResult.asStateFlow()

    private val _isSearchingChannel = MutableStateFlow(false)
    val isSearchingChannel: StateFlow<Boolean> = _isSearchingChannel.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private val _chatSearch = MutableStateFlow(ChatSearchState())
    val chatSearch: StateFlow<ChatSearchState> = _chatSearch.asStateFlow()

    private val _isLandscapeMode = MutableStateFlow(false)
    val isLandscapeMode: StateFlow<Boolean> = _isLandscapeMode.asStateFlow()

    private val _isChatVisibleInLandscape = MutableStateFlow(true)
    val isChatVisibleInLandscape: StateFlow<Boolean> = _isChatVisibleInLandscape.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private val _orientationRequest = MutableSharedFlow<Boolean>(extraBufferCapacity = 2)
    val orientationRequest: SharedFlow<Boolean> = _orientationRequest.asSharedFlow()

    private var appliedInitialTab = false

    private val _isSignedIn = MutableStateFlow(oauthManager.isSignedIn())
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    val isOAuthConfigured: Boolean
        get() = oauthManager.isConfigured

    val activeTab: StateFlow<MultistreamTab?> = combine(tabs, activeTabSlug) { list, slug ->
        list.firstOrNull { it.channelSlug == slug } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            preferences.collect { p ->
                chatManager.updatePreferences(p)
                if (!appliedInitialTab) {
                    appliedInitialTab = true
                    val start = when (p.startTab) {
                        StartTab.HOME -> RootDestination.HOME
                        StartTab.FAVORITES -> RootDestination.FAVORITES
                        StartTab.HISTORY -> RootDestination.HISTORY
                    }
                    _currentDestination.value = start
                    _lastMainDestination.value = start
                }
            }
        }
        viewModelScope.launch {
            keywords.collect { list ->
                chatManager.updateKeywords(list.filter { it.isEnabled }.map { it.term })
            }
        }
        viewModelScope.launch {
            activeTab.collect {
                if (_chatSearch.value.isOpen) recomputeChatSearch()
            }
        }
        viewModelScope.launch {
            oauthManager.authCompletedEvents.collect {
                refreshAuthState()
            }
        }
        viewModelScope.launch {
            oauthManager.authErrors.collect { msg ->
                chatManager.onLog("AUTH", msg, isError = true)
                _toastEvent.tryEmit("AUTH_FAILED:$msg")
            }
        }
    }

    fun navigateTo(destination: RootDestination) {
        if (destination != RootDestination.PLAYER) {
            _lastMainDestination.value = destination
        }
        _currentDestination.value = destination
    }

    fun navigateBackFromPlayer() {
        _isLandscapeMode.value = false
        _orientationRequest.tryEmit(false)
        _currentDestination.value = _lastMainDestination.value
    }

    fun setLandscape(landscape: Boolean) {
        _isLandscapeMode.value = landscape
        _orientationRequest.tryEmit(landscape)
    }

    fun toggleChatVisibleInLandscape() {
        _isChatVisibleInLandscape.update { !it }
    }

    fun lookupChannel(query: String) {
        val slug = KickApiClient.sanitizeSlug(query)
        if (slug.isBlank()) return
        viewModelScope.launch {
            _isSearchingChannel.value = true
            _searchError.value = null
            kickApi.fetchChannel(slug)
                .onSuccess { info ->
                    _searchResult.value = info
                    libraryRepo.updateFavoriteStatus(info)
                }
                .onFailure { err ->
                    _searchError.value = err.message
                    // Salli silti avaus/chat vaikka esihaku estyi väliaikaisesti.
                    _searchResult.value = KickChannelInfo(
                        slug = slug,
                        displayName = slug,
                        fetchError = err.message
                    )
                }
            _isSearchingChannel.value = false
        }
    }

    fun clearChannelSearch() {
        _searchResult.value = null
        _searchError.value = null
    }

    fun openChannel(
        slug: String,
        preferredMode: StreamViewMode? = null,
        navigateToPlayer: Boolean = true,
        focusTab: Boolean = true
    ) {
        val clean = KickApiClient.sanitizeSlug(slug)
        if (clean.isBlank()) return
        ensurePlaybackServiceStarted()
        viewModelScope.launch {
            val result = chatManager.openOrFocusChannel(clean, preferredMode, focusTab)
            result.onSuccess { tab ->
                if (navigateToPlayer) {
                    _currentDestination.value = RootDestination.PLAYER
                    val openLandscape = preferences.value.defaultOrientation.name == "LANDSCAPE"
                    setLandscape(openLandscape)
                }
                if (focusTab) syncPlaybackToTab(tab)
            }.onFailure { err ->
                if (err.message == "MAX_TABS") {
                    _toastEvent.tryEmit("MAX_TABS")
                }
            }
        }
    }

    fun selectTab(slug: String) {
        chatManager.selectTab(slug)
        _chatSearch.value = ChatSearchState()
        tabs.value.firstOrNull { it.channelSlug == slug }?.let { syncPlaybackToTab(it) }
    }

    fun setActiveTabMode(mode: StreamViewMode) {
        val tab = activeTab.value ?: return
        chatManager.setTabMode(tab.channelSlug, mode)
        syncPlaybackToTab(tab.copy(mode = mode))
    }

    fun refreshActiveTab() {
        val slug = activeTab.value?.channelSlug ?: return
        viewModelScope.launch {
            chatManager.refreshTab(slug)
            tabs.value.firstOrNull { it.channelSlug == slug }?.let { syncPlaybackToTab(it) }
        }
    }

    fun closeTab(slug: String) {
        chatManager.closeTab(slug)
        val next = activeTab.value
        if (next != null) {
            syncPlaybackToTab(next)
        } else {
            StreamPlaybackService.playOrQueue(
                channelSlug = "",
                displayName = "",
                title = "",
                playbackUrl = null,
                mode = StreamViewMode.CHAT_ONLY,
                autoPlay = false,
                hwDecode = preferences.value.hardwareDecodingEnabled,
                bufferProfile = preferences.value.hlsBufferProfile
            )
            navigateBackFromPlayer()
        }
    }

    fun syncPlaybackToTab(tab: MultistreamTab) {
        ensurePlaybackServiceStarted()
        val prefs = preferences.value
        StreamPlaybackService.playOrQueue(
            channelSlug = tab.channelSlug,
            displayName = tab.displayName,
            title = tab.streamTitle,
            playbackUrl = tab.playbackUrl,
            mode = tab.mode,
            autoPlay = prefs.autoPlayOnOpen,
            hwDecode = prefs.hardwareDecodingEnabled,
            bufferProfile = prefs.hlsBufferProfile
        )
    }

    private fun ensurePlaybackServiceStarted() {
        val intent = Intent(app, StreamPlaybackService::class.java)
        runCatching { app.startService(intent) }
    }

    fun toggleFavorite(slug: String, displayName: String, avatarUrl: String? = null, category: String = "", isLive: Boolean = false, viewers: Int = 0) {
        viewModelScope.launch {
            libraryRepo.toggleFavorite(slug, displayName, avatarUrl, category, isLive, viewers)
        }
    }

    fun removeFavorite(slug: String) {
        viewModelScope.launch { libraryRepo.removeFavorite(slug) }
    }

    fun refreshFavoritesStatus() {
        viewModelScope.launch {
            favorites.value.forEach { fav ->
                kickApi.fetchChannel(fav.slug).onSuccess { libraryRepo.updateFavoriteStatus(it) }
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { libraryRepo.deleteHistoryItem(id) }
    }

    fun addBookmark(note: String, linkedMessage: ChatMessage? = null) {
        val tab = activeTab.value ?: return
        val elapsedSec = ((System.currentTimeMillis() - tab.sessionStartedAt) / 1000L).coerceAtLeast(0L)
        val hh = elapsedSec / 3600
        val mm = (elapsedSec % 3600) / 60
        val ss = elapsedSec % 60
        val stamp = if (hh > 0) "%d:%02d:%02d".format(hh, mm, ss) else "%02d:%02d".format(mm, ss)
        viewModelScope.launch {
            libraryRepo.addBookmark(
                channelSlug = tab.channelSlug,
                displayName = tab.displayName,
                timestampLabel = stamp,
                note = note.ifBlank { linkedMessage?.content?.take(120) ?: tab.streamTitle },
                linkedMessageId = linkedMessage?.id
            )
            _toastEvent.tryEmit("BOOKMARK_SAVED")
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch { libraryRepo.deleteBookmark(id) }
    }

    fun sendChatMessage(content: String, replyToMessageId: String? = null) {
        val tab = activeTab.value ?: return
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return

        val token = oauthManager.getAccessToken()
        if (token.isNullOrBlank()) {
            _toastEvent.tryEmit(if (oauthManager.isConfigured) "NEED_SIGN_IN" else "NO_CLIENT_ID")
            return
        }
        viewModelScope.launch {
            kickApi.sendOfficialChatMessage(token, tab.broadcasterId, trimmed, replyToMessageId)
                .onSuccess {
                    chatManager.appendLocalSentMessage(tab.channelSlug, preferences.value.kickUsername, trimmed)
                }
                .onFailure {
                    _toastEvent.tryEmit("SEND_FAILED:${it.message}")
                }
        }
    }

    fun startKickSignIn(context: Context): Boolean {
        val authUri = oauthManager.prepareAuthUri() ?: return false
        OAuthCallbackService.start(app, authUri)
        return true
    }

    fun refreshAuthState() {
        val signedIn = oauthManager.isSignedIn()
        _isSignedIn.value = signedIn
        if (signedIn && preferences.value.kickUsername.isBlank()) {
            val token = oauthManager.getAccessToken() ?: return
            viewModelScope.launch {
                val name = kickApi.fetchAuthenticatedUsername(token)
                if (!name.isNullOrBlank()) {
                    updatePreferences { it.copy(kickUsername = name) }
                }
            }
        }
    }

    fun handleOAuthRedirect(uri: Uri) {
        viewModelScope.launch {
            oauthManager.handleRedirect(uri).onSuccess { token ->
                val name = kickApi.fetchAuthenticatedUsername(token)
                if (!name.isNullOrBlank()) {
                    updatePreferences { it.copy(kickUsername = name) }
                }
                _isSignedIn.value = true
                chatManager.onLog("AUTH", "Signed in as ${name ?: "Kick user"}")
            }.onFailure { err ->
                chatManager.onLog("AUTH", "OAuth failed: ${err.message}", isError = true)
                _toastEvent.tryEmit("AUTH_FAILED:${err.message}")
            }
        }
    }

    fun signOutKick() {
        OAuthCallbackService.stop(app)
        oauthManager.signOut()
        _isSignedIn.value = false
        updatePreferences { it.copy(kickUsername = "") }
    }

    override fun onCleared() {
        oauthManager.stopCallbackServer()
        super.onCleared()
    }

    // Chat Search
    fun toggleChatSearch(open: Boolean) {
        if (!open) {
            _chatSearch.value = ChatSearchState()
        } else {
            _chatSearch.update { it.copy(isOpen = true) }
            recomputeChatSearch()
        }
    }

    fun updateChatSearchQuery(query: String) {
        _chatSearch.update { it.copy(query = query, currentMatchIndex = 0) }
        recomputeChatSearch()
    }

    fun updateChatSearchFilter(filter: ChatSearchFilter) {
        _chatSearch.update { it.copy(filter = filter, currentMatchIndex = 0) }
        recomputeChatSearch()
    }

    fun stepChatSearchMatch(delta: Int) {
        _chatSearch.update { state ->
            if (state.matchIds.isEmpty()) return@update state
            val next = (state.currentMatchIndex + delta + state.matchIds.size) % state.matchIds.size
            state.copy(currentMatchIndex = next)
        }
    }

    fun recomputeChatSearch() {
        val state = _chatSearch.value
        val tab = activeTab.value ?: return
        if (!state.isOpen) return

        val q = state.query.trim().lowercase().removePrefix("@")
        val matches = tab.messages.filter { msg ->
            val filterOk = when (state.filter) {
                ChatSearchFilter.ALL -> true
                ChatSearchFilter.MENTIONS -> msg.isMention
                ChatSearchFilter.DELETED -> msg.moderationStatus != com.example.data.model.ModerationStatus.ACTIVE
                ChatSearchFilter.BACKGROUND -> msg.receivedInBackground
            }
            val queryOk = if (q.isEmpty()) true else {
                msg.content.lowercase().contains(q) || msg.senderName.lowercase().contains(q)
            }
            filterOk && queryOk
        }.map { it.id }

        _chatSearch.update {
            it.copy(
                matchIds = matches,
                currentMatchIndex = if (matches.isEmpty()) 0 else it.currentMatchIndex.coerceIn(0, matches.lastIndex)
            )
        }
    }

    // Settings updates
    fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        viewModelScope.launch { prefsRepo.update(transform) }
    }

    fun addHighlightKeyword(term: String) {
        viewModelScope.launch {
            libraryRepo.addKeyword(term)
            _toastEvent.tryEmit("HIGHLIGHT_ADDED")
        }
    }

    fun toggleHighlightKeyword(id: Long, enabled: Boolean) {
        viewModelScope.launch { libraryRepo.setKeywordEnabled(id, enabled) }
    }

    fun deleteHighlightKeyword(id: Long) {
        viewModelScope.launch { libraryRepo.deleteKeyword(id) }
    }

    fun addBlockedWord(word: String) {
        val clean = word.trim()
        if (clean.isEmpty()) return
        updatePreferences { it.copy(blockedWords = it.blockedWords + clean) }
        _toastEvent.tryEmit("BLOCKED_ADDED")
    }

    fun removeBlockedWord(word: String) {
        updatePreferences { it.copy(blockedWords = it.blockedWords - word) }
    }

    fun startSleepTimer(minutes: Int) {
        chatManager.startSleepTimer(minutes)
    }

    fun clearHistory() {
        viewModelScope.launch {
            libraryRepo.clearHistory()
            _toastEvent.tryEmit("DATA_CLEARED")
        }
    }

    fun clearBookmarks() {
        viewModelScope.launch {
            libraryRepo.clearBookmarks()
            _toastEvent.tryEmit("DATA_CLEARED")
        }
    }

    fun clearFavorites() {
        viewModelScope.launch {
            libraryRepo.clearFavorites()
            _toastEvent.tryEmit("DATA_CLEARED")
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            libraryRepo.clearPersistedChat()
            runCatching { app.cacheDir.deleteRecursively() }
            _toastEvent.tryEmit("CACHE_CLEARED")
        }
    }

    suspend fun exportBackupJson(): String = libraryRepo.exportBackupJson()

    fun importBackupJson(raw: String) {
        viewModelScope.launch {
            libraryRepo.importBackupJson(raw).onSuccess {
                _toastEvent.tryEmit("BACKUP_DONE")
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        chatManager.setAppForeground(inForeground)
    }
}
