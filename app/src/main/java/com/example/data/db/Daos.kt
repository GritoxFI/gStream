package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteChannelDao {
    @Query("SELECT * FROM favorite_channels ORDER BY isLiveCache DESC, displayName COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FavoriteChannelEntity>>

    @Query("SELECT * FROM favorite_channels")
    suspend fun getAllOnce(): List<FavoriteChannelEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_channels WHERE slug = :slug)")
    fun observeIsFavorite(slug: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(channel: FavoriteChannelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(channels: List<FavoriteChannelEntity>)

    @Query("DELETE FROM favorite_channels WHERE slug = :slug")
    suspend fun deleteBySlug(slug: String)

    @Query("DELETE FROM favorite_channels")
    suspend fun clearAll()
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC LIMIT 200")
    fun observeAll(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WatchHistoryEntity): Long

    @Query("SELECT * FROM watch_history WHERE channelSlug = :slug ORDER BY lastWatchedAt DESC LIMIT 1")
    suspend fun getLatestForChannel(slug: String): WatchHistoryEntity?

    @Query("UPDATE watch_history SET lastWatchedAt = :watchedAt, streamTitle = :title, categoryName = :category, lastMode = :mode, durationSeconds = durationSeconds + :addSeconds WHERE id = :id")
    suspend fun updateEntry(id: Long, watchedAt: Long, title: String, category: String, mode: String, addSeconds: Long)

    @Query("DELETE FROM watch_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM watch_history")
    suspend fun clearAll()
}

@Dao
interface StreamBookmarkDao {
    @Query("SELECT * FROM stream_bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StreamBookmarkEntity>>

    @Query("SELECT * FROM stream_bookmarks WHERE channelSlug = :slug ORDER BY createdAt DESC")
    fun observeForChannel(slug: String): Flow<List<StreamBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: StreamBookmarkEntity)

    @Query("DELETE FROM stream_bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM stream_bookmarks")
    suspend fun clearAll()
}

@Dao
interface HighlightKeywordDao {
    @Query("SELECT * FROM highlight_keywords ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<HighlightKeywordEntity>>

    @Query("SELECT * FROM highlight_keywords WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<HighlightKeywordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(keyword: HighlightKeywordEntity)

    @Query("UPDATE highlight_keywords SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM highlight_keywords WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM highlight_keywords")
    suspend fun clearAll()
}

@Dao
interface PersistedChatMessageDao {
    @Query("SELECT * FROM persisted_chat_messages WHERE channelSlug = :slug ORDER BY timestamp ASC")
    suspend fun getForChannel(slug: String): List<PersistedChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<PersistedChatMessageEntity>)

    @Query("UPDATE persisted_chat_messages SET moderationStatus = :status, moderatedAt = :moderatedAt WHERE id = :messageId")
    suspend fun updateModeration(messageId: String, status: String, moderatedAt: Long)

    @Query("DELETE FROM persisted_chat_messages WHERE timestamp < :cutoff AND (:protectImportant = 0 OR (isMention = 0 AND moderationStatus = 'ACTIVE'))")
    suspend fun pruneOlderThan(cutoff: Long, protectImportant: Int)

    @Query("""
        DELETE FROM persisted_chat_messages
        WHERE channelSlug = :slug
        AND (:protectImportant = 0 OR (isMention = 0 AND moderationStatus = 'ACTIVE'))
        AND id NOT IN (
            SELECT id FROM persisted_chat_messages
            WHERE channelSlug = :slug
            ORDER BY timestamp DESC
            LIMIT :maxCount
        )
    """)
    suspend fun pruneExcessForChannel(slug: String, maxCount: Int, protectImportant: Int)

    @Query("DELETE FROM persisted_chat_messages WHERE channelSlug = :slug")
    suspend fun clearChannel(slug: String)

    @Query("DELETE FROM persisted_chat_messages")
    suspend fun clearAll()
}
