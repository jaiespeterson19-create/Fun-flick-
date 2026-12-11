package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.components.AudioPlayerController
import com.example.ui.components.FunFlickFilters
import com.example.ui.theme.TikTokBorder
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkGray
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokSurface
import com.example.ui.theme.TikTokYellow
import com.example.ui.viewmodel.TikTokViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun CreateVideoScreen(
    viewModel: TikTokViewModel,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preloadedSound by viewModel.preloadedSoundTitle.collectAsStateWithLifecycle()
    val duetTargetVideo by viewModel.duetTargetVideo.collectAsStateWithLifecycle()

    var isRecording by remember { mutableStateOf(false) }
    var countdownSecondsLeft by remember { mutableIntStateOf(0) }
    var recordedSeconds by remember { mutableIntStateOf(0) }
    var recordProgress by remember { mutableFloatStateOf(0f) }
    var hasRecordedClip by remember { mutableStateOf(false) }

    // Studio options
    var selectedDurationMode by remember { mutableStateOf("15s") } // "15s", "60s", "Photo"
    var isFrontCamera by remember { mutableStateOf(false) }
    var timerDelaySeconds by remember { mutableIntStateOf(0) } // 0, 3, 10
    var selectedSpeed by remember { mutableStateOf("1x") }
    var selectedFilter by remember { mutableStateOf("Vibrant") }
    var selectedSound by remember(preloadedSound) {
        mutableStateOf(preloadedSound ?: "Original Sound - Fun Flick")
    }
    var selectedStyle by remember { mutableStateOf("dance") }
    var pickedMediaUri by remember { mutableStateOf<String?>(null) }
    var showSoundPicker by remember { mutableStateOf(false) }

    // Post editor details
    var captionText by remember { mutableStateOf("") }
    var stickerText by remember { mutableStateOf("") }
    var stickerColorHex by remember { mutableLongStateOf(0xFFFFFFFFL) }
    val hashtagsList = listOf("#fyp", "#viral", "#dance", "#funflick", "#creator", "#trending")

    BackHandler {
        if (hasRecordedClip) {
            hasRecordedClip = false
            recordProgress = 0f
            recordedSeconds = 0
        } else {
            onCancel()
        }
    }

    // Photo Picker (zero storage permissions needed)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyUriToInternalStorage(context, uri)
                pickedMediaUri = savedPath ?: uri.toString()
                hasRecordedClip = true
            }
        }
    }

    // Countdown before recording
    LaunchedEffect(countdownSecondsLeft) {
        if (countdownSecondsLeft > 0) {
            delay(1000)
            if (countdownSecondsLeft == 1) {
                countdownSecondsLeft = 0
                isRecording = true
            } else {
                countdownSecondsLeft -= 1
            }
        }
    }

    // Timer effect when recording
    LaunchedEffect(isRecording, selectedDurationMode) {
        if (isRecording) {
            val maxSeconds = if (selectedDurationMode == "60s") 60 else 15
            while (isRecording && recordedSeconds < maxSeconds) {
                delay(100)
                val speedMultiplier = when (selectedSpeed) {
                    "2x" -> 1.5f
                    "3x" -> 2f
                    "0.5x" -> 0.7f
                    else -> 1f
                }
                recordProgress += (0.1f / maxSeconds) * speedMultiplier
                if (recordProgress >= 1f) {
                    recordProgress = 1f
                    isRecording = false
                    hasRecordedClip = true
                }
                recordedSeconds = (recordProgress * maxSeconds).toInt()
            }
        }
    }

    val infinitePulse = rememberInfiniteTransition(label = "rec_pulse")
    val pulseAlpha by infinitePulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (!hasRecordedClip) {
            // CAMERA / DUET VIEWFINDER
            CameraViewfinder(
                filter = selectedFilter,
                isFrontCamera = isFrontCamera,
                duetCreatorHandle = duetTargetVideo?.creatorHandle,
                isRecording = isRecording
            )

            // Top Header: Close, Sound Picker, Timer Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("btn_close_camera")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Sound Banner (opens Sound Picker Dialog)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable { showSoundPicker = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("btn_studio_sound_picker"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = TikTokYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = selectedSound,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                if (isRecording) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(TikTokRed.copy(alpha = pulseAlpha))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "00:${if (recordedSeconds < 10) "0$recordedSeconds" else "$recordedSeconds"}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isFrontCamera) "Front" else "Back",
                            color = TikTokCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Duet Banner if in Duet Mode
            if (duetTargetVideo != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TikTokCyan.copy(alpha = 0.22f))
                        .border(1.dp, TikTokCyan, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = TikTokCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Duet Split-Screen with @${duetTargetVideo!!.creatorHandle}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Countdown Overlay (3... 2... 1...)
            AnimatedVisibility(
                visible = countdownSecondsLeft > 0,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(3.dp, TikTokCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = countdownSecondsLeft.toString(),
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Right Toolbar (Flip, Speed, Filter, Timer)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CameraToolItem(
                    icon = Icons.Default.FlipCameraAndroid,
                    label = if (isFrontCamera) "Front" else "Flip",
                    onClick = { isFrontCamera = !isFrontCamera }
                )
                CameraToolItem(
                    icon = Icons.Default.Speed,
                    label = selectedSpeed,
                    onClick = {
                        selectedSpeed = when (selectedSpeed) {
                            "1x" -> "2x"
                            "2x" -> "3x"
                            "3x" -> "0.5x"
                            else -> "1x"
                        }
                    }
                )
                CameraToolItem(
                    icon = Icons.Default.AutoAwesome,
                    label = selectedFilter,
                    onClick = {
                        val filters = FunFlickFilters.availableFilters
                        val nextIdx = (filters.indexOf(selectedFilter) + 1) % filters.size
                        selectedFilter = filters[nextIdx]
                    }
                )
                CameraToolItem(
                    icon = Icons.Default.Timer,
                    label = if (timerDelaySeconds == 0) "Timer" else "${timerDelaySeconds}s",
                    onClick = {
                        timerDelaySeconds = when (timerDelaySeconds) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                    }
                )
            }

            // Bottom Recording Controls + Gallery Upload
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Filter Quick Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    items(FunFlickFilters.availableFilters) { filterName ->
                        val isSelected = selectedFilter == filterName
                        Text(
                            text = filterName,
                            color = if (isSelected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) TikTokCyan else Color.Black.copy(alpha = 0.55f))
                                .clickable { selectedFilter = filterName }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Recording Mode Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    listOf("15s", "60s", "Photo").forEach { mode ->
                        val isSelected = selectedDurationMode == mode
                        Text(
                            text = mode,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable { selectedDurationMode = mode }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Effects / Studio style shortcut
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedStyle = when (selectedStyle) {
                                    "dance" -> "synthwave"
                                    "synthwave" -> "fitness"
                                    "fitness" -> "cooking"
                                    else -> "dance"
                                }
                            }
                            .padding(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (selectedStyle) {
                                    "synthwave" -> "🎹"
                                    "fitness" -> "⚡"
                                    "cooking" -> "🍜"
                                    else -> "💃"
                                },
                                fontSize = 20.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Vibe", color = Color.White, fontSize = 10.sp)
                    }

                    // Big Record Button with Progress Ring
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clickable {
                                if (selectedDurationMode == "Photo") {
                                    hasRecordedClip = true
                                } else if (!isRecording && countdownSecondsLeft == 0) {
                                    if (timerDelaySeconds > 0) {
                                        countdownSecondsLeft = timerDelaySeconds
                                    } else {
                                        isRecording = true
                                    }
                                } else if (isRecording) {
                                    isRecording = false
                                    hasRecordedClip = true
                                }
                            }
                            .testTag("btn_record_video"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.3f),
                                style = Stroke(width = 5.dp.toPx())
                            )
                            if (recordProgress > 0f) {
                                drawArc(
                                    color = TikTokRed,
                                    startAngle = -90f,
                                    sweepAngle = recordProgress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(if (isRecording) 36.dp else 66.dp)
                                .clip(if (isRecording) RoundedCornerShape(8.dp) else CircleShape)
                                .background(if (selectedDurationMode == "Photo") Color.White else TikTokRed)
                        )
                    }

                    // Upload from Gallery (Zero-Permission Photo Picker)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(6.dp)
                            .testTag("btn_upload_gallery")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload photo",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Upload", color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        } else {
            // POST / PUBLISH EDITOR FLOW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        hasRecordedClip = false
                        recordProgress = 0f
                        recordedSeconds = 0
                        pickedMediaUri = null
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Fun Flick Studio • Post",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Preview Thumbnail + Caption Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(92.dp)
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TikTokSurface)
                            .border(1.dp, TikTokBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!pickedMediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = pickedMediaUri,
                                contentDescription = "Picked media preview",
                                contentScale = ContentScale.Crop,
                                colorFilter = FunFlickFilters.colorFilterFor(selectedFilter),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF28123F), Color(0xFF0A0C16))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (duetTargetVideo != null) "🎬 Duet" else "🎬 Clip",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (stickerText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = stickerText,
                                    color = Color(stickerColorHex),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2
                                )
                            }
                        }

                        // Filter badge
                        Text(
                            text = selectedFilter,
                            color = TikTokCyan,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    OutlinedTextField(
                        value = captionText,
                        onValueChange = { captionText = it },
                        placeholder = {
                            Text(
                                text = "Describe your Fun Flick, add hashtags, or mention friends...",
                                color = Color(0xFF7E7F86),
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(122.dp)
                            .testTag("input_caption"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TikTokSurface,
                            unfocusedContainerColor = TikTokSurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = TikTokCyan,
                            unfocusedBorderColor = TikTokBorder
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Floating Text Sticker Editor
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = null,
                        tint = TikTokCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Video Text Sticker Overlay",
                        color = Color(0xFFA7A8AF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = stickerText,
                    onValueChange = { if (it.length <= 36) stickerText = it },
                    placeholder = {
                        Text(
                            text = "Add bold floating sticker text (optional)...",
                            color = Color(0xFF7E7F86),
                            fontSize = 12.5.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_sticker_text"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TikTokSurface,
                        unfocusedContainerColor = TikTokSurface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TikTokCyan,
                        unfocusedBorderColor = TikTokBorder
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        0xFFFFFFFFL to "White",
                        0xFF25F4EEL to "Cyan",
                        0xFFFE2C55L to "Neon Red",
                        0xFFFACE15L to "Gold"
                    ).forEach { (hex, name) ->
                        val selected = stickerColorHex == hex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(hex).copy(alpha = 0.22f) else TikTokSurface)
                                .border(
                                    1.dp,
                                    if (selected) Color(hex) else TikTokBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { stickerColorHex = hex }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = name,
                                color = Color(hex),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hashtags Quick Adder
                Text(
                    text = "Add Hashtags",
                    color = Color(0xFFA7A8AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hashtagsList) { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(TikTokSurface)
                                .clickable {
                                    captionText = if (captionText.contains(tag)) captionText else "$captionText $tag".trim()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = tag, color = TikTokCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Visual Style Category Selector
                Text(
                    text = "Video Category / Vibe",
                    color = Color(0xFFA7A8AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("dance" to "💃 Dance", "cooking" to "🍜 Food", "synthwave" to "🎹 Music", "fitness" to "⚡ Energy").forEach { (type, label) ->
                        val isSelected = selectedStyle == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) TikTokRed else TikTokSurface)
                                .clickable { selectedStyle = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val finalCaption = if (captionText.isBlank()) "My new Fun Flick drop! 🔥👟 #fyp #funflick" else captionText.trim()
                        val duration = if (selectedDurationMode == "60s") 30 else 15
                        viewModel.createPost(
                            caption = finalCaption,
                            hashtags = "#fyp #viral #funflick",
                            musicTitle = selectedSound,
                            visualType = selectedStyle,
                            filterName = selectedFilter,
                            overlayText = stickerText.trim(),
                            overlayColorHex = stickerColorHex,
                            mediaUri = pickedMediaUri,
                            duetSourceCreator = duetTargetVideo?.creatorHandle,
                            durationSeconds = duration
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TikTokRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_publish_post")
                ) {
                    Text(
                        text = "Post to Fun Flick",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showSoundPicker) {
        SoundPickerDialog(
            currentSound = selectedSound,
            onSelectSound = {
                selectedSound = it
                showSoundPicker = false
            },
            onDismiss = { showSoundPicker = false }
        )
    }
}

private suspend fun copyUriToInternalStorage(context: Context, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "studio_media").apply { mkdirs() }
            val outFile = File(dir, "clip_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            outFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}

@Composable
private fun SoundPickerDialog(
    currentSound: String,
    onSelectSound: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val audioPreview = remember { AudioPlayerController(context) }
    var previewingTrack by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { audioPreview.stop() }
    }

    val tracks = listOf(
        Triple("Original Sound - Fun Flick", "dance", "120 BPM • Studio"),
        Triple("Midnight in Shibuya (Lofi Edit)", "cooking", "86 BPM • Chill"),
        Triple("Cyber Kinetic - Neon Bass", "synthwave", "134 BPM • Synth"),
        Triple("Hyperdrive Beats - Workout Mix", "fitness", "145 BPM • Energy")
    )

    AlertDialog(
        onDismissRequest = {
            audioPreview.stop()
            onDismiss()
        },
        containerColor = TikTokDarkGray,
        title = {
            Text("Choose Studio Track", color = Color.White, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tracks.forEach { (title, style, meta) ->
                    val isSelected = currentSound == title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) TikTokCyan.copy(alpha = 0.16f) else TikTokSurface)
                            .border(
                                1.dp,
                                if (isSelected) TikTokCyan else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                audioPreview.stop()
                                onSelectSound(title)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (previewingTrack == title) TikTokRed else Color(0xFF282B3B))
                                .clickable {
                                    if (previewingTrack == title) {
                                        audioPreview.pausePlayback()
                                        previewingTrack = null
                                    } else {
                                        audioPreview.setMuted(false)
                                        audioPreview.startPlayback(style)
                                        previewingTrack = title
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Preview sound",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$meta • Tap icon to preview",
                                color = Color(0xFF8C8E96),
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                audioPreview.stop()
                onDismiss()
            }) {
                Text("Done", color = TikTokCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun CameraViewfinder(
    filter: String,
    isFrontCamera: Boolean,
    duetCreatorHandle: String?,
    isRecording: Boolean
) {
    val tintOverlay = FunFlickFilters.tintOverlayFor(filter)

    Box(modifier = Modifier.fillMaxSize()) {
        if (duetCreatorHandle != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ViewfinderCanvas(filter = filter, isFrontCamera = isFrontCamera, isRecording = isRecording)
                }
                Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF2B103D), Color(0xFF0A0A12)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "@$duetCreatorHandle\nOriginal",
                        color = TikTokCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            ViewfinderCanvas(filter = filter, isFrontCamera = isFrontCamera, isRecording = isRecording)
        }

        if (tintOverlay != Color.Transparent) {
            Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
        }
    }
}

@Composable
private fun ViewfinderCanvas(
    filter: String,
    isFrontCamera: Boolean,
    isRecording: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val filterColor = when (filter) {
            "Tokyo Neon" -> Color(0xFF1E0E3D)
            "Cyberpunk" -> Color(0xFF00384D)
            "Film Noir" -> Color(0xFF141416)
            "Sunset Gold" -> Color(0xFF3A1E08)
            "Glitch VHS" -> Color(0xFF2E0B1A)
            else -> if (isFrontCamera) Color(0xFF161A2B) else Color(0xFF0F121C)
        }

        drawRect(
            brush = Brush.verticalGradient(
                listOf(filterColor, Color(0xFF000000))
            )
        )

        val crosshairColor = (if (isRecording) TikTokRed else Color.White).copy(alpha = 0.28f)
        val cx = width / 2
        val cy = height / 2
        val markSize = 24f

        drawLine(crosshairColor, Offset(cx - markSize, cy), Offset(cx + markSize, cy), 1.5f)
        drawLine(crosshairColor, Offset(cx, cy - markSize), Offset(cx, cy + markSize), 1.5f)

        val cornerOffset = 40f
        val bracketLen = 30f
        drawLine(crosshairColor, Offset(cornerOffset, cornerOffset), Offset(cornerOffset + bracketLen, cornerOffset), 2f)
        drawLine(crosshairColor, Offset(cornerOffset, cornerOffset), Offset(cornerOffset, cornerOffset + bracketLen), 2f)
        drawLine(crosshairColor, Offset(width - cornerOffset, cornerOffset), Offset(width - cornerOffset - bracketLen, cornerOffset), 2f)
        drawLine(crosshairColor, Offset(width - cornerOffset, cornerOffset), Offset(width - cornerOffset, cornerOffset + bracketLen), 2f)
        drawLine(crosshairColor, Offset(cornerOffset, height - cornerOffset), Offset(cornerOffset + bracketLen, height - cornerOffset), 2f)
        drawLine(crosshairColor, Offset(cornerOffset, height - cornerOffset), Offset(cornerOffset, height - cornerOffset - bracketLen), 2f)
        drawLine(crosshairColor, Offset(width - cornerOffset, height - cornerOffset), Offset(width - cornerOffset - bracketLen, height - cornerOffset), 2f)
        drawLine(crosshairColor, Offset(width - cornerOffset, height - cornerOffset), Offset(width - cornerOffset, height - cornerOffset - bracketLen), 2f)
    }
}

@Composable
private fun CameraToolItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
