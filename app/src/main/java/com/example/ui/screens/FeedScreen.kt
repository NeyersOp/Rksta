package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.repository.PostWithDetails
import com.example.data.repository.UserStoryGroup
import com.example.ui.components.DoubleTapHeartOverlay
import com.example.ui.components.HashtagCaptionText
import com.example.ui.components.LumenMediaImage
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LumenCoral
import kotlinx.coroutines.delay

@Composable
fun FeedScreen(
    currentUser: UserEntity?,
    posts: List<PostWithDetails>,
    storyGroups: List<UserStoryGroup>,
    unreadActivityCount: Int,
    unreadMessageCount: Int,
    onOpenActivity: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenStory: (Int) -> Unit,
    onAddStoryUri: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onLikePost: (String) -> Unit,
    onDoubleTapLike: (String) -> Unit,
    onSavePost: (String) -> Unit,
    onOpenComments: (PostWithDetails) -> Unit,
    onOpenShare: (PostWithDetails) -> Unit,
    onFollowToggle: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onNavigateToReels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                onAddStoryUri(it.toString())
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onOpenActivity,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadActivityCount > 0) {
                            Badge(containerColor = LumenCoral) {
                                Text(unreadActivityCount.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.activity_title),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            IconButton(
                onClick = onOpenMessages,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("messages_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadMessageCount > 0) {
                            Badge(containerColor = LumenCoral) {
                                Text(unreadMessageCount.toString(), color = Color.White)
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = stringResource(R.string.messages_title),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Stories Tray
            item(key = "stories_tray") {
                val myStoryIndex = storyGroups.indexOfFirst { it.user.isCurrentUser }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Always show "Your story" tile first
                    item(key = "my_story_tile") {
                        val hasMyStory = myStoryIndex >= 0
                        val hasUnseen = hasMyStory && storyGroups[myStoryIndex].hasUnseen
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clickable {
                                    if (hasMyStory) {
                                        onOpenStory(myStoryIndex)
                                    } else {
                                        storyPhotoPicker.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                            )
                                        )
                                    }
                                }
                                .testTag("your_story_tile")
                        ) {
                            UserAvatar(
                                user = currentUser,
                                size = 62.dp,
                                showStoryRing = hasMyStory,
                                hasUnseenStory = hasUnseen,
                                showAddBadge = !hasMyStory
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.your_story),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Other creators' stories
                    itemsIndexed(storyGroups, key = { _, grp -> grp.user.id }) { index, group ->
                        if (!group.user.isCurrentUser) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable { onOpenStory(index) }
                                    .testTag("story_tile_${group.user.id}")
                            ) {
                                UserAvatar(
                                    user = group.user,
                                    size = 62.dp,
                                    showStoryRing = true,
                                    hasUnseenStory = group.hasUnseen
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = group.user.username,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (group.hasUnseen) {
                                        MaterialTheme.colorScheme.onBackground
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            }

            // Feed Posts
            items(posts, key = { it.post.id }) { details ->
                PostCard(
                    details = details,
                    onUserClick = { onUserClick(details.author.id) },
                    onHashtagClick = onHashtagClick,
                    onLikeToggle = { onLikePost(details.post.id) },
                    onDoubleTapLike = { onDoubleTapLike(details.post.id) },
                    onSaveToggle = { onSavePost(details.post.id) },
                    onCommentClick = { onOpenComments(details) },
                    onShareClick = { onOpenShare(details) },
                    onFollowToggle = { onFollowToggle(details.author.id) },
                    onDeletePost = { onDeletePost(details.post.id) },
                    onReelBadgeClick = onNavigateToReels
                )
            }
        }
    }
}

@Composable
fun PostCard(
    details: PostWithDetails,
    onUserClick: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onLikeToggle: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onSaveToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onFollowToggle: () -> Unit,
    onDeletePost: () -> Unit,
    onReelBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val post = details.post
    val author = details.author
    var menuExpanded by remember { mutableStateOf(false) }
    var showDoubleTapHeart by remember { mutableStateOf(false) }

    LaunchedEffect(showDoubleTapHeart) {
        if (showDoubleTapHeart) {
            delay(750)
            showDoubleTapHeart = false
        }
    }

    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "like_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    ) {
        // Post Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                user = author,
                size = 36.dp,
                onClick = onUserClick
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onUserClick)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = author.username,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (author.isVerified) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadge()
                    }
                }
                if (post.location.isNotBlank()) {
                    Text(
                        text = post.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!author.isCurrentUser && !author.isFollowing) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onFollowToggle)
                        .testTag("feed_follow_${author.id}")
                ) {
                    Text(
                        text = stringResource(R.string.follow),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Post options"
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (post.isSaved) "Remove from Saved" else "Save post") },
                        onClick = {
                            menuExpanded = false
                            onSaveToggle()
                        }
                    )
                    if (!author.isCurrentUser) {
                        DropdownMenuItem(
                            text = { Text(if (author.isFollowing) "Unfollow @${author.username}" else "Follow @${author.username}") },
                            onClick = {
                                menuExpanded = false
                                onFollowToggle()
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Delete post", color = LumenCoral) },
                            onClick = {
                                menuExpanded = false
                                onDeletePost()
                            }
                        )
                    }
                }
            }
        }

        // Media Carousel / Single Photo with Double-Tap Heart
        val mediaList = details.mediaList
        val pagerState = rememberPagerState(pageCount = { mediaList.size.coerceAtLeast(1) })

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (post.isReel) 0.85f else 1f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .pointerInput(post.id) {
                    detectTapGestures(
                        onDoubleTap = {
                            showDoubleTapHeart = true
                            onDoubleTapLike()
                        }
                    )
                }
                .testTag("post_media_${post.id}")
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val uri = mediaList.getOrElse(page) { "" }
                LumenMediaImage(
                    mediaUri = uri,
                    contentDescription = post.caption.ifBlank { "Post by ${author.username}" },
                    filterName = post.filterName,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (mediaList.size > 1) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${mediaList.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (post.isReel) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onReelBadgeClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Reel",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Reel",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            DoubleTapHeartOverlay(
                visible = showDoubleTapHeart,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Action Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                IconButton(
                    onClick = onLikeToggle,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("like_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (post.isLiked) "Unlike" else "Like",
                        tint = if (post.isLiked) LumenCoral else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.scale(likeScale)
                    )
                }
                IconButton(
                    onClick = onCommentClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("comment_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comments"
                    )
                }
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("share_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Share post"
                    )
                }
            }

            if (mediaList.size > 1) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(mediaList.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    }
                                )
                        )
                    }
                }
            }

            IconButton(
                onClick = onSaveToggle,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .testTag("save_button_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (post.isSaved) "Remove saved" else "Save post",
                    tint = if (post.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Likes, Caption, Comments Preview, Timestamp
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "${formatCompactCount(post.likesCount)} likes",
                style = MaterialTheme.typography.titleSmall
            )
            if (post.caption.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                HashtagCaptionText(
                    username = author.username,
                    caption = post.caption,
                    onUsernameClick = onUserClick,
                    onHashtagClick = onHashtagClick
                )
            }
            if (details.comments.isNotEmpty()) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "View all ${details.comments.size} comments",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clickable(onClick = onCommentClick)
                        .padding(vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = formatRelativeTime(post.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
