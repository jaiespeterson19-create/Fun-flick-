package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val peerCreatorId: String,
    val peerHandle: String,
    val peerName: String,
    val senderIsMe: Boolean,
    val messageText: String,
    val sharedVideoId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
