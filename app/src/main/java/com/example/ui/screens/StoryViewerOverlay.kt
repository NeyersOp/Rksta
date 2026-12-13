package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.UserStoryGroup
import com.example.ui.components.LumenMediaImage
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LumenCoral
import kotlinx.coroutines.delay

@Composable
fun StoryViewerOverlay(
    storyGroups: List<UserStoryGroup>,
    initialGroupIndex: Int,
    onClose: () -> Unit,
    onStoryViewed: (String) -> Unit,
    onReplyToStory: (peerUserId: String, text: String) -> Unit,
    onUserClick: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    var groupIndex by remember {
        mutableIntStateOf(initialGroupIndex.coerceIn(0, (storyGroups.size - 1).coerceAtLeast(0)))
    }
    var storyIndex by remember { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }
    var likedHeart by remember { mutableStateOf(false) }

    val currentGroup = storyGroups.getOrNull(groupIndex)
    val currentStory = currentGroup?.stories?.getOrNull(storyIndex)

    if (currentGroup == null || currentStory == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    LaunchedEffect(currentStory.id) {
        onStoryViewed(currentStory.id)
        likedHeart = false
        progress = 0f
    }

    fun goNext() {
        if (storyIndex < currentGroup.stories.lastIndex) {
            storyIndex += 1
        } else if (groupIndex < storyGroups.lastIndex) {
            groupIndex += 1
            storyIndex = 0
        } else {
            onClose()
        }
    }

    fun goPrevious() {
        if (storyIndex > 0) {
            storyIndex -= 1
        } else if (groupIndex > 0) {
            groupIndex -= 1
            storyIndex = storyGroups[groupIndex].stories.lastIndex
        } else {
            progress = 0f
        }
    }

    LaunchedEffect(currentStory.id, isPaused, replyText.isNotEmpty()) {
        if (isPaused || replyText.isNotEmpty()) return@LaunchedEffect
        val totalMs = 5000L
        val stepMs = 50L
        while (progress < 1f) {
            delay(stepMs)
            progress = (progress + stepMs.toFloat() / totalMs).coerceAtMost(1f)
        }
        goNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Story Media + Tap Zones
        LumenMediaImage(
            mediaUri = currentStory.mediaUri,
            contentDescription = currentStory.caption.ifBlank { "Story by ${currentGroup.user.username}" },
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(currentStory.id) {
                    detectTapGestures(
                        onPress = {
                            isPaused = true
                            tryAwaitRelease()
                            isPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                goPrevious()
                            } else {
                                goNext()
                            }
                        }
                    )
                }
        )

        // Subtle Top & Bottom Scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        // Top Progress Segments + User Info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                currentGroup.stories.forEachIndexed { idx, _ ->
                    val segProgress = when {
                        idx < storyIndex -> 1f
                        idx == storyIndex -> progress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(segProgress)
                                .background(Color.White)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    user = currentGroup.user,
                    size = 34.dp,
                    onClick = {
                        onClose()
                        onUserClick(currentGroup.user.id)
                    }
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = currentGroup.user.username,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (currentGroup.user.isVerified) {
                    Spacer(Modifier.width(4.dp))
                    VerifiedBadge()
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatRelativeTime(currentStory.createdAt),
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_story_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close story",
                        tint = Color.White
                    )
                }
            }
        }

        // Caption & Bottom Reply Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            if (currentStory.caption.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = currentStory.caption,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (!currentGroup.user.isCurrentUser) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (replyText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.reply_story_hint),
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        BasicTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_reply_input")
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (replyText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                onReplyToStory(currentGroup.user.id, "Replied to story: $replyText")
                                replyText = ""
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send reply",
                                tint = Color.White
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                likedHeart = true
                                onReplyToStory(currentGroup.user.id, "❤️ Liked your story")
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("story_heart_button")
                        ) {
                            Icon(
                                imageVector = if (likedHeart) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "React to story",
                                tint = if (likedHeart) LumenCoral else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
