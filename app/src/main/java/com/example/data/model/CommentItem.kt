package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class CommentItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val userHandle: String,
    val userName: String,
    val commentText: String,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val replyToHandle: String? = null,
    val replyToCommentId: Long? = null,
    val timeAgo: String = "Just now",
    val timestamp: Long = System.currentTimeMillis()
)
