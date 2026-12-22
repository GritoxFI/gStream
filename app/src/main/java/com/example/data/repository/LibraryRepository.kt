package com.example.data.repository

import com.example.data.db.AppDatabase
import com.example.data.db.FavoriteChannelEntity
import com.example.data.db.HighlightKeywordEntity
import com.example.data.db.PersistedChatMessageEntity
import com.example.data.db.StreamBookmarkEntity
import com.example.data.db.WatchHistoryEntity
import com.example.data.model.ChatMessage
import com.example.data.model.KickChannelInfo
import com.example.data.model.ModerationStatus
import com.example.data.model.RetentionDuration
import com.example.data.model.StreamViewMode
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class LibraryRepository(private val db: AppDatabase) {
    val favorites: Flow<List<FavoriteChannelEntity>> = db.favoriteChannelDao().observeAll()
    val watchHistory: Flow<List<WatchHistoryEntity>> = db.watchHistoryDao().observeAll()
    val bookmarks: Flow<List<StreamBookmarkEntity>> = db.streamBookmarkDao().observeAll()
    val keywords: Flow<List<HighlightKeywordEntity>> = db.highlightKeywordDao().observeAll()

    fun observeIsFavorite(slug: String): Flow<Boolean> =
        db.favoriteChannelDao().observeIsFavorite(slug.lowercase())

    suspend fun toggleFavorite(
        slug: String,
        displayName: String,
        avatarUrl: String? = null,
        categoryName: String = "",
        isLive: Boolean = false,
        viewerCount: Int = 0
    ): Boolean {
        val normalized = slug.trim().lowercase()
        val existing = db.favoriteChannelDao().getAllOnce().any { it.slug == normalized }
        return if (existing) {
            db.favoriteChannelDao().deleteBySlug(normalized)
            false
        } else {
            db.favoriteChannelDao().upsert(
                FavoriteChannelEntity(
                    slug = normalized,
                    displayName = displayName.ifBlank { normalized },
                    avatarUrl = avatarUrl,
                    categoryName = categoryName,
                    isLiveCache = isLive,
                    viewerCountCache = viewerCount,
                    addedAt = System.currentTimeMillis(),
                    lastCheckedAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun updateFavoriteStatus(info: KickChannelInfo) {
        val existing = db.favoriteChannelDao().getAllOnce().firstOrNull { it.slug == info.slug }
            ?: return
        db.favoriteChannelDao().upsert(
            existing.copy(
                displayName = info.displayName.ifBlank { existing.displayName },
                avatarUrl = info.avatarUrl ?: existing.avatarUrl,
                categoryName = info.categoryName.ifBlank { existing.categoryName },
                isLiveCache = info.isLive,
                viewerCountCache = info.viewerCount,
                lastCheckedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeFavorite(slug: String) {
        db.favoriteChannelDao().deleteBySlug(slug.lowercase())
    }

    suspend fun recordWatch(
        slug: String,
        displayName: String,
        streamTitle: String,
        categoryName: String,
        mode: StreamViewMode,
        addSeconds: Long = 0
    ) {
        val normalized = slug.trim().lowercase()
        val latest = db.watchHistoryDao().getLatestForChannel(normalized)
        val now = System.currentTimeMillis()
        if (latest != null && now - latest.lastWatchedAt < 30 * 60_000L) {
            db.watchHistoryDao().updateEntry(
                id = latest.id,
                watchedAt = now,
                title = streamTitle.ifBlank { latest.streamTitle },
                category = categoryName.ifBlank { latest.categoryName },
                mode = mode.name,
                addSeconds = addSeconds
            )
        } else {
            db.watchHistoryDao().insert(
                WatchHistoryEntity(
                    channelSlug = normalized,
                    displayName = displayName.ifBlank { normalized },
                    streamTitle = streamTitle,
                    categoryName = categoryName,
                    lastWatchedAt = now,
                    durationSeconds = addSeconds,
                    lastMode = mode.name
                )
            )
        }
    }

    suspend fun deleteHistoryItem(id: Long) = db.watchHistoryDao().deleteById(id)

    suspend fun addBookmark(
        channelSlug: String,
        displayName: String,
        timestampLabel: String,
        note: String,
        linkedMessageId: String? = null
    ) {
        db.streamBookmarkDao().insert(
            StreamBookmarkEntity(
                channelSlug = channelSlug.lowercase(),
                displayName = displayName.ifBlank { channelSlug },
                timestampLabel = timestampLabel,
                note = note.trim(),
                linkedMessageId = linkedMessageId
            )
        )
    }

    suspend fun deleteBookmark(id: Long) = db.streamBookmarkDao().deleteById(id)

    suspend fun addKeyword(term: String) {
        val clean = term.trim()
        if (clean.isEmpty()) return
        db.highlightKeywordDao().insert(HighlightKeywordEntity(term = clean))
    }

    suspend fun setKeywordEnabled(id: Long, enabled: Boolean) =
        db.highlightKeywordDao().setEnabled(id, enabled)

    suspend fun deleteKeyword(id: Long) = db.highlightKeywordDao().deleteById(id)

    suspend fun getEnabledKeywords(): List<String> =
        db.highlightKeywordDao().getEnabledOnce().map { it.term }

    suspend fun clearFavorites() = db.favoriteChannelDao().clearAll()
    suspend fun clearHistory() = db.watchHistoryDao().clearAll()
    suspend fun clearBookmarks() = db.streamBookmarkDao().clearAll()
    suspend fun clearPersistedChat() = db.persistedChatMessageDao().clearAll()

    suspend fun loadPersistedMessages(slug: String): List<ChatMessage> =
        db.persistedChatMessageDao().getForChannel(slug.lowercase()).map { e ->
            ChatMessage(
                id = e.id,
                channelSlug = e.channelSlug,
                senderName = e.senderName,
                senderColorHex = e.senderColorHex,
                badges = e.badgesSerialized.split(",").filter { it.isNotBlank() },
                content = e.content,
                timestamp = e.timestamp,
                receivedInBackground = false,
                isMention = e.isMention,
                matchedTerms = e.matchedTermsSerialized.split(",").filter { it.isNotBlank() },
                isSystemMessage = e.isSystemMessage,
                moderationStatus = runCatching {
                    ModerationStatus.valueOf(e.moderationStatus)
                }.getOrDefault(ModerationStatus.ACTIVE),
                moderatedAt = e.moderatedAt
            )
        }

    suspend fun persistMessages(
        slug: String,
        messages: List<ChatMessage>,
        retention: RetentionDuration,
        maxPerChannel: Int,
        protectImportant: Boolean
    ) {
        if (retention == RetentionDuration.SESSION || messages.isEmpty()) return
        val entities = messages.map { m ->
            PersistedChatMessageEntity(
                id = m.id,
                channelSlug = m.channelSlug,
                senderName = m.senderName,
                senderColorHex = m.senderColorHex,
                badgesSerialized = m.badges.joinToString(","),
                content = m.content,
                timestamp = m.timestamp,
                isMention = m.isMention,
                matchedTermsSerialized = m.matchedTerms.joinToString(","),
                isSystemMessage = m.isSystemMessage,
                moderationStatus = m.moderationStatus.name,
                moderatedAt = m.moderatedAt
            )
        }
        val dao = db.persistedChatMessageDao()
        dao.upsertAll(entities)
        val protectInt = if (protectImportant) 1 else 0
        retention.millis?.let { windowMs ->
            if (windowMs > 0L) {
                dao.pruneOlderThan(System.currentTimeMillis() - windowMs, protectInt)
            }
        }
        dao.pruneExcessForChannel(slug.lowercase(), maxPerChannel, protectInt)
    }

    suspend fun markPersistedMessageModerated(
        messageId: String,
        status: ModerationStatus,
        moderatedAt: Long
    ) {
        db.persistedChatMessageDao().updateModeration(messageId, status.name, moderatedAt)
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "gStream")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val favArr = JSONArray()
        db.favoriteChannelDao().getAllOnce().forEach { f ->
            favArr.put(
                JSONObject().apply {
                    put("slug", f.slug)
                    put("displayName", f.displayName)
                    put("categoryName", f.categoryName)
                }
            )
        }
        root.put("favorites", favArr)

        val kwArr = JSONArray()
        db.highlightKeywordDao().getEnabledOnce().forEach { kwArr.put(it.term) }
        root.put("keywords", kwArr)
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> = runCatching {
        val root = JSONObject(rawJson)
        var imported = 0
        val favArr = root.optJSONArray("favorites")
        if (favArr != null) {
            val entities = mutableListOf<FavoriteChannelEntity>()
            for (i in 0 until favArr.length()) {
                val obj = favArr.optJSONObject(i) ?: continue
                val slug = obj.optString("slug").trim().lowercase()
                if (slug.isBlank()) continue
                entities.add(
                    FavoriteChannelEntity(
                        slug = slug,
                        displayName = obj.optString("displayName", slug),
                        categoryName = obj.optString("categoryName", "")
                    )
                )
                imported++
            }
            if (entities.isNotEmpty()) db.favoriteChannelDao().upsertAll(entities)
        }
        val kwArr = root.optJSONArray("keywords")
        if (kwArr != null) {
            val existing = db.highlightKeywordDao().getEnabledOnce().map { it.term.lowercase() }.toSet()
            for (i in 0 until kwArr.length()) {
                val term = kwArr.optString(i).trim()
                if (term.isNotBlank() && term.lowercase() !in existing) {
                    db.highlightKeywordDao().insert(HighlightKeywordEntity(term = term))
                    imported++
                }
            }
        }
        imported
    }
}
