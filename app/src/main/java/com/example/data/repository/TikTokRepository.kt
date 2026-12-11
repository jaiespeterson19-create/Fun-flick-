package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.TikTokDatabase
import com.example.data.model.CommentItem
import com.example.data.model.DirectMessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class TikTokRepository(context: Context) {
    private val database = TikTokDatabase.getDatabase(context)
    private val videoDao = database.videoDao()
    private val commentDao = database.commentDao()
    private val socialDao = database.socialDao()

    val allVideos: Flow<List<VideoItem>> = videoDao.getAllVideos()
    val likedVideos: Flow<List<VideoItem>> = videoDao.getLikedVideos()
    val bookmarkedVideos: Flow<List<VideoItem>> = videoDao.getBookmarkedVideos()
    val userCreatedVideos: Flow<List<VideoItem>> = videoDao.getUserCreatedVideos()

    val userProfile: Flow<UserProfileEntity> = socialDao.observeUserProfile()
        .map { it ?: UserProfileEntity() }

    val notifications: Flow<List<NotificationEntity>> = socialDao.observeNotifications()
    val unreadNotificationCount: Flow<Int> = socialDao.observeUnreadNotificationCount()
    val allDirectMessages: Flow<List<DirectMessageEntity>> = socialDao.observeAllDirectMessages()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        if (socialDao.getUserProfileOnce() == null) {
            socialDao.upsertUserProfile(UserProfileEntity())
        }

        if (videoDao.getVideoCount() == 0) {
            val initialVideos = listOf(
                VideoItem(
                    id = "vid_1",
                    creatorId = "creator_sarah",
                    creatorName = "Sarah Chen",
                    creatorHandle = "sarah_travels",
                    creatorAvatarResId = R.drawable.img_avatar_sarah,
                    caption = "Late night Shibuya neon walk 🌃 You won't believe what we found down this hidden alleyway! #tokyo #japan #travel #nightlife #vibes",
                    hashtags = "#tokyo #japan #travel #nightlife #vibes",
                    musicTitle = "Midnight in Shibuya (Lofi Edit)",
                    musicArtist = "Tokyo Soundscapes",
                    likeCount = 148200L,
                    commentCount = 1842L,
                    shareCount = 9430L,
                    bookmarkCount = 23100L,
                    viewCount = 1420500L,
                    isLiked = false,
                    isBookmarked = false,
                    isFollowing = false,
                    visualType = "dance",
                    filterName = "Tokyo Neon",
                    backgroundDrawableResId = R.drawable.img_feed_dance,
                    durationSeconds = 15,
                    timestamp = System.currentTimeMillis() - 3600000 * 2
                ),
                VideoItem(
                    id = "vid_2",
                    creatorId = "creator_alex",
                    creatorName = "Alex Rivera",
                    creatorHandle = "alex_dances",
                    creatorAvatarResId = R.drawable.img_avatar_alex,
                    caption = "Tokyo rooftop choreography session! Dropping the full tutorial tomorrow 🔥👟 Tag your dance crew! #dance #shuffle #fyp #streetwear #beats",
                    hashtags = "#dance #shuffle #fyp #streetwear #beats",
                    musicTitle = "Cyber Kinetic - Neon Bass (Drop 2)",
                    musicArtist = "DJ Waveform",
                    likeCount = 284500L,
                    commentCount = 3920L,
                    shareCount = 18200L,
                    bookmarkCount = 41200L,
                    viewCount = 2890100L,
                    isLiked = true,
                    isBookmarked = true,
                    isFollowing = true,
                    visualType = "dance",
                    filterName = "Vibrant",
                    backgroundDrawableResId = R.drawable.img_feed_dance,
                    durationSeconds = 18,
                    timestamp = System.currentTimeMillis() - 3600000 * 4
                ),
                VideoItem(
                    id = "vid_3",
                    creatorId = "creator_kenji",
                    creatorName = "Chef Kenji",
                    creatorHandle = "kenji_eats",
                    creatorAvatarResId = R.drawable.img_avatar_sarah,
                    caption = "Rich 18-hour spicy tonkotsu ramen with marinated soft egg and handmade chashu 🍜🔥 Secret is the roasted bone marrow! #ramen #foodtok #cooking #noodles #yummy",
                    hashtags = "#ramen #foodtok #cooking #noodles #yummy",
                    musicTitle = "Sizzle & Steam - Culinary Beats",
                    musicArtist = "Foodie Groove",
                    likeCount = 512900L,
                    commentCount = 6420L,
                    shareCount = 32800L,
                    bookmarkCount = 78100L,
                    viewCount = 5412000L,
                    isLiked = false,
                    isBookmarked = false,
                    isFollowing = false,
                    visualType = "cooking",
                    filterName = "Vibrant",
                    backgroundDrawableResId = R.drawable.img_feed_cooking,
                    durationSeconds = 22,
                    timestamp = System.currentTimeMillis() - 3600000 * 8
                ),
                VideoItem(
                    id = "vid_4",
                    creatorId = "creator_maya",
                    creatorName = "Maya Luna",
                    creatorHandle = "synth_vibes",
                    creatorAvatarResId = R.drawable.img_avatar_alex,
                    caption = "2:00 AM analog synthesizer session 🎹✨ Feeding the tape delay into pure distortion #synthwave #modular #musicproducer #aesthetic #vibes",
                    hashtags = "#synthwave #modular #musicproducer #aesthetic #vibes",
                    musicTitle = "Retro Nebula - Analog Dreams",
                    musicArtist = "Maya Luna Original",
                    likeCount = 89400L,
                    commentCount = 980L,
                    shareCount = 4120L,
                    bookmarkCount = 15200L,
                    viewCount = 764200L,
                    isLiked = false,
                    isBookmarked = false,
                    isFollowing = false,
                    visualType = "synthwave",
                    filterName = "Cyberpunk",
                    backgroundDrawableResId = null,
                    durationSeconds = 16,
                    timestamp = System.currentTimeMillis() - 3600000 * 12
                ),
                VideoItem(
                    id = "vid_5",
                    creatorId = "creator_marcus",
                    creatorName = "Marcus Steel",
                    creatorHandle = "marcus_fit",
                    creatorAvatarResId = R.drawable.img_avatar_sarah,
                    caption = "Level 5 handstand pushups workout progression! Try this 3-step drill to build clean shoulder stability 💪 #fitness #workout #calisthenics #grind #motivation",
                    hashtags = "#fitness #workout #calisthenics #grind #motivation",
                    musicTitle = "Hyperdrive Beats - Workout Mix",
                    musicArtist = "Iron Pulse",
                    likeCount = 194300L,
                    commentCount = 2190L,
                    shareCount = 11400L,
                    bookmarkCount = 39800L,
                    viewCount = 1930000L,
                    isLiked = false,
                    isBookmarked = false,
                    isFollowing = false,
                    visualType = "fitness",
                    filterName = "Vibrant",
                    backgroundDrawableResId = null,
                    durationSeconds = 20,
                    timestamp = System.currentTimeMillis() - 3600000 * 16
                )
            )
            videoDao.insertVideos(initialVideos)

            val initialComments = listOf(
                CommentItem(
                    videoId = "vid_1",
                    userHandle = "kai_lens",
                    userName = "Kai Miller",
                    commentText = "The cinematography in this is insane!! What camera rig was this?",
                    likeCount = 1240,
                    timeAgo = "1h ago"
                ),
                CommentItem(
                    videoId = "vid_1",
                    userHandle = "sarah_travels",
                    userName = "Sarah Chen",
                    commentText = "Shot handheld with a compact gimbal at 60fps!",
                    likeCount = 418,
                    replyToHandle = "kai_lens",
                    timeAgo = "45m ago"
                ),
                CommentItem(
                    videoId = "vid_1",
                    userHandle = "tokyodreams",
                    userName = "Hana Tanaka",
                    commentText = "I live right around that corner! That ramen shop is open till 4am ❤️",
                    likeCount = 852,
                    timeAgo = "2h ago"
                ),
                CommentItem(
                    videoId = "vid_1",
                    userHandle = "urban_wander",
                    userName = "Liam Brooks",
                    commentText = "Adding this exact route to my itinerary next month! Saved!",
                    likeCount = 312,
                    timeAgo = "3h ago"
                ),
                CommentItem(
                    videoId = "vid_2",
                    userHandle = "dance_guru",
                    userName = "Elena Petrova",
                    commentText = "That glide transition at 0:08 was buttery smooth 🔥🔥🔥",
                    likeCount = 2410,
                    timeAgo = "30m ago"
                ),
                CommentItem(
                    videoId = "vid_2",
                    userHandle = "sneakerhead_99",
                    userName = "Jordan Lee",
                    commentText = "Need the ID on those kicks immediately bro!!",
                    likeCount = 945,
                    timeAgo = "1h ago"
                ),
                CommentItem(
                    videoId = "vid_3",
                    userHandle = "ramen_addict",
                    userName = "Sophie Dubois",
                    commentText = "Broth looks so gelatinous and rich, my mouth is watering at 3am 😭",
                    likeCount = 4210,
                    timeAgo = "4h ago"
                ),
                CommentItem(
                    videoId = "vid_3",
                    userHandle = "homecook_dan",
                    userName = "Dan Walker",
                    commentText = "Does roasting the marrow at 450F prevent cloudiness in the chintan?",
                    likeCount = 520,
                    timeAgo = "5h ago"
                )
            )
            commentDao.insertComments(initialComments)
        }

        if (socialDao.getNotificationCount() == 0) {
            val now = System.currentTimeMillis()
            socialDao.insertNotifications(
                listOf(
                    NotificationEntity(
                        actorHandle = "alex_dances",
                        actorName = "Alex Rivera",
                        category = "Likes",
                        description = "liked your choreography clip 'Tokyo rooftop session!'",
                        relatedVideoId = "vid_2",
                        isUnread = true,
                        timeAgo = "12m ago",
                        timestamp = now - 12 * 60_000L
                    ),
                    NotificationEntity(
                        actorHandle = "sarah_travels",
                        actorName = "Sarah Chen",
                        category = "Followers",
                        description = "started following you. Check out their Shibuya series!",
                        relatedVideoId = "vid_1",
                        isUnread = true,
                        timeAgo = "1h ago",
                        timestamp = now - 60 * 60_000L
                    ),
                    NotificationEntity(
                        actorHandle = "kenji_eats",
                        actorName = "Chef Kenji",
                        category = "Comments",
                        description = "commented: 'Secret broth technique is unmatched! 🍜'",
                        relatedVideoId = "vid_3",
                        isUnread = true,
                        timeAgo = "3h ago",
                        timestamp = now - 3 * 3600_000L
                    ),
                    NotificationEntity(
                        actorHandle = "synth_vibes",
                        actorName = "Maya Luna",
                        category = "Mentions",
                        description = "mentioned you in 'Midnight in Shibuya (Lofi Edit)' remix",
                        relatedVideoId = "vid_4",
                        isUnread = false,
                        timeAgo = "6h ago",
                        timestamp = now - 6 * 3600_000L
                    ),
                    NotificationEntity(
                        actorHandle = "marcus_fit",
                        actorName = "Marcus Steel",
                        category = "Followers",
                        description = "started following you",
                        relatedVideoId = "vid_5",
                        isUnread = false,
                        timeAgo = "1d ago",
                        timestamp = now - 24 * 3600_000L
                    )
                )
            )
        }

        if (socialDao.getMessageCount() == 0) {
            val now = System.currentTimeMillis()
            socialDao.insertDirectMessages(
                listOf(
                    DirectMessageEntity(
                        peerCreatorId = "creator_alex",
                        peerHandle = "alex_dances",
                        peerName = "Alex Rivera",
                        senderIsMe = false,
                        messageText = "Yo! Loved your latest visual edit 🔥 Down to collab on a duet?",
                        timestamp = now - 3 * 3600_000L
                    ),
                    DirectMessageEntity(
                        peerCreatorId = "creator_alex",
                        peerHandle = "alex_dances",
                        peerName = "Alex Rivera",
                        senderIsMe = true,
                        messageText = "100%! Send me the beat timestamp and I'll drop a split-screen tonight!",
                        timestamp = now - 2 * 3600_000L
                    ),
                    DirectMessageEntity(
                        peerCreatorId = "creator_sarah",
                        peerHandle = "sarah_travels",
                        peerName = "Sarah Chen",
                        senderIsMe = false,
                        messageText = "Hey! Dropping the full Tokyo hidden spots map soon 📍",
                        timestamp = now - 5 * 3600_000L
                    )
                )
            )
        }
    }

    fun getCommentsForVideo(videoId: String): Flow<List<CommentItem>> {
        return commentDao.getCommentsForVideo(videoId)
    }

    fun getMessagesWithCreator(creatorId: String): Flow<List<DirectMessageEntity>> {
        return socialDao.observeMessagesWithCreator(creatorId)
    }

    suspend fun toggleLike(video: VideoItem) {
        val newIsLiked = !video.isLiked
        val newLikeCount = if (newIsLiked) video.likeCount + 1 else (video.likeCount - 1).coerceAtLeast(0)
        videoDao.updateLikeStatus(video.id, newIsLiked, newLikeCount)
    }

    suspend fun toggleBookmark(video: VideoItem) {
        val newIsBookmarked = !video.isBookmarked
        val newBookmarkCount = if (newIsBookmarked) video.bookmarkCount + 1 else (video.bookmarkCount - 1).coerceAtLeast(0)
        videoDao.updateBookmarkStatus(video.id, newIsBookmarked, newBookmarkCount)
    }

    suspend fun toggleFollow(creatorId: String, currentFollowState: Boolean) {
        videoDao.updateFollowStatus(creatorId, !currentFollowState)
    }

    suspend fun incrementShareCount(videoId: String) {
        videoDao.incrementShareCount(videoId)
    }

    suspend fun incrementViewCount(videoId: String) {
        videoDao.incrementViewCount(videoId)
    }

    suspend fun addComment(
        videoId: String,
        text: String,
        replyToHandle: String? = null,
        replyToCommentId: Long? = null
    ) {
        val profile = socialDao.getUserProfileOnce() ?: UserProfileEntity()
        val comment = CommentItem(
            videoId = videoId,
            userHandle = profile.handle,
            userName = profile.displayName,
            commentText = text,
            likeCount = 0,
            isLiked = false,
            replyToHandle = replyToHandle,
            replyToCommentId = replyToCommentId,
            timeAgo = "Just now",
            timestamp = System.currentTimeMillis()
        )
        commentDao.insertComment(comment)
        videoDao.incrementCommentCount(videoId)
    }

    suspend fun deleteComment(videoId: String, commentId: Long) {
        commentDao.deleteCommentById(commentId)
        videoDao.decrementCommentCount(videoId)
    }

    suspend fun toggleCommentLike(comment: CommentItem) {
        val newLiked = !comment.isLiked
        val newCount = if (newLiked) comment.likeCount + 1 else (comment.likeCount - 1).coerceAtLeast(0)
        commentDao.updateCommentLike(comment.id, newLiked, newCount)
    }

    suspend fun createVideo(
        caption: String,
        hashtags: String,
        musicTitle: String,
        visualType: String,
        filterName: String = "Vibrant",
        overlayText: String = "",
        overlayColorHex: Long = 0xFFFFFFFF,
        mediaUri: String? = null,
        duetSourceCreator: String? = null,
        durationSeconds: Int = 15
    ): String {
        val profile = socialDao.getUserProfileOnce() ?: UserProfileEntity()
        val videoId = "vid_user_${System.currentTimeMillis()}"
        val newVideo = VideoItem(
            id = videoId,
            creatorId = "current_user",
            creatorName = profile.displayName,
            creatorHandle = profile.handle,
            creatorAvatarResId = R.drawable.img_avatar_alex,
            caption = caption,
            hashtags = hashtags,
            musicTitle = musicTitle,
            musicArtist = "Original Sound - @${profile.handle}",
            likeCount = 1L,
            commentCount = 0L,
            shareCount = 0L,
            bookmarkCount = 0L,
            viewCount = 1L,
            isLiked = true,
            isBookmarked = false,
            isFollowing = false,
            visualType = visualType,
            filterName = filterName,
            overlayText = overlayText,
            overlayColorHex = overlayColorHex,
            mediaUri = mediaUri,
            duetSourceCreator = duetSourceCreator,
            backgroundDrawableResId = if (mediaUri == null) {
                if (visualType == "cooking") R.drawable.img_feed_cooking else R.drawable.img_feed_dance
            } else null,
            durationSeconds = durationSeconds,
            isUserCreated = true,
            timestamp = System.currentTimeMillis()
        )
        videoDao.insertVideo(newVideo)

        // Log celebratory studio notification
        socialDao.insertNotification(
            NotificationEntity(
                actorHandle = profile.handle,
                actorName = "Fun Flick Studio",
                category = "Mentions",
                description = "Your new clip is live on the For You feed!",
                relatedVideoId = videoId,
                isUnread = true,
                timeAgo = "Just now",
                timestamp = System.currentTimeMillis()
            )
        )
        return videoId
    }

    suspend fun deleteUserVideo(videoId: String) {
        videoDao.deleteVideoById(videoId)
    }

    suspend fun updateUserProfile(displayName: String, handle: String, bio: String) {
        val current = socialDao.getUserProfileOnce() ?: UserProfileEntity()
        socialDao.upsertUserProfile(
            current.copy(
                displayName = displayName.trim().ifBlank { current.displayName },
                handle = handle.trim().removePrefix("@").ifBlank { current.handle },
                bio = bio.trim()
            )
        )
    }

    suspend fun updatePreferences(
        autoScrollEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        defaultPlaybackSpeed: Float? = null
    ) {
        val current = socialDao.getUserProfileOnce() ?: UserProfileEntity()
        socialDao.upsertUserProfile(
            current.copy(
                autoScrollEnabled = autoScrollEnabled ?: current.autoScrollEnabled,
                hapticsEnabled = hapticsEnabled ?: current.hapticsEnabled,
                defaultPlaybackSpeed = defaultPlaybackSpeed ?: current.defaultPlaybackSpeed
            )
        )
    }

    suspend fun markNotificationRead(id: Long) {
        socialDao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead() {
        socialDao.markAllNotificationsRead()
    }

    suspend fun sendDirectMessage(
        peerCreatorId: String,
        peerHandle: String,
        peerName: String,
        messageText: String,
        senderIsMe: Boolean = true,
        sharedVideoId: String? = null
    ) {
        socialDao.insertDirectMessage(
            DirectMessageEntity(
                peerCreatorId = peerCreatorId,
                peerHandle = peerHandle,
                peerName = peerName,
                senderIsMe = senderIsMe,
                messageText = messageText,
                sharedVideoId = sharedVideoId,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
