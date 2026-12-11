package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorHandle: String,
    val actorName: String,
    val category: String, // "Likes", "Comments", "Followers", "Mentions"
    val description: String,
    val relatedVideoId: String? = null,
    val isUnread: Boolean = true,
    val timeAgo: String = "Just now",
    val timestamp: Long = System.currentTimeMillis()
)
