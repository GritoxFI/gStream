package com.example

import android.app.Application
import com.example.chat.ChatSessionManager
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.data.prefs.SecureTokenStore
import com.example.data.repository.LibraryRepository
import com.example.network.KickApiClient
import com.example.network.KickOAuthManager

class GStreamApplication : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var libraryRepository: LibraryRepository
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var tokenStore: SecureTokenStore
        private set
    lateinit var kickApiClient: KickApiClient
        private set
    lateinit var kickOAuthManager: KickOAuthManager
        private set
    lateinit var chatSessionManager: ChatSessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        libraryRepository = LibraryRepository(database)
        preferencesRepository = PreferencesRepository(this)
        tokenStore = SecureTokenStore(this)
        kickApiClient = KickApiClient()
        kickOAuthManager = KickOAuthManager(tokenStore)
        chatSessionManager = ChatSessionManager(this, kickApiClient, libraryRepository)
    }
}
