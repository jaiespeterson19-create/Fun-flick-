package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.VideoItem
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

data class HeartBurst(
    val id: Long,
    val offset: Offset,
    val rotation: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoPlayerItem(
    video: VideoItem,
    isCurrentPage: Boolean,
    isMuted: Boolean,
    playbackSpeed: Float,
    isClearMode: Boolean,
    autoScrollEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleMute: () -> Unit,
    onCycleSpeed: () -> Unit,
    onExitClearMode: () -> Unit,
    onOpenPlaybackOptions: () -> Unit,
    onLikeClicked: () -> Unit,
    onBookmarkClicked: () -> Unit,
    onFollowClicked: () -> Unit,
    onCommentClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onCreatorClicked: () -> Unit,
    onSoundClicked: () -> Unit,
    onHashtagClicked: (String) -> Unit,
    onVideoCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var showPlayPauseIndicator by remember { mutableStateOf(false) }
    var seekFeedbackLabel by remember { mutableStateOf<String?>(null) }
    var isScrubbing by remember { mutableStateOf(false) }
    val heartBursts = remember { mutableStateListOf<HeartBurst>() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var containerWidthPx by remember { mutableIntStateOf(1080) }
    var scrubberWidthPx by remember { mutableIntStateOf(1080) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isCurrentPage, isPlaying, playbackSpeed, autoScrollEnabled) {
        if (!isCurrentPage) {
            isPlaying = false
            playbackProgress = 0f
            return@LaunchedEffect
        }
        isPlaying = true
        val durationMs = (video.durationSeconds * 1000L).coerceAtLeast(8000L)
        val stepMs = 50L
        while (isActive) {
            if (isPlaying && !isScrubbing) {
                playbackProgress += (stepMs.toFloat() / durationMs) * playbackSpeed
                if (playbackProgress >= 1f) {
                    if (autoScrollEnabled) {
                        playbackProgress = 0f
                        onVideoCompleted()
                    } else {
                        playbackProgress = 0f
                    }
                }
            }
            delay(stepMs)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "disc_spin")
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (3500 / playbackSpeed).toInt().coerceAtLeast(1200), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )

    val noteOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "note_drift"
    )

    val scrubberHeight by animateDpAsState(
        targetValue = if (isScrubbing) 8.dp else 3.dp,
        label = "scrubber_height"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { containerWidthPx = it.width.coerceAtLeast(1) }
            .pointerInput(video.id, hapticsEnabled) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        val ratio = tapOffset.x / containerWidthPx.toFloat()
                        if (ratio < 0.24f) {
                            // Seek back 3s
                            val delta = 3f / video.durationSeconds.coerceAtLeast(8)
                            playbackProgress = (playbackProgress - delta).coerceIn(0f, 0.99f)
                            seekFeedbackLabel = "-3s"
                            scope.launch {
                                delay(650)
                                seekFeedbackLabel = null
                            }
                        } else if (ratio > 0.76f) {
                            // Seek forward 3s
                            val delta = 3f / video.durationSeconds.coerceAtLeast(8)
                            playbackProgress = (playbackProgress + delta).coerceIn(0f, 0.99f)
                            seekFeedbackLabel = "+3s"
                            scope.launch {
                                delay(650)
                                seekFeedbackLabel = null
                            }
                        } else {
                            // Center double tap -> Like + Heart burst
                            if (hapticsEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            if (!video.isLiked) {
                                onLikeClicked()
                            }
                            val burst = HeartBurst(
                                id = System.currentTimeMillis(),
                                offset = tapOffset,
                                rotation = (-20..20).random().toFloat()
                            )
                            heartBursts.add(burst)
                            scope.launch {
                                delay(900)
                                heartBursts.remove(burst)
                            }
                        }
                    },
                    onLongPress = {
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onOpenPlaybackOptions()
                    },
                    onTap = {
                        isPlaying = !isPlaying
                        showPlayPauseIndicator = true
                        scope.launch {
                            delay(600)
                            showPlayPauseIndicator = false
                        }
                    }
                )
            }
    ) {
        // Video Visual / Background (supports Duet split-screen, Picked Media URI, Filters, Stickers)
        VideoVisualContent(
            video = video,
            isPlaying = isPlaying,
            playbackProgress = playbackProgress
        )

        // Top & Bottom Gradient Shadows
        if (!isClearMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                        )
                    )
                    .align(Alignment.TopCenter)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                        )
                    )
                    .align(Alignment.BottomCenter)
            )
        }

        // Single tap Play/Pause indicator overlay
        AnimatedVisibility(
            visible = showPlayPauseIndicator && !isPlaying,
            enter = scaleIn(initialScale = 0.6f) + fadeIn(),
            exit = scaleOut(targetScale = 1.3f) + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Paused",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        // Seek -3s / +3s Feedback Indicator
        AnimatedVisibility(
            visible = seekFeedbackLabel != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut(),
            modifier = Modifier.align(
                if (seekFeedbackLabel == "-3s") Alignment.CenterStart else Alignment.CenterEnd
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = if (seekFeedbackLabel == "-3s") Icons.Default.FastRewind else Icons.Default.FastForward,
                    contentDescription = null,
                    tint = TikTokCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = seekFeedbackLabel ?: "",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Double-tap Floating Hearts Burst
        heartBursts.forEach { burst ->
            AnimatedHeartBurst(burst = burst)
        }

        // Top-right Utility Pills (Speed, Auto-Scroll indicator, Mute, More Options)
        if (!isClearMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 54.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (autoScrollEnabled) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(TikTokCyan.copy(alpha = 0.22f))
                            .border(1.dp, TikTokCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesomeMotion,
                                contentDescription = "Auto-scroll active",
                                tint = TikTokCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Auto",
                                color = TikTokCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Speed Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { onCycleSpeed() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("btn_speed_pill")
                ) {
                    val speedText = if (playbackSpeed == 1f) "1x" else "${playbackSpeed}x"
                    Text(
                        text = speedText,
                        color = if (playbackSpeed != 1f) TikTokYellow else Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Mute Toggle
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .testTag("btn_mute_toggle")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Playback Options Drawer
                IconButton(
                    onClick = onOpenPlaybackOptions,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .testTag("btn_playback_options")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = "Playback options",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            // Clear Mode Exit Pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 28.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .clickable { onExitClearMode() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("btn_exit_clear_mode")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Exit Clear Mode",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Exit Clear Mode",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Right Action Sidebar
        if (!isClearMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CreatorAvatarButton(
                    video = video,
                    onCreatorClicked = onCreatorClicked,
                    onFollowClicked = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onFollowClicked()
                    }
                )

                ActionIcon(
                    icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    count = formatCount(video.likeCount),
                    label = "Like",
                    tint = if (video.isLiked) TikTokRed else Color.White,
                    testTag = "btn_like_${video.id}",
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLikeClicked()
                    }
                )

                ActionIcon(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    count = formatCount(video.commentCount),
                    label = "Comment",
                    tint = Color.White,
                    testTag = "btn_comment_${video.id}",
                    onClick = onCommentClicked
                )

                ActionIcon(
                    icon = if (video.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    count = formatCount(video.bookmarkCount),
                    label = "Bookmark",
                    tint = if (video.isBookmarked) TikTokYellow else Color.White,
                    testTag = "btn_bookmark_${video.id}",
                    onClick = onBookmarkClicked
                )

                ActionIcon(
                    icon = Icons.Filled.Reply,
                    count = formatCount(video.shareCount),
                    label = "Share",
                    tint = Color.White,
                    iconModifier = Modifier.graphicsLayer(scaleX = -1f),
                    testTag = "btn_share_${video.id}",
                    onClick = onShareClicked
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Spinning Music Disc (opens Sound Hub!)
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { onSoundClicked() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaying) {
                        Text(
                            text = "♪",
                            color = Color.White.copy(alpha = 1f - noteOffset),
                            fontSize = (12 + noteOffset * 6).sp,
                            modifier = Modifier
                                .offset(
                                    x = (-16 - noteOffset * 18).dp,
                                    y = (-12 - noteOffset * 32).dp
                                )
                                .rotate(-15f + noteOffset * 30f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF161616))
                            .border(1.5.dp, Color(0xFF333333), CircleShape)
                            .rotate(if (isPlaying) discRotation else 0f)
                            .testTag("music_disc"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color(0xFF262626), CircleShape)
                        )
                        if (video.creatorAvatarResId != null) {
                            Image(
                                painter = painterResource(id = video.creatorAvatarResId),
                                contentDescription = "Audio track cover",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(TikTokCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom-Left Info Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.76f)
                    .padding(start = 16.dp, bottom = 22.dp)
            ) {
                // Duet Badge if applicable
                if (!video.duetSourceCreator.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TikTokCyan.copy(alpha = 0.2f))
                            .border(1.dp, TikTokCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Duet with @${video.duetSourceCreator}",
                            color = TikTokCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Handle + Verified + View Count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onCreatorClicked() }
                ) {
                    Text(
                        text = "@${video.creatorHandle}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("txt_creator_handle")
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(TikTokCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Verified",
                            tint = Color.Black,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• ${formatCount(video.viewCount)} views",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Expandable Caption
                var isCaptionExpanded by remember { mutableStateOf(false) }
                Text(
                    text = video.caption,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    maxLines = if (isCaptionExpanded) 6 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clickable { isCaptionExpanded = !isCaptionExpanded }
                        .testTag("txt_caption")
                )

                // Interactive Hashtag Chips
                val tags = remember(video.hashtags) {
                    video.hashtags.split(" ").filter { it.startsWith("#") && it.length > 1 }.take(4)
                }
                if (tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tags.forEach { tag ->
                            Text(
                                text = tag,
                                color = TikTokCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.35f))
                                    .clickable { onHashtagClicked(tag) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Audio track ticker (opens Sound Hub)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .clickable { onSoundClicked() }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("btn_sound_ticker")
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Music",
                        tint = TikTokYellow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${video.musicTitle} • ${video.musicArtist}",
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Scrubbing Timecode Pill
        if (isScrubbing) {
            val totalSecs = video.durationSeconds.coerceAtLeast(8)
            val currentSecs = (playbackProgress * totalSecs).roundToInt().coerceIn(0, totalSecs)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${formatSeconds(currentSecs)} / ${formatSeconds(totalSecs)}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Interactive Playback Scrubber Bar at the bottom edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .align(Alignment.BottomCenter)
                .onSizeChanged { scrubberWidthPx = it.width.coerceAtLeast(1) }
                .pointerInput(video.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { isScrubbing = true },
                        onDragEnd = { isScrubbing = false },
                        onDragCancel = { isScrubbing = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val newProgress = (change.position.x / scrubberWidthPx.toFloat()).coerceIn(0f, 1f)
                            playbackProgress = newProgress
                        }
                    )
                }
                .pointerInput(video.id) {
                    detectTapGestures { offset ->
                        playbackProgress = (offset.x / scrubberWidthPx.toFloat()).coerceIn(0f, 1f)
                    }
                },
            contentAlignment = Alignment.BottomStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(scrubberHeight)
                    .background(Color.White.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(playbackProgress.coerceIn(0f, 1f))
                        .height(scrubberHeight)
                        .background(if (isScrubbing) TikTokCyan else Color.White)
                )
            }
        }
    }
}

private fun formatSeconds(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", mins, secs)
}

@Composable
private fun CreatorAvatarButton(
    video: VideoItem,
    onCreatorClicked: () -> Unit,
    onFollowClicked: () -> Unit
) {
    val followScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.size(50.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color.White, CircleShape)
                .clickable { onCreatorClicked() }
                .testTag("avatar_${video.creatorHandle}"),
            contentAlignment = Alignment.Center
        ) {
            if (video.creatorAvatarResId != null) {
                Image(
                    painter = painterResource(id = video.creatorAvatarResId),
                    contentDescription = "Avatar for ${video.creatorName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF2E3244)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = video.creatorName.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 8.dp)
                .scale(followScale.value)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (video.isFollowing) Color.White else TikTokRed)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    scope.launch {
                        followScale.animateTo(1.35f, spring())
                        followScale.animateTo(1f, spring())
                    }
                    onFollowClicked()
                }
                .testTag("btn_follow_${video.creatorId}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (video.isFollowing) "✓" else "+",
                color = if (video.isFollowing) TikTokRed else Color.White,
                fontSize = if (video.isFollowing) 12.sp else 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActionIcon(
    icon: ImageVector,
    count: String,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    iconModifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    scale.animateTo(1.25f, tween(100))
                    scale.animateTo(1f, spring())
                }
                onClick()
            }
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = iconModifier
                .size(34.dp)
                .scale(scale.value)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = count,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AnimatedHeartBurst(burst: HeartBurst) {
    val scale = remember { Animatable(0.2f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(burst.id) {
        scale.animateTo(
            targetValue = 1.3f,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f)
        )
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
        )
    }

    Icon(
        imageVector = Icons.Filled.Favorite,
        contentDescription = null,
        tint = TikTokRed,
        modifier = Modifier
            .offset {
                IntOffset(
                    (burst.offset.x - 45).roundToInt(),
                    (burst.offset.y - 45).roundToInt()
                )
            }
            .scale(scale.value)
            .rotate(burst.rotation)
            .graphicsLayer(alpha = alpha.value)
            .size(90.dp)
    )
}

@Composable
private fun VideoVisualContent(
    video: VideoItem,
    isPlaying: Boolean,
    playbackProgress: Float
) {
    val subtleZoom by animateFloatAsState(
        targetValue = if (isPlaying) 1.06f else 1.0f,
        animationSpec = tween(durationMillis = 8000, easing = LinearEasing),
        label = "camera_pan"
    )
    val colorFilter = remember(video.filterName) { FunFlickFilters.colorFilterFor(video.filterName) }
    val tintOverlay = remember(video.filterName) { FunFlickFilters.tintOverlayFor(video.filterName) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!video.duetSourceCreator.isNullOrBlank()) {
            // Split-Screen Duet Mode
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    SingleVisualSurface(
                        video = video,
                        subtleZoom = subtleZoom,
                        playbackProgress = playbackProgress,
                        isPlaying = isPlaying,
                        colorFilter = colorFilter
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 110.dp, start = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "@${video.creatorHandle}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    DynamicCanvasBackground(
                        style = "synthwave",
                        progress = playbackProgress,
                        isPlaying = isPlaying
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 110.dp, end = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "@${video.duetSourceCreator}",
                            color = TikTokCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            SingleVisualSurface(
                video = video,
                subtleZoom = subtleZoom,
                playbackProgress = playbackProgress,
                isPlaying = isPlaying,
                colorFilter = colorFilter
            )
        }

        // Color filter atmosphere tint
        if (tintOverlay != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tintOverlay)
            )
        }

        // User Text Sticker Overlay (if set in Studio)
        if (video.overlayText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp)
                    .offset(y = (-64).dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .border(1.5.dp, Color(video.overlayColorHex).copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = video.overlayText,
                    color = Color(video.overlayColorHex),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        EqualizerOverlay(progress = playbackProgress, isPlaying = isPlaying)
    }
}

@Composable
private fun SingleVisualSurface(
    video: VideoItem,
    subtleZoom: Float,
    playbackProgress: Float,
    isPlaying: Boolean,
    colorFilter: androidx.compose.ui.graphics.ColorFilter?
) {
    when {
        !video.mediaUri.isNullOrBlank() -> {
            AsyncImage(
                model = video.mediaUri,
                contentDescription = video.caption,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = subtleZoom
                        scaleY = subtleZoom
                    }
            )
        }
        video.backgroundDrawableResId != null -> {
            Image(
                painter = painterResource(id = video.backgroundDrawableResId),
                contentDescription = video.caption,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = subtleZoom
                        scaleY = subtleZoom
                    }
            )
        }
        else -> {
            DynamicCanvasBackground(
                style = video.visualType,
                progress = playbackProgress,
                isPlaying = isPlaying
            )
        }
    }
}

@Composable
private fun DynamicCanvasBackground(
    style: String,
    progress: Float,
    isPlaying: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        when (style) {
            "synthwave" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D0221),
                            Color(0xFF241734),
                            Color(0xFF2E0854),
                            Color(0xFFFF2A85)
                        )
                    )
                )
                drawCircle(
                    color = Color(0xFFFF5E36),
                    radius = width * 0.28f,
                    center = Offset(width * 0.5f, height * 0.45f)
                )
                val horizonY = height * 0.55f
                for (i in 0..12) {
                    val y = horizonY + (i * i * 3.5f)
                    if (y <= height) {
                        drawLine(
                            color = Color(0xFF25F4EE).copy(alpha = 0.4f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 2f
                        )
                    }
                }
            }
            "fitness" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF141419),
                            Color(0xFF1F2937),
                            Color(0xFF111827)
                        )
                    )
                )
                val shift = (progress * width) % (width / 3)
                for (x in -width.toInt()..width.toInt() * 2 step 120) {
                    drawLine(
                        color = Color(0xFFFE2C55).copy(alpha = 0.22f),
                        start = Offset(x.toFloat() + shift, 0f),
                        end = Offset(x.toFloat() + shift - 180f, height),
                        strokeWidth = 4f
                    )
                }
            }
            else -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF221533), Color(0xFF070709)),
                        center = Offset(width * 0.5f, height * 0.4f),
                        radius = width * 0.8f
                    )
                )
            }
        }
    }
}

@Composable
private fun EqualizerOverlay(progress: Float, isPlaying: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .padding(horizontal = 24.dp)
    ) {
        val bars = 36
        val barWidth = size.width / (bars * 1.6f)
        for (i in 0 until bars) {
            val wave = if (isPlaying) {
                sin((i * 0.4) + (progress * 25.0)).toFloat() * 0.5f + 0.5f
            } else {
                0.2f
            }
            val barHeight = size.height * (0.2f + wave * 0.75f)
            val x = i * (barWidth * 1.6f)
            val y = size.height - barHeight

            drawRoundRect(
                color = Color.White.copy(alpha = 0.18f),
                topLeft = Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
            )
        }
    }
}

fun formatCount(count: Long): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}
