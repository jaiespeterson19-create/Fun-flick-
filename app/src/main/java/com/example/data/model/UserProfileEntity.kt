package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "current_user",
    val displayName: String = "Alex Peterson",
    val handle: String = "funflick_creator",
    val bio: String = "Creating daily high-energy clips & visual beats\nTokyo & SF | Music producer\nDrop a comment!",
    val autoScrollEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val defaultPlaybackSpeed: Float = 1f
)
