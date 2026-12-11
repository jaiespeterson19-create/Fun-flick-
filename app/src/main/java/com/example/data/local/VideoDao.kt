package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.VideoItem
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY timestamp DESC")
    fun getAllVideos(): Flow<List<VideoItem>>

    @Query("SELECT * FROM videos WHERE isLiked = 1 ORDER BY timestamp DESC")
    fun getLikedVideos(): Flow<List<VideoItem>>

    @Query("SELECT * FROM videos WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun getBookmarkedVideos(): Flow<List<VideoItem>>

    @Query("SELECT * FROM videos WHERE isUserCreated = 1 ORDER BY timestamp DESC")
    fun getUserCreatedVideos(): Flow<List<VideoItem>>

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    suspend fun getVideoById(id: String): VideoItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoItem>)

    @Update
    suspend fun updateVideo(video: VideoItem)

    @Query("UPDATE videos SET isLiked = :isLiked, likeCount = :likeCount WHERE id = :id")
    suspend fun updateLikeStatus(id: String, isLiked: Boolean, likeCount: Long)

    @Query("UPDATE videos SET isBookmarked = :isBookmarked, bookmarkCount = :bookmarkCount WHERE id = :id")
    suspend fun updateBookmarkStatus(id: String, isBookmarked: Boolean, bookmarkCount: Long)

    @Query("UPDATE videos SET isFollowing = :isFollowing WHERE creatorId = :creatorId")
    suspend fun updateFollowStatus(creatorId: String, isFollowing: Boolean)

    @Query("UPDATE videos SET commentCount = commentCount + 1 WHERE id = :id")
    suspend fun incrementCommentCount(id: String)

    @Query("UPDATE videos SET commentCount = MAX(0, commentCount - 1) WHERE id = :id")
    suspend fun decrementCommentCount(id: String)

    @Query("UPDATE videos SET shareCount = shareCount + 1 WHERE id = :id")
    suspend fun incrementShareCount(id: String)

    @Query("UPDATE videos SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: String)

    @Query("DELETE FROM videos WHERE id = :id")
    suspend fun deleteVideoById(id: String)

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun getVideoCount(): Int
}
