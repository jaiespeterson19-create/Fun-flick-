package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CommentItem
import com.example.data.model.DirectMessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VideoItem

@Database(
    entities = [
        VideoItem::class,
        CommentItem::class,
        UserProfileEntity::class,
        NotificationEntity::class,
        DirectMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TikTokDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun commentDao(): CommentDao
    abstract fun socialDao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: TikTokDatabase? = null

        fun getDatabase(context: Context): TikTokDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TikTokDatabase::class.java,
                    "tiktok_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
