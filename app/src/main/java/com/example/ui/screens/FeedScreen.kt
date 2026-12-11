package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.VideoItem
import com.example.ui.components.AudioPlayerController
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.CreatorProfileModal
import com.example.ui.components.LiveStageOverlay
import com.example.ui.components.PlaybackOptionsSheet
import com.example.ui.components.ShareBottomSheet
import com.example.ui.components.SoundHubBottomSheet
import com.example.ui.components.VideoPlayerItem
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkGray
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokSurface
import com.example.ui.viewmodel.FeedTab
import com.example.ui.viewmodel.LiveRoom
import com.example.ui.viewmodel.TikTokViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: TikTokViewModel,
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val feedTab by viewModel.feedTab.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val playbackSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
    val isClearMode by viewModel.isClearMode.collectAsStateWithLifecycle()
    val autoScrollEnabled by viewModel.autoScrollEnabled.collectAsStateWithLifecycle()
    val jumpToVideoId by viewModel.jumpToVideoId.collectAsStateWithLifecycle()

    val selectedCommentVideo by viewModel.selectedVideoForComments.collectAsStateWithLifecycle()
    val selectedShareVideo by viewModel.selectedVideoForShare.collectAsStateWithLifecycle()
    val selectedCreatorVideo by viewModel.selectedCreatorProfile.collectAsStateWithLifecycle()
    val selectedSoundVideo by viewModel.selectedSoundVideo.collectAsStateWithLifecycle()
    val selectedPlaybackOptionsVideo by viewModel.selectedPlaybackOptionsVideo.collectAsStateWithLifecycle()
    val comments by viewModel.currentVideoComments.collectAsStateWithLifecycle()
    val showLiveDialog by viewModel.showLiveDialog.collectAsStateWithLifecycle()
    val activeLiveRoom by viewModel.activeLiveRoom.collectAsStateWithLifecycle()

    val displayVideos = remember(allVideos, feedTab) {
        if (feedTab == FeedTab.FOLLOWING) {
            val followingList = allVideos.filter { it.isFollowing }
            if (followingList.isEmpty()) allVideos else followingList
        } else {
            allVideos
        }
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { displayVideos.size }
    )

    // Jump to requested video when navigating from Discover, Profile, Sound Hub, or Create
    LaunchedEffect(jumpToVideoId, displayVideos) {
        val targetId = jumpToVideoId ?: return@LaunchedEffect
        val index = displayVideos.indexOfFirst { it.id == targetId }
        if (index >= 0) {
            pagerState.scrollToPage(index)
            viewModel.clearJumpToVideo()
        }
    }

    // Audio synthesizer controller
    val audioController = remember { AudioPlayerController(context) }

    DisposableEffect(Unit) {
        onDispose {
            audioController.stop()
        }
    }

    // React to page change, mute toggle, or LIVE room entry
    LaunchedEffect(pagerState.currentPage, isMuted, displayVideos, activeLiveRoom) {
        if (activeLiveRoom != null) {
            audioController.pausePlayback()
            return@LaunchedEffect
        }
        if (displayVideos.isNotEmpty() && pagerState.currentPage < displayVideos.size) {
            val currentVideo = displayVideos[pagerState.currentPage]
            audioController.setMuted(isMuted)
            audioController.startPlayback(currentVideo.visualType)
        }
    }

    // Record view count when settling on a page
    LaunchedEffect(pagerState.currentPage, displayVideos.size) {
        if (displayVideos.isNotEmpty() && pagerState.currentPage < displayVideos.size) {
            val currentVideo = displayVideos[pagerState.currentPage]
            delay(1200)
            viewModel.recordVideoView(currentVideo.id)
        }
    }

    val commentsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shareSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val creatorSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val soundHubSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val playbackOptionsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (displayVideos.isNotEmpty()) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("feed_vertical_pager")
            ) { page ->
                val video = displayVideos[page]
                VideoPlayerItem(
                    video = video,
                    isCurrentPage = pagerState.currentPage == page && activeLiveRoom == null,
                    isMuted = isMuted,
                    playbackSpeed = playbackSpeed,
                    isClearMode = isClearMode,
                    autoScrollEnabled = autoScrollEnabled,
                    hapticsEnabled = userProfile.hapticsEnabled,
                    onToggleMute = { viewModel.toggleMute() },
                    onCycleSpeed = {
                        val nextSpeed = when (playbackSpeed) {
                            1f -> 1.5f
                            1.5f -> 2f
                            2f -> 0.5f
                            else -> 1f
                        }
                        viewModel.setPlaybackSpeed(nextSpeed)
                    },
                    onExitClearMode = { viewModel.setClearMode(false) },
                    onOpenPlaybackOptions = { viewModel.openPlaybackOptions(video) },
                    onLikeClicked = { viewModel.toggleLike(video) },
                    onBookmarkClicked = { viewModel.toggleBookmark(video) },
                    onFollowClicked = { viewModel.toggleFollow(video.creatorId, video.isFollowing) },
                    onCommentClicked = { viewModel.openComments(video) },
                    onShareClicked = { viewModel.openShare(video) },
                    onCreatorClicked = { viewModel.openCreatorProfile(video) },
                    onSoundClicked = { viewModel.openSoundHub(video) },
                    onHashtagClicked = { tag -> viewModel.openHashtagInDiscover(tag) },
                    onVideoCompleted = {
                        if (displayVideos.size > 1) {
                            val nextPage = (page + 1) % displayVideos.size
                            scope.launch {
                                pagerState.animateScrollToPage(nextPage)
                            }
                        }
                    }
                )
            }
        }

        // Top Navigation Tabs & Header Actions
        if (!isClearMode) {
            TopFeedHeader(
                selectedTab = feedTab,
                onTabSelected = { viewModel.setFeedTab(it) },
                onLiveClicked = { viewModel.setShowLiveDialog(true) },
                onSearchClicked = onNavigateToSearch
            )
        }

        // Comments Bottom Sheet (with threaded replies)
        selectedCommentVideo?.let { commentVideo ->
            val latestVideo = allVideos.find { it.id == commentVideo.id } ?: commentVideo
            CommentsBottomSheet(
                video = latestVideo,
                comments = comments,
                currentUserHandle = userProfile.handle,
                sheetState = commentsSheetState,
                onDismiss = { viewModel.closeComments() },
                onAddComment = { text, replyToHandle, replyToId ->
                    viewModel.addComment(latestVideo.id, text, replyToHandle, replyToId)
                },
                onLikeComment = { comment -> viewModel.toggleCommentLike(comment) },
                onDeleteComment = { commentId -> viewModel.deleteComment(latestVideo.id, commentId) }
            )
        }

        // Share Bottom Sheet (with Duet & real System Share)
        selectedShareVideo?.let { shareVideo ->
            ShareBottomSheet(
                video = shareVideo,
                sheetState = shareSheetState,
                onDismiss = { viewModel.closeShare() },
                onShareCompleted = { viewModel.recordVideoShare(shareVideo.id) },
                onDuetClicked = { viewModel.launchDuetWithVideo(shareVideo) }
            )
        }

        // Creator Profile Modal (with Message & Jump to Creator Video)
        selectedCreatorVideo?.let { creatorVideo ->
            val latestCreatorVideo = allVideos.find { it.id == creatorVideo.id } ?: creatorVideo
            val creatorClips = remember(allVideos, latestCreatorVideo.creatorId) {
                allVideos.filter { it.creatorId == latestCreatorVideo.creatorId }
            }
            CreatorProfileModal(
                video = latestCreatorVideo,
                creatorVideos = creatorClips,
                sheetState = creatorSheetState,
                onDismiss = { viewModel.closeCreatorProfile() },
                onFollowToggled = {
                    viewModel.toggleFollow(latestCreatorVideo.creatorId, latestCreatorVideo.isFollowing)
                },
                onMessageClicked = {
                    viewModel.openDirectMessagesWith(
                        creatorId = latestCreatorVideo.creatorId,
                        creatorHandle = latestCreatorVideo.creatorHandle,
                        creatorName = latestCreatorVideo.creatorName
                    )
                },
                onVideoSelected = { picked ->
                    viewModel.closeCreatorProfile()
                    viewModel.jumpToVideoInFeed(picked.id)
                }
            )
        }

        // Sound Hub Bottom Sheet
        selectedSoundVideo?.let { soundVideo ->
            SoundHubBottomSheet(
                sourceVideo = soundVideo,
                allVideos = allVideos,
                sheetState = soundHubSheetState,
                onUseSound = { soundTitle ->
                    viewModel.launchCreateWithSound(soundTitle)
                },
                onSelectVideo = { picked ->
                    viewModel.closeSoundHub()
                    viewModel.jumpToVideoInFeed(picked.id)
                },
                onDismiss = { viewModel.closeSoundHub() }
            )
        }

        // Playback Options Sheet
        selectedPlaybackOptionsVideo?.let { optionsVideo ->
            val latestOptionsVideo = allVideos.find { it.id == optionsVideo.id } ?: optionsVideo
            PlaybackOptionsSheet(
                video = latestOptionsVideo,
                sheetState = playbackOptionsSheetState,
                currentSpeed = playbackSpeed,
                autoScrollEnabled = autoScrollEnabled,
                isClearMode = isClearMode,
                onSelectSpeed = { viewModel.setPlaybackSpeed(it) },
                onToggleAutoScroll = { viewModel.toggleAutoScroll() },
                onToggleClearMode = { viewModel.toggleClearMode() },
                onToggleBookmark = { viewModel.toggleBookmark(latestOptionsVideo) },
                onDuetClicked = { viewModel.launchDuetWithVideo(latestOptionsVideo) },
                onDismiss = { viewModel.closePlaybackOptions() }
            )
        }

        // LIVE directory dialog
        if (showLiveDialog) {
            LiveStreamsDialog(
                rooms = viewModel.liveRooms,
                onEnterRoom = { room -> viewModel.enterLiveRoom(room) },
                onDismiss = { viewModel.setShowLiveDialog(false) }
            )
        }

        // Full-Screen Interactive LIVE Stage
        activeLiveRoom?.let { room ->
            LiveStageOverlay(
                room = room,
                userHandle = userProfile.handle,
                onExit = { viewModel.exitLiveRoom() }
            )
        }
    }
}

@Composable
fun TopFeedHeader(
    selectedTab: FeedTab,
    onTabSelected: (FeedTab) -> Unit,
    onLiveClicked: () -> Unit,
    onSearchClicked: () -> Unit
) {
    var liveDotPulsing by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(800)
            liveDotPulsing = !liveDotPulsing
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_fun_flick_logo),
                contentDescription = "Fun Flick Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onLiveClicked)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("btn_live_feed")
            ) {
                Icon(
                    imageVector = Icons.Default.LiveTv,
                    contentDescription = "LIVE",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (liveDotPulsing) TikTokRed else Color.Transparent)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FeedHeaderTabItem(
                title = "Following",
                isSelected = selectedTab == FeedTab.FOLLOWING,
                onClick = { onTabSelected(FeedTab.FOLLOWING) },
                testTag = "tab_following"
            )

            Text(
                text = "|",
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 13.sp
            )

            FeedHeaderTabItem(
                title = "For You",
                isSelected = selectedTab == FeedTab.FOR_YOU,
                onClick = { onTabSelected(FeedTab.FOR_YOU) },
                testTag = "tab_for_you"
            )
        }

        IconButton(
            onClick = onSearchClicked,
            modifier = Modifier
                .size(36.dp)
                .testTag("btn_search_feed")
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun FeedHeaderTabItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Text(
            text = title,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
            fontSize = if (isSelected) 17.sp else 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(if (isSelected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun LiveStreamsDialog(
    rooms: List<LiveRoom>,
    onEnterRoom: (LiveRoom) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TikTokDarkGray,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TikTokRed)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Fun Flick LIVE", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tap a live broadcast below to join real-time sets, chat, and send hearts:",
                    color = Color(0xFFA6A7AE),
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp
                )
                rooms.forEach { room ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TikTokSurface)
                            .clickable { onEnterRoom(room) }
                            .padding(10.dp)
                            .testTag("live_room_${room.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(TikTokCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(room.accentEmoji, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = room.creatorName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${room.viewersCount} viewers • ${room.topicTag}",
                                color = TikTokRed,
                                fontSize = 11.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Join LIVE",
                            tint = TikTokCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { rooms.firstOrNull()?.let(onEnterRoom) ?: onDismiss() }) {
                Text("Join Top Live", color = TikTokCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        }
    )
}
