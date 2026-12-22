package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_channels")
data class FavoriteChannelEntity(
    @PrimaryKey val slug: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val categoryName: String = "",
    val isLiveCache: Boolean = false,
    val viewerCountCache: Int = 0,
    val addedAt: Long = System.currentTimeMillis(),
    val lastCheckedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "watch_history",
    indices = [Index(value = ["channelSlug"])]
)
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelSlug: String,
    val displayName: String,
    val streamTitle: String = "",
    val categoryName: String = "",
    val lastWatchedAt: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0,
    val lastMode: String = "VIDEO"
)

@Entity(tableName = "stream_bookmarks")
data class StreamBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channelSlug: String,
    val displayName: String,
    val timestampLabel: String,
    val note: String,
    val linkedMessageId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "highlight_keywords")
data class HighlightKeywordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val term: String,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "persisted_chat_messages",
    indices = [Index(value = ["channelSlug", "timestamp"])]
)
data class PersistedChatMessageEntity(
    @PrimaryKey val id: String,
    val channelSlug: String,
    val senderName: String,
    val senderColorHex: String,
    val badgesSerialized: String,
    val content: String,
    val timestamp: Long,
    val isMention: Boolean,
    val matchedTermsSerialized: String,
    val isSystemMessage: Boolean,
    val moderationStatus: String,
    val moderatedAt: Long?
)
