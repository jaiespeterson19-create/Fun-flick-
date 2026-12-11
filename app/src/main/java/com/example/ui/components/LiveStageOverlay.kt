package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokYellow
import com.example.ui.viewmodel.LiveRoom
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

data class LiveChatMsg(
    val id: Long,
    val author: String,
    val text: String,
    val accent: Color
)

data class LiveFloatingHeart(
    val id: Long,
    val xOffset: Float
)

@Composable
fun LiveStageOverlay(
    room: LiveRoom,
    userHandle: String,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val context = LocalContext.current
    val audioController = remember(room.id) { AudioPlayerController(context) }
    var liveLikes by remember { mutableIntStateOf(14800) }
    var chatInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val chatMessages = remember(room.id) {
        mutableStateListOf(
            LiveChatMsg(1L, "kai_lens", "Sound quality is crystal clear tonight! 🔥", TikTokCyan),
            LiveChatMsg(2L, "hana_tokyo", "Sending love from Shibuya!!", TikTokYellow),
            LiveChatMsg(3L, "beat_maker", "Drop that bassline again!! 🎧", TikTokRed)
        )
    }
    val floatingHearts = remember { mutableStateListOf<LiveFloatingHeart>() }

    DisposableEffect(room.id) {
        audioController.setMuted(false)
        audioController.startPlayback(room.tuneStyle)
        onDispose {
            audioController.stop()
        }
    }

    val infinite = rememberInfiniteTransition(label = "live_stage")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "live_wave"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Animated Live Stage Visualizer Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF14072B), Color(0xFF0A1426), Color(0xFF050508))
                )
            )
            val centerX = size.width / 2f
            val centerY = size.height * 0.42f
            for (ring in 1..4) {
                val pulse = 0.5f + 0.5f * sin(wavePhase + ring * 0.9f)
                drawCircle(
                    color = (if (ring % 2 == 0) TikTokCyan else TikTokRed).copy(alpha = 0.14f + pulse * 0.12f),
                    radius = (size.width * 0.16f) * ring + pulse * 26f,
                    center = Offset(centerX, centerY)
                )
            }
        }

        // Center Live Performer Badge
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-60).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2233))
                    .border(3.dp, TikTokRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = room.accentEmoji, fontSize = 42.sp)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = room.title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Broadcasting LIVE • ${room.topicTag}",
                color = TikTokCyan,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Top Bar: Host Pill, Viewer Count, Close
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TikTokRed)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "@${room.creatorHandle}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LIVE",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(TikTokRed)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = room.viewersCount,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .testTag("btn_exit_live")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit LIVE",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Floating Hearts
        floatingHearts.forEach { heart ->
            FloatingLiveHeart(heart = heart, modifier = Modifier.align(Alignment.BottomEnd))
        }

        // Bottom Live Chat + Heart Reaction Input
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(170.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(chatMessages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.48f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "@${msg.author}: ",
                            color = msg.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = msg.text,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = {
                        Text(
                            text = "Say hi in LIVE chat...",
                            color = Color(0xFF9A9BA3),
                            fontSize = 12.5.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.6f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = TikTokCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (chatInput.isNotBlank()) {
                            chatMessages.add(
                                LiveChatMsg(
                                    id = System.currentTimeMillis(),
                                    author = userHandle,
                                    text = chatInput.trim(),
                                    accent = TikTokCyan
                                )
                            )
                            chatInput = ""
                        }
                    }),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("input_live_chat")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            chatMessages.add(
                                LiveChatMsg(
                                    id = System.currentTimeMillis(),
                                    author = userHandle,
                                    text = chatInput.trim(),
                                    accent = TikTokCyan
                                )
                            )
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(TikTokCyan)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send live message",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TikTokRed.copy(alpha = 0.22f))
                        .clickable {
                            liveLikes++
                            val heart = LiveFloatingHeart(
                                id = System.currentTimeMillis(),
                                xOffset = (-36..12).random().toFloat()
                            )
                            floatingHearts.add(heart)
                            scope.launch {
                                delay(1100)
                                floatingHearts.remove(heart)
                            }
                        }
                        .padding(8.dp)
                        .testTag("btn_live_heart")
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Send Heart",
                        tint = TikTokRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = formatCount(liveLikes.toLong()),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingLiveHeart(
    heart: LiveFloatingHeart,
    modifier: Modifier = Modifier
) {
    val rise = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(heart.id) {
        launch { rise.animateTo(320f, tween(1050)) }
        launch {
            delay(450)
            alpha.animateTo(0f, tween(550))
        }
    }

    Icon(
        imageVector = Icons.Default.Favorite,
        contentDescription = null,
        tint = TikTokRed,
        modifier = modifier
            .padding(end = 26.dp, bottom = 78.dp)
            .offset { IntOffset(heart.xOffset.roundToInt(), -rise.value.roundToInt()) }
            .graphicsLayer(alpha = alpha.value)
            .size(26.dp)
    )
}
