package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.data.repository.PostWithDetails

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(
    details: PostWithDetails?,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onLikeToggle: (String) -> Unit,
    onDoubleTapLike: (String) -> Unit,
    onSaveToggle: (String) -> Unit,
    onOpenComments: (PostWithDetails) -> Unit,
    onOpenShare: (PostWithDetails) -> Unit,
    onFollowToggle: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onNavigateToReels: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = if (details?.post?.isReel == true) "Reel" else "Post",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("post_detail_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        if (details != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                PostCard(
                    details = details,
                    onUserClick = { onUserClick(details.author.id) },
                    onHashtagClick = onHashtagClick,
                    onLikeToggle = { onLikeToggle(details.post.id) },
                    onDoubleTapLike = { onDoubleTapLike(details.post.id) },
                    onSaveToggle = { onSaveToggle(details.post.id) },
                    onCommentClick = { onOpenComments(details) },
                    onShareClick = { onOpenShare(details) },
                    onFollowToggle = { onFollowToggle(details.author.id) },
                    onDeletePost = {
                        onDeletePost(details.post.id)
                        onBack()
                    },
                    onReelBadgeClick = onNavigateToReels
                )
            }
        }
    }
}
