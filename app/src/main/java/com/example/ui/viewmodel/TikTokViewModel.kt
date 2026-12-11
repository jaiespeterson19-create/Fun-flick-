package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CommentItem
import com.example.data.model.DirectMessageEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VideoItem
import com.example.data.repository.TikTokRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FeedTab {
    FOLLOWING, FOR_YOU
}

enum class BottomNavTab {
    HOME, DISCOVER, CREATE, INBOX, PROFILE
}

data class LiveRoom(
    val id: String,
    val creatorName: String,
    val creatorHandle: String,
    val title: String,
    val viewersCount: String,
    val topicTag: String,
    val accentEmoji: String,
    val tuneStyle: String
)

data class DmThreadTarget(
    val creatorId: String,
    val creatorHandle: String,
    val creatorName: String
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TikTokViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TikTokRepository(application)

    val allVideos: StateFlow<List<VideoItem>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedVideos: StateFlow<List<VideoItem>> = repository.likedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedVideos: StateFlow<List<VideoItem>> = repository.bookmarkedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userCreatedVideos: StateFlow<List<VideoItem>> = repository.userCreatedVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = repository.unreadNotificationCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allDirectMessages: StateFlow<List<DirectMessageEntity>> = repository.allDirectMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentNavTab = MutableStateFlow(BottomNavTab.HOME)
    val currentNavTab: StateFlow<BottomNavTab> = _currentNavTab.asStateFlow()

    private val _feedTab = MutableStateFlow(FeedTab.FOR_YOU)
    val feedTab: StateFlow<FeedTab> = _feedTab.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _isClearMode = MutableStateFlow(false)
    val isClearMode: StateFlow<Boolean> = _isClearMode.asStateFlow()

    private val _autoScrollEnabled = MutableStateFlow(false)
    val autoScrollEnabled: StateFlow<Boolean> = _autoScrollEnabled.asStateFlow()

    private val _jumpToVideoId = MutableStateFlow<String?>(null)
    val jumpToVideoId: StateFlow<String?> = _jumpToVideoId.asStateFlow()

    private val _selectedVideoForComments = MutableStateFlow<VideoItem?>(null)
    val selectedVideoForComments: StateFlow<VideoItem?> = _selectedVideoForComments.asStateFlow()

    private val _selectedVideoForShare = MutableStateFlow<VideoItem?>(null)
    val selectedVideoForShare: StateFlow<VideoItem?> = _selectedVideoForShare.asStateFlow()

    private val _selectedCreatorProfile = MutableStateFlow<VideoItem?>(null)
    val selectedCreatorProfile: StateFlow<VideoItem?> = _selectedCreatorProfile.asStateFlow()

    private val _selectedSoundVideo = MutableStateFlow<VideoItem?>(null)
    val selectedSoundVideo: StateFlow<VideoItem?> = _selectedSoundVideo.asStateFlow()

    private val _selectedPlaybackOptionsVideo = MutableStateFlow<VideoItem?>(null)
    val selectedPlaybackOptionsVideo: StateFlow<VideoItem?> = _selectedPlaybackOptionsVideo.asStateFlow()

    private val _preloadedSoundTitle = MutableStateFlow<String?>(null)
    val preloadedSoundTitle: StateFlow<String?> = _preloadedSoundTitle.asStateFlow()

    private val _duetTargetVideo = MutableStateFlow<VideoItem?>(null)
    val duetTargetVideo: StateFlow<VideoItem?> = _duetTargetVideo.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showLiveDialog = MutableStateFlow(false)
    val showLiveDialog: StateFlow<Boolean> = _showLiveDialog.asStateFlow()

    private val _activeLiveRoom = MutableStateFlow<LiveRoom?>(null)
    val activeLiveRoom: StateFlow<LiveRoom?> = _activeLiveRoom.asStateFlow()

    private val _activeDmTarget = MutableStateFlow<DmThreadTarget?>(null)
    val activeDmTarget: StateFlow<DmThreadTarget?> = _activeDmTarget.asStateFlow()

    private val _showDmDirectory = MutableStateFlow(false)
    val showDmDirectory: StateFlow<Boolean> = _showDmDirectory.asStateFlow()

    val currentVideoComments: StateFlow<List<CommentItem>> = _selectedVideoForComments
        .flatMapLatest { video ->
            if (video != null) repository.getCommentsForVideo(video.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDmMessages: StateFlow<List<DirectMessageEntity>> = _activeDmTarget
        .flatMapLatest { target ->
            if (target != null) repository.getMessagesWithCreator(target.creatorId)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveRooms = listOf(
        LiveRoom(
            id = "live_1",
            creatorName = "DJ Waveform",
            creatorHandle = "dj_waveform",
            title = "Tokyo Midnight Synth & Bass Set",
            viewersCount = "24.1K",
            topicTag = "Music Live",
            accentEmoji = "🎧",
            tuneStyle = "synthwave"
        ),
        LiveRoom(
            id = "live_2",
            creatorName = "Chef Kenji",
            creatorHandle = "kenji_eats",
            title = "Late Night Ramen Bar Q&A",
            viewersCount = "12.8K",
            topicTag = "Cooking",
            accentEmoji = "🍜",
            tuneStyle = "cooking"
        ),
        LiveRoom(
            id = "live_3",
            creatorName = "Alex Rivera",
            creatorHandle = "alex_dances",
            title = "Rooftop Shuffle Workshop",
            viewersCount = "9.4K",
            topicTag = "Dance",
            accentEmoji = "👟",
            tuneStyle = "dance"
        )
    )

    init {
        viewModelScope.launch {
            userProfile.collect { profile ->
                _autoScrollEnabled.value = profile.autoScrollEnabled
                _playbackSpeed.value = profile.defaultPlaybackSpeed
            }
        }
    }

    fun setNavTab(tab: BottomNavTab) {
        if (tab != BottomNavTab.CREATE) {
            _duetTargetVideo.value = null
            _preloadedSoundTitle.value = null
        }
        _currentNavTab.value = tab
    }

    fun setFeedTab(tab: FeedTab) {
        _feedTab.value = tab
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    fun toggleClearMode() {
        _isClearMode.value = !_isClearMode.value
    }

    fun setClearMode(enabled: Boolean) {
        _isClearMode.value = enabled
    }

    fun toggleAutoScroll() {
        val next = !_autoScrollEnabled.value
        _autoScrollEnabled.value = next
        viewModelScope.launch {
            repository.updatePreferences(autoScrollEnabled = next)
        }
    }

    fun updateHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(hapticsEnabled = enabled)
        }
    }

    fun jumpToVideoInFeed(videoId: String) {
        _feedTab.value = FeedTab.FOR_YOU
        _jumpToVideoId.value = videoId
        _currentNavTab.value = BottomNavTab.HOME
    }

    fun clearJumpToVideo() {
        _jumpToVideoId.value = null
    }

    fun openHashtagInDiscover(hashtag: String) {
        _searchQuery.value = hashtag.removePrefix("#")
        _currentNavTab.value = BottomNavTab.DISCOVER
    }

    fun toggleLike(video: VideoItem) {
        viewModelScope.launch {
            repository.toggleLike(video)
        }
    }

    fun toggleBookmark(video: VideoItem) {
        viewModelScope.launch {
            repository.toggleBookmark(video)
        }
    }

    fun toggleFollow(creatorId: String, currentFollowState: Boolean) {
        viewModelScope.launch {
            repository.toggleFollow(creatorId, currentFollowState)
        }
    }

    fun recordVideoView(videoId: String) {
        viewModelScope.launch {
            repository.incrementViewCount(videoId)
        }
    }

    fun recordVideoShare(videoId: String) {
        viewModelScope.launch {
            repository.incrementShareCount(videoId)
        }
    }

    fun openComments(video: VideoItem) {
        _selectedVideoForComments.value = video
    }

    fun closeComments() {
        _selectedVideoForComments.value = null
    }

    fun addComment(
        videoId: String,
        text: String,
        replyToHandle: String? = null,
        replyToCommentId: Long? = null
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(
                videoId = videoId,
                text = text.trim(),
                replyToHandle = replyToHandle,
                replyToCommentId = replyToCommentId
            )
        }
    }

    fun deleteComment(videoId: String, commentId: Long) {
        viewModelScope.launch {
            repository.deleteComment(videoId, commentId)
        }
    }

    fun toggleCommentLike(comment: CommentItem) {
        viewModelScope.launch {
            repository.toggleCommentLike(comment)
        }
    }

    fun openShare(video: VideoItem) {
        _selectedVideoForShare.value = video
    }

    fun closeShare() {
        _selectedVideoForShare.value = null
    }

    fun openCreatorProfile(video: VideoItem) {
        _selectedCreatorProfile.value = video
    }

    fun closeCreatorProfile() {
        _selectedCreatorProfile.value = null
    }

    fun openSoundHub(video: VideoItem) {
        _selectedSoundVideo.value = video
    }

    fun closeSoundHub() {
        _selectedSoundVideo.value = null
    }

    fun openPlaybackOptions(video: VideoItem) {
        _selectedPlaybackOptionsVideo.value = video
    }

    fun closePlaybackOptions() {
        _selectedPlaybackOptionsVideo.value = null
    }

    fun launchCreateWithSound(soundTitle: String) {
        _selectedSoundVideo.value = null
        _preloadedSoundTitle.value = soundTitle
        _duetTargetVideo.value = null
        _currentNavTab.value = BottomNavTab.CREATE
    }

    fun launchDuetWithVideo(video: VideoItem) {
        _selectedVideoForShare.value = null
        _selectedPlaybackOptionsVideo.value = null
        _duetTargetVideo.value = video
        _preloadedSoundTitle.value = video.musicTitle
        _currentNavTab.value = BottomNavTab.CREATE
    }

    fun setShowLiveDialog(show: Boolean) {
        _showLiveDialog.value = show
    }

    fun enterLiveRoom(room: LiveRoom) {
        _showLiveDialog.value = false
        _activeLiveRoom.value = room
    }

    fun exitLiveRoom() {
        _activeLiveRoom.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun createPost(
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
    ) {
        viewModelScope.launch {
            val newId = repository.createVideo(
                caption = caption,
                hashtags = hashtags,
                musicTitle = musicTitle,
                visualType = visualType,
                filterName = filterName,
                overlayText = overlayText,
                overlayColorHex = overlayColorHex,
                mediaUri = mediaUri,
                duetSourceCreator = duetSourceCreator,
                durationSeconds = durationSeconds
            )
            _duetTargetVideo.value = null
            _preloadedSoundTitle.value = null
            _feedTab.value = FeedTab.FOR_YOU
            _jumpToVideoId.value = newId
            _currentNavTab.value = BottomNavTab.HOME
        }
    }

    fun deleteUserVideo(videoId: String) {
        viewModelScope.launch {
            repository.deleteUserVideo(videoId)
        }
    }

    fun updateProfile(displayName: String, handle: String, bio: String) {
        viewModelScope.launch {
            repository.updateUserProfile(displayName, handle, bio)
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun openDmDirectory() {
        _showDmDirectory.value = true
    }

    fun closeDmDirectory() {
        _showDmDirectory.value = false
    }

    fun openDirectMessagesWith(creatorId: String, creatorHandle: String, creatorName: String) {
        _selectedCreatorProfile.value = null
        _showDmDirectory.value = false
        _activeDmTarget.value = DmThreadTarget(creatorId, creatorHandle, creatorName)
    }

    fun closeDirectMessages() {
        _activeDmTarget.value = null
    }

    fun sendDirectMessage(text: String, sharedVideoId: String? = null) {
        val target = _activeDmTarget.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendDirectMessage(
                peerCreatorId = target.creatorId,
                peerHandle = target.creatorHandle,
                peerName = target.creatorName,
                messageText = text.trim(),
                senderIsMe = true,
                sharedVideoId = sharedVideoId
            )

            // Responsive creator reply in DM thread
            delay(900)
            val reply = when {
                text.contains("duet", ignoreCase = true) || text.contains("collab", ignoreCase = true) ->
                    "Yes! Tag me @${target.creatorHandle} when you drop the Duet 🔥"
                text.contains("sound", ignoreCase = true) || text.contains("track", ignoreCase = true) ->
                    "Just unlocked that sound for everyone in the Sound Hub 🎧"
                else ->
                    "Appreciate you! Catch you in the Fun Flick comments ✨"
            }
            repository.sendDirectMessage(
                peerCreatorId = target.creatorId,
                peerHandle = target.creatorHandle,
                peerName = target.creatorName,
                messageText = reply,
                senderIsMe = false
            )
        }
    }
}
