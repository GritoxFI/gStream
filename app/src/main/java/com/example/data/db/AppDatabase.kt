package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteChannelEntity::class,
        WatchHistoryEntity::class,
        StreamBookmarkEntity::class,
        HighlightKeywordEntity::class,
        PersistedChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteChannelDao(): FavoriteChannelDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun streamBookmarkDao(): StreamBookmarkDao
    abstract fun highlightKeywordDao(): HighlightKeywordDao
    abstract fun persistedChatMessageDao(): PersistedChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gstream_local.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
