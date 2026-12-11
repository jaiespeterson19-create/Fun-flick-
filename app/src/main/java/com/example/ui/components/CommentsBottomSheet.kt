package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommentItem
import com.example.data.model.VideoItem
import com.example.ui.theme.TikTokBorder
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkGray
import com.example.ui.theme.TikTokRed
import com.example.ui.theme.TikTokSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    video: VideoItem,
    comments: List<CommentItem>,
    currentUserHandle: String,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onAddComment: (text: String, replyToHandle: String?, replyToCommentId: Long?) -> Unit,
    onLikeComment: (CommentItem) -> Unit,
    onDeleteComment: (Long) -> Unit
) {
    var commentText by remember { mutableStateOf("") }
    var sortByTop by remember { mutableStateOf(false) }
    var replyTarget by remember { mutableStateOf<CommentItem?>(null) }
    val quickEmojis = listOf("❤️", "🔥", "😂", "👏", "🥰", "✨", "💯")

    val sortedComments = remember(comments, sortByTop) {
        if (sortByTop) comments.sortedByDescending { it.likeCount }
        else comments
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TikTokDarkGray,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.75f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header with Sort Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (sortByTop) "Top" else "Newest",
                        color = TikTokCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TikTokSurface)
                            .clickable { sortByTop = !sortByTop }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("btn_sort_comments")
                    )
                }

                Text(
                    text = "${comments.size.coerceAtLeast(video.commentCount.toInt())} comments",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_close_comments")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close comments",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(TikTokBorder)
            )

            // Comments List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(sortedComments, key = { it.id }) { comment ->
                    CommentRow(
                        comment = comment,
                        isCreatorAuthor = comment.userHandle == video.creatorHandle,
                        isOwnComment = comment.userHandle == currentUserHandle,
                        onLikeClicked = { onLikeComment(comment) },
                        onReplyClicked = { replyTarget = comment },
                        onDeleteClicked = { onDeleteComment(comment.id) }
                    )
                }
            }

            // Active Reply Indicator Pill
            if (replyTarget != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A1D28))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Replying to @${replyTarget!!.userHandle}",
                        color = TikTokCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Cancel",
                        color = Color(0xFF8C8E96),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { replyTarget = null }
                    )
                }
            }

            // Quick Emojis Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TikTokSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quickEmojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable {
                                commentText += emoji
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                }
            }

            // Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TikTokDarkGray)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF282B3B)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentUserHandle.take(1).uppercase(),
                        color = TikTokCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = {
                        Text(
                            text = if (replyTarget != null) "Reply to @${replyTarget!!.userHandle}..." else "Add comment...",
                            color = Color(0xFF7E7F86),
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("input_comment"),
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E202C),
                        unfocusedContainerColor = Color(0xFF1E202C),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (commentText.isNotBlank()) {
                            onAddComment(commentText, replyTarget?.userHandle, replyTarget?.id)
                            commentText = ""
                            replyTarget = null
                        }
                    })
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (commentText.isNotBlank()) {
                            onAddComment(commentText, replyTarget?.userHandle, replyTarget?.id)
                            commentText = ""
                            replyTarget = null
                        }
                    },
                    enabled = commentText.isNotBlank(),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (commentText.isNotBlank()) TikTokRed else Color(0xFF282834))
                        .testTag("btn_send_comment")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Post comment",
                        tint = if (commentText.isNotBlank()) Color.White else Color(0xFF7E7F86),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CommentRow(
    comment: CommentItem,
    isCreatorAuthor: Boolean,
    isOwnComment: Boolean,
    onLikeClicked: () -> Unit,
    onReplyClicked: () -> Unit,
    onDeleteClicked: () -> Unit
) {
    val startIndent = if (comment.replyToHandle != null) 28.dp else 0.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startIndent, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(if (comment.replyToHandle != null) 28.dp else 34.dp)
                .clip(CircleShape)
                .background(if (isCreatorAuthor) TikTokRed.copy(alpha = 0.25f) else Color(0xFF2B2E3D)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = comment.userName.take(1).uppercase(),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.userHandle,
                    color = Color(0xFFA7A8AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (isCreatorAuthor) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Creator",
                        color = TikTokRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TikTokRed.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "• ${comment.timeAgo}",
                    color = Color(0xFF6E6F78),
                    fontSize = 11.sp
                )
            }

            if (comment.replyToHandle != null) {
                Text(
                    text = "Replying to @${comment.replyToHandle}",
                    color = TikTokCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = comment.commentText,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Reply",
                    color = Color(0xFF86878B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onReplyClicked() }
                )

                if (isOwnComment) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onDeleteClicked() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete comment",
                            tint = Color(0xFF86878B),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Delete",
                            color = Color(0xFF86878B),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(onClick = onLikeClicked)
        ) {
            Icon(
                imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Like comment",
                tint = if (comment.isLiked) TikTokRed else Color(0xFF86878B),
                modifier = Modifier.size(16.dp)
            )
            if (comment.likeCount > 0) {
                Text(
                    text = comment.likeCount.toString(),
                    color = if (comment.isLiked) TikTokRed else Color(0xFF86878B),
                    fontSize = 10.sp
                )
            }
        }
    }
}
