package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.repository.PostWithDetails
import com.example.data.repository.SampleMedia
import com.example.ui.components.LumenMediaImage
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.LumenCoral
import com.example.ui.theme.LumenMagenta
import com.example.ui.theme.ThemeMode

private data class HighlightItem(val title: String, val mediaUri: String)

private val DefaultHighlights = listOf(
    HighlightItem("Travel", SampleMedia.ALPINE_SUNRISE),
    HighlightItem("Night", SampleMedia.TOKYO_NEON),
    HighlightItem("Coffee", SampleMedia.ARTISAN_COFFEE),
    HighlightItem("Coast", SampleMedia.COASTAL_SURF)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileUser: UserEntity?,
    allPosts: List<PostWithDetails>,
    isOwnProfile: Boolean,
    themeMode: ThemeMode,
    onBack: (() -> Unit)?,
    onFollowToggle: (String) -> Unit,
    onMessageClick: (String) -> Unit,
    onPostClick: (String) -> Unit,
    onSaveProfile: (displayName: String, username: String, bio: String, website: String, avatarUri: String?) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    if (profileUser == null) return

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showSettingsMenu by remember { mutableStateOf(false) }

    val userPosts = remember(allPosts, profileUser.id) {
        allPosts.filter { it.author.id == profileUser.id }
    }
    val userReels = remember(userPosts) {
        userPosts.filter { it.post.isReel }
    }
    val savedPosts = remember(allPosts) {
        allPosts.filter { it.post.isSaved }
    }

    val displayedPosts = when (selectedTab) {
        0 -> userPosts
        1 -> userReels
        else -> savedPosts
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(if (!isOwnProfile) Modifier.navigationBarsPadding() else Modifier)
    ) {
        // Header Bar
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profileUser.username,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (profileUser.isVerified) {
                        Spacer(Modifier.width(5.dp))
                        VerifiedBadge()
                    }
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            },
            actions = {
                if (isOwnProfile) {
                    Box {
                        IconButton(
                            onClick = { showSettingsMenu = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Appearance and settings"
                            )
                        }
                        DropdownMenu(
                            expanded = showSettingsMenu,
                            onDismissRequest = { showSettingsMenu = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                                text = { Text("Theme: System${if (themeMode == ThemeMode.SYSTEM) " ✓" else ""}") },
                                onClick = {
                                    onThemeModeChange(ThemeMode.SYSTEM)
                                    showSettingsMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Theme: Light${if (themeMode == ThemeMode.LIGHT) " ✓" else ""}") },
                                onClick = {
                                    onThemeModeChange(ThemeMode.LIGHT)
                                    showSettingsMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Theme: Dark${if (themeMode == ThemeMode.DARK) " ✓" else ""}") },
                                onClick = {
                                    onThemeModeChange(ThemeMode.DARK)
                                    showSettingsMenu = false
                                }
                            )
                        }
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "profile_header") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            user = profileUser,
                            size = 82.dp,
                            showStoryRing = true,
                            hasUnseenStory = true
                        )
                        Spacer(Modifier.width(20.dp))
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProfileStat(count = userPosts.size, label = "Posts")
                            ProfileStat(count = profileUser.followersCount, label = "Followers")
                            ProfileStat(count = profileUser.followingCount, label = "Following")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = profileUser.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (profileUser.bio.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = profileUser.bio,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (profileUser.website.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = profileUser.website,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isOwnProfile) {
                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("edit_profile_button")
                            ) {
                                Text(stringResource(R.string.edit_profile))
                            }
                            OutlinedButton(
                                onClick = { showShareDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_profile_button")
                            ) {
                                Text(stringResource(R.string.share_profile))
                            }
                        } else {
                            Button(
                                onClick = { onFollowToggle(profileUser.id) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (profileUser.isFollowing) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    contentColor = if (profileUser.isFollowing) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        Color.White
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_follow_button")
                            ) {
                                Text(
                                    text = if (profileUser.isFollowing) {
                                        stringResource(R.string.following)
                                    } else {
                                        stringResource(R.string.follow)
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = { onMessageClick(profileUser.id) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_message_button")
                            ) {
                                Text(stringResource(R.string.message))
                            }
                        }
                    }
                }
            }

            // Story Highlights Row
            item(key = "highlights") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(DefaultHighlights) { item ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(66.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.outline,
                                        CircleShape
                                    )
                                    .padding(3.dp)
                            ) {
                                LumenMediaImage(
                                    mediaUri = item.mediaUri,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Tabs
            item(key = "profile_tabs") {
                val tabCount = if (isOwnProfile) 3 else 2
                TabRow(selectedTabIndex = selectedTab.coerceAtMost(tabCount - 1)) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.GridOn, contentDescription = "Posts grid") },
                        modifier = Modifier.testTag("profile_tab_posts")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Reels grid") },
                        modifier = Modifier.testTag("profile_tab_reels")
                    )
                    if (isOwnProfile) {
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Default.BookmarkBorder, contentDescription = "Saved posts") },
                            modifier = Modifier.testTag("profile_tab_saved")
                        )
                    }
                }
            }

            if (displayedPosts.isEmpty()) {
                item(key = "empty_grid") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 2) {
                                stringResource(R.string.no_saved_yet)
                            } else {
                                stringResource(R.string.no_posts_yet)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val rows = displayedPosts.chunked(3)
                items(rows.size, key = { "grid_row_$it" }) { idx ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val row = rows[idx]
                        row.forEach { post ->
                            ExploreGridTile(
                                details = post,
                                onClick = { onPostClick(post.post.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = profileUser,
            onDismiss = { showEditDialog = false },
            onSave = { name, handle, bio, website, avatarUri ->
                onSaveProfile(name, handle, bio, website, avatarUri)
                showEditDialog = false
            }
        )
    }

    if (showShareDialog) {
        ShareProfileDialog(
            user = profileUser,
            onDismiss = { showShareDialog = false }
        )
    }
}

@Composable
private fun ProfileStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = formatCompactCount(count),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSave: (displayName: String, username: String, bio: String, website: String, avatarUri: String?) -> Unit
) {
    val context = LocalContext.current
    var displayName by remember { mutableStateOf(user.displayName) }
    var username by remember { mutableStateOf(user.username) }
    var bio by remember { mutableStateOf(user.bio) }
    var website by remember { mutableStateOf(user.website) }
    var avatarUri by remember { mutableStateOf<String?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                avatarUri = it.toString()
            }
        }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UserAvatar(
                        user = user.copy(avatarUri = avatarUri ?: user.avatarUri),
                        size = 56.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    TextButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Change profile photo")
                    }
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = { Text("Website") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(displayName, username, bio, website, avatarUri) },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ShareProfileDialog(
    user: UserEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Surface(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(listOf(LumenCoral, LumenMagenta))
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UserAvatar(user = user, size = 68.dp)
                    Spacer(Modifier.height(10.dp))
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "Profile QR",
                        tint = Color.White,
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "@${user.username}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.displayName,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
