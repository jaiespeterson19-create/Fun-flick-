package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoItem(
    @PrimaryKey val id: String,
    val creatorId: String,
    val creatorName: String,
    val creatorHandle: String,
    val creatorAvatarResId: Int? = null,
    val caption: String,
    val hashtags: String,
    val musicTitle: String,
    val musicArtist: String,
    val likeCount: Long,
    val commentCount: Long,
    val shareCount: Long,
    val bookmarkCount: Long,
    val viewCount: Long = 12400L,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val isFollowing: Boolean = false,
    val visualType: String, // "dance", "cooking", "travel", "synthwave", "fitness", "user_clip"
    val filterName: String = "Vibrant",
    val overlayText: String = "",
    val overlayColorHex: Long = 0xFFFFFFFF,
    val mediaUri: String? = null,
    val duetSourceCreator: String? = null,
    val backgroundDrawableResId: Int? = null,
    val durationSeconds: Int = 15,
    val isUserCreated: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
