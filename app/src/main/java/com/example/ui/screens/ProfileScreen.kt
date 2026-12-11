package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.UserProfileEntity
import com.example.data.model.VideoItem
import com.example.ui.components.formatCount
import com.example.ui.theme.TikTokBorder
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkGray
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokSurface
import com.example.ui.theme.TikTokYellow
import com.example.ui.viewmodel.TikTokViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: TikTokViewModel,
    onVideoSelected: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedProfileTab by remember { mutableIntStateOf(0) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAnalyticsSheet by remember { mutableStateOf(false) }
    var showFindFriendsSheet by remember { mutableStateOf(false) }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userCreatedVideos by viewModel.userCreatedVideos.collectAsStateWithLifecycle()
    val likedVideos by viewModel.likedVideos.collectAsStateWithLifecycle()
    val bookmarkedVideos by viewModel.bookmarkedVideos.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()

    val followingCount = remember(allVideos) {
        147 + allVideos.distinctBy { it.creatorId }.count { it.isFollowing }
    }
    val totalUserLikes = remember(userCreatedVideos) {
        128500L + userCreatedVideos.sumOf { it.likeCount }
    }

    val analyticsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val friendsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { showFindFriendsSheet = true },
                modifier = Modifier.testTag("btn_find_friends")
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = "Find friends",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = userProfile.displayName,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("txt_profile_name")
            )

            IconButton(
                onClick = { showAnalyticsSheet = true },
                modifier = Modifier.testTag("btn_creator_analytics")
            ) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = "Creator Analytics & Settings",
                    tint = TikTokCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.6.dp)
                .background(TikTokBorder)
        )

        // Profile Details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .border(2.dp, TikTokCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_avatar_alex),
                    contentDescription = "My Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "@${userProfile.handle}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(count = followingCount.toString(), label = "Following")
                StatItem(count = "34.2K", label = "Followers")
                StatItem(count = formatCount(totalUserLikes), label = "Likes")
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showEditProfileDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TikTokSurface,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("btn_edit_profile")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Follow @${userProfile.handle} on Fun Flick! https://funflick.app/@${userProfile.handle}"
                            )
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Fun Flick Profile"))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("btn_share_profile")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = userProfile.bio,
                color = Color(0xFFAFAFC0),
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Tabs: Videos | Liked | Saved
        val tabTitles = listOf("Videos", "Liked", "Saved")
        TabRow(
            selectedTabIndex = selectedProfileTab,
            containerColor = Color.Black,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedProfileTab]),
                    color = Color.White,
                    height = 2.dp
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedProfileTab == index,
                    onClick = { selectedProfileTab = index },
                    icon = {
                        Icon(
                            imageVector = when (index) {
                                0 -> Icons.Default.GridOn
                                1 -> Icons.Default.Favorite
                                else -> Icons.Default.Bookmark
                            },
                            contentDescription = title,
                            tint = if (selectedProfileTab == index) {
                                when (index) {
                                    1 -> TikTokRed
                                    2 -> TikTokYellow
                                    else -> Color.White
                                }
                            } else Color(0xFF686972),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }
        }

        val activeVideosList = when (selectedProfileTab) {
            0 -> userCreatedVideos
            1 -> likedVideos
            else -> bookmarkedVideos
        }

        if (activeVideosList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (selectedProfileTab) {
                            0 -> "No Fun Flick clips posted yet"
                            1 -> "No liked videos yet"
                            else -> "No saved favorites yet"
                        },
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (selectedProfileTab) {
                            0 -> "Tap the '+' button to record or upload your first Fun Flick clip!"
                            1 -> "Double tap any video in the feed to like it and save it here!"
                            else -> "Tap the bookmark icon on videos to save your favorites!"
                        },
                        color = Color(0xFF7E7F86),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(activeVideosList, key = { it.id }) { video ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .background(Color(0xFF1E202B))
                            .clickable { onVideoSelected(video) }
                    ) {
                        when {
                            !video.mediaUri.isNullOrBlank() -> {
                                AsyncImage(
                                    model = video.mediaUri,
                                    contentDescription = video.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            video.backgroundDrawableResId != null -> {
                                Image(
                                    painter = painterResource(id = video.backgroundDrawableResId),
                                    contentDescription = video.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF28123F), Color(0xFF0A0A12))
                                            )
                                        )
                                )
                            }
                        }

                        if (selectedProfileTab == 0 && video.isUserCreated) {
                            IconButton(
                                onClick = { viewModel.deleteUserVideo(video.id) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                                    .padding(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete clip",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = formatCount(video.viewCount),
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog (Persisted in Room)
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(userProfile.displayName) }
        var tempHandle by remember { mutableStateOf(userProfile.handle) }
        var tempBio by remember { mutableStateOf(userProfile.bio) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = TikTokDarkGray,
            title = {
                Text("Edit Profile", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Display Name", color = Color(0xFFA5A6AD)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = TikTokCyan,
                            unfocusedBorderColor = TikTokBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tempHandle,
                        onValueChange = { tempHandle = it },
                        label = { Text("Handle", color = Color(0xFFA5A6AD)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = TikTokCyan,
                            unfocusedBorderColor = TikTokBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tempBio,
                        onValueChange = { tempBio = it },
                        label = { Text("Bio", color = Color(0xFFA5A6AD)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = TikTokCyan,
                            unfocusedBorderColor = TikTokBorder
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateProfile(tempName, tempHandle, tempBio)
                    showEditProfileDialog = false
                }) {
                    Text("Save", color = TikTokCyan, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    // Creator Analytics & Preferences Sheet
    if (showAnalyticsSheet) {
        CreatorAnalyticsSheet(
            userProfile = userProfile,
            allVideos = allVideos,
            userCreatedVideos = userCreatedVideos,
            likedCount = likedVideos.size,
            savedCount = bookmarkedVideos.size,
            sheetState = analyticsSheetState,
            onToggleAutoScroll = { viewModel.toggleAutoScroll() },
            onToggleHaptics = { viewModel.updateHapticsEnabled(!userProfile.hapticsEnabled) },
            onDismiss = { showAnalyticsSheet = false }
        )
    }

    // Find Friends / Suggested Creators Sheet
    if (showFindFriendsSheet) {
        FindFriendsSheet(
            creators = allVideos.distinctBy { it.creatorId }.filter { it.creatorId != "current_user" },
            sheetState = friendsSheetState,
            onToggleFollow = { creator ->
                viewModel.toggleFollow(creator.creatorId, creator.isFollowing)
            },
            onDismiss = { showFindFriendsSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatorAnalyticsSheet(
    userProfile: UserProfileEntity,
    allVideos: List<VideoItem>,
    userCreatedVideos: List<VideoItem>,
    likedCount: Int,
    savedCount: Int,
    sheetState: androidx.compose.material3.SheetState,
    onToggleAutoScroll: () -> Unit,
    onToggleHaptics: () -> Unit,
    onDismiss: () -> Unit
) {
    val totalViews = (userCreatedVideos.sumOf { it.viewCount } + 48200L)
    val totalLikes = (userCreatedVideos.sumOf { it.likeCount } + 6420L)
    val weeklyData = listOf(
        "Mon" to 0.42f,
        "Tue" to 0.58f,
        "Wed" to 0.49f,
        "Thu" to 0.76f,
        "Fri" to 0.92f,
        "Sat" to 0.84f,
        "Sun" to 1.0f
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokDarkGray,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.8f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Creator Studio & Settings",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // KPI Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnalyticsKpiCard("7d Views", formatCount(totalViews), TikTokCyan, Modifier.weight(1f))
                AnalyticsKpiCard("Total Likes", formatCount(totalLikes), TikTokRed, Modifier.weight(1f))
                AnalyticsKpiCard("Saved / Liked", "$savedCount / $likedCount", TikTokYellow, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Weekly Audience Reach",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Custom Canvas Engagement Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TikTokSurface)
                    .padding(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val barCount = weeklyData.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.45f
                        weeklyData.forEachIndexed { idx, (_, ratio) ->
                            val barHeight = size.height * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = size.height - barHeight
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    listOf(TikTokCyan, TikTokRed)
                                ),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        weeklyData.forEach { (day, _) ->
                            Text(day, color = Color(0xFF8A8B91), fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Playback Preferences",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TikTokSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-Scroll Feed", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Advance automatically after each clip", color = Color(0xFF86878B), fontSize = 11.sp)
                }
                Switch(
                    checked = userProfile.autoScrollEnabled,
                    onCheckedChange = { onToggleAutoScroll() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = TikTokCyan)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TikTokSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Haptic Micro-Feedback", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tactile pulse on likes & double-taps", color = Color(0xFF86878B), fontSize = 11.sp)
                }
                Switch(
                    checked = userProfile.hapticsEnabled,
                    onCheckedChange = { onToggleHaptics() },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = TikTokCyan)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TikTokSurface)
            .padding(12.dp)
    ) {
        Text(text = label, color = Color(0xFF8A8B91), fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FindFriendsSheet(
    creators: List<VideoItem>,
    sheetState: androidx.compose.material3.SheetState,
    onToggleFollow: (VideoItem) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokDarkGray,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.7f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Suggested Creators", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(creators, key = { it.creatorId }) { creator ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TikTokSurface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TikTokCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = creator.creatorName.take(1),
                                color = TikTokCyan,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(creator.creatorName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("@${creator.creatorHandle}", color = Color(0xFF8A8B91), fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onToggleFollow(creator) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (creator.isFollowing) Color(0xFF2F3240) else TikTokRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (creator.isFollowing) "Following" else "Follow",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color(0xFF86878B),
            fontSize = 12.sp
        )
    }
}
