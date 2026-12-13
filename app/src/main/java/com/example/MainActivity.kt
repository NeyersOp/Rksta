package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ShareToDmBottomSheet
import com.example.ui.components.UserAvatar
import com.example.ui.navigation.NavRoutes
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.MessagesInboxScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.theme.LumenTheme
import com.example.ui.viewmodel.LumenViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LumenViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            LumenTheme(themeMode = themeMode) {
                LumenAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class TopTab(
    val routePattern: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val BottomTabs = listOf(
    TopTab(NavRoutes.FEED, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    TopTab(NavRoutes.EXPLORE, R.string.nav_explore, Icons.Filled.Search, Icons.Outlined.Search, "tab_explore"),
    TopTab(NavRoutes.CREATE, R.string.nav_create, Icons.Filled.AddBox, Icons.Outlined.AddBox, "tab_create"),
    TopTab(NavRoutes.REELS, R.string.nav_reels, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "tab_reels"),
    TopTab(NavRoutes.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
)

@Composable
fun LumenAppRoot(viewModel: LumenViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val feedPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val storyGroups by viewModel.storyGroups.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val unreadMessages by viewModel.unreadMessageCount.collectAsStateWithLifecycle()
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val unreadActivities by viewModel.unreadActivityCount.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    var commentsPostId by remember { mutableStateOf<String?>(null) }
    var sharePostId by remember { mutableStateOf<String?>(null) }
    var activeStoryGroupIndex by remember { mutableStateOf<Int?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val isTopLevelRoute = currentRoute in setOf(
        NavRoutes.FEED,
        NavRoutes.EXPLORE,
        NavRoutes.CREATE,
        NavRoutes.REELS,
        NavRoutes.PROFILE
    )
    val isReelsDarkBar = currentRoute == NavRoutes.REELS

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openUser(userId: String) {
        if (userId == "me") {
            navigateTopTab(NavRoutes.PROFILE)
        } else {
            navController.navigate(NavRoutes.userProfile(userId))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    NavigationBar(
                        containerColor = if (isReelsDarkBar) {
                            Color(0xFF0C0B0F)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 0.dp
                    ) {
                        BottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.routePattern
                            val iconTint = if (isReelsDarkBar) {
                                if (selected) Color.White else Color.White.copy(alpha = 0.65f)
                            } else {
                                if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    val target = if (tab.routePattern == NavRoutes.EXPLORE) {
                                        NavRoutes.explore()
                                    } else {
                                        tab.routePattern
                                    }
                                    navigateTopTab(target)
                                },
                                icon = {
                                    if (tab.routePattern == NavRoutes.PROFILE && currentUser != null) {
                                        UserAvatar(
                                            user = currentUser,
                                            size = 26.dp,
                                            showStoryRing = selected,
                                            hasUnseenStory = selected
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                            tint = iconTint,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        BottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.routePattern
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    val target = if (tab.routePattern == NavRoutes.EXPLORE) {
                                        NavRoutes.explore()
                                    } else {
                                        tab.routePattern
                                    }
                                    navigateTopTab(target)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.FEED,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(NavRoutes.FEED) {
                            FeedScreen(
                                currentUser = currentUser,
                                posts = feedPosts,
                                storyGroups = storyGroups,
                                unreadActivityCount = unreadActivities,
                                unreadMessageCount = unreadMessages,
                                onOpenActivity = { navController.navigate(NavRoutes.ACTIVITY) },
                                onOpenMessages = { navController.navigate(NavRoutes.MESSAGES) },
                                onOpenStory = { idx -> activeStoryGroupIndex = idx },
                                onAddStoryUri = { uri ->
                                    viewModel.createStory(uri, "") {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Added to your story")
                                        }
                                    }
                                },
                                onUserClick = ::openUser,
                                onHashtagClick = { tag ->
                                    navController.navigate(NavRoutes.explore(tag)) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                onLikePost = viewModel::toggleLikePost,
                                onDoubleTapLike = viewModel::likePostOnDoubleTap,
                                onSavePost = viewModel::toggleSavePost,
                                onOpenComments = { details -> commentsPostId = details.post.id },
                                onOpenShare = { details -> sharePostId = details.post.id },
                                onFollowToggle = viewModel::toggleFollow,
                                onDeletePost = viewModel::deletePost,
                                onNavigateToReels = { navigateTopTab(NavRoutes.REELS) }
                            )
                        }

                        composable(
                            route = NavRoutes.EXPLORE,
                            arguments = listOf(
                                navArgument("query") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            )
                        ) { entry ->
                            val q = entry.arguments?.getString("query").orEmpty()
                            ExploreScreen(
                                initialQuery = q,
                                posts = feedPosts,
                                users = allUsers,
                                onPostClick = { postId ->
                                    navController.navigate(NavRoutes.postDetail(postId))
                                },
                                onUserClick = ::openUser,
                                onFollowToggle = viewModel::toggleFollow
                            )
                        }

                        composable(NavRoutes.CREATE) {
                            CreateScreen(
                                onPublishPost = { uris, caption, location, filter, isReel, category ->
                                    viewModel.createPost(uris, caption, location, filter, isReel, category) {
                                        navigateTopTab(if (isReel) NavRoutes.REELS else NavRoutes.FEED)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (isReel) "Reel shared!" else "Post shared!"
                                            )
                                        }
                                    }
                                },
                                onPublishStory = { uri, caption ->
                                    viewModel.createStory(uri, caption) {
                                        navigateTopTab(NavRoutes.FEED)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Story posted!")
                                        }
                                    }
                                }
                            )
                        }

                        composable(NavRoutes.REELS) {
                            ReelsScreen(
                                reels = reels,
                                onUserClick = ::openUser,
                                onLikeToggle = viewModel::toggleLikePost,
                                onDoubleTapLike = viewModel::likePostOnDoubleTap,
                                onSaveToggle = viewModel::toggleSavePost,
                                onOpenComments = { details -> commentsPostId = details.post.id },
                                onOpenShare = { details -> sharePostId = details.post.id },
                                onFollowToggle = viewModel::toggleFollow
                            )
                        }

                        composable(NavRoutes.PROFILE) {
                            ProfileScreen(
                                profileUser = currentUser,
                                allPosts = feedPosts,
                                isOwnProfile = true,
                                themeMode = themeMode,
                                onBack = null,
                                onFollowToggle = viewModel::toggleFollow,
                                onMessageClick = { },
                                onPostClick = { postId ->
                                    navController.navigate(NavRoutes.postDetail(postId))
                                },
                                onSaveProfile = viewModel::updateProfile,
                                onThemeModeChange = viewModel::setThemeMode
                            )
                        }

                        composable(
                            route = NavRoutes.USER_PROFILE,
                            arguments = listOf(navArgument("userId") { type = NavType.StringType })
                        ) { entry ->
                            val userId = entry.arguments?.getString("userId").orEmpty()
                            val user by viewModel.observeUser(userId).collectAsStateWithLifecycle(initialValue = null)
                            ProfileScreen(
                                profileUser = user,
                                allPosts = feedPosts,
                                isOwnProfile = userId == "me",
                                themeMode = themeMode,
                                onBack = { navController.popBackStack() },
                                onFollowToggle = viewModel::toggleFollow,
                                onMessageClick = { peerId ->
                                    navController.navigate(NavRoutes.chat(peerId))
                                },
                                onPostClick = { postId ->
                                    navController.navigate(NavRoutes.postDetail(postId))
                                },
                                onSaveProfile = viewModel::updateProfile,
                                onThemeModeChange = viewModel::setThemeMode
                            )
                        }

                        composable(
                            route = NavRoutes.POST_DETAIL,
                            arguments = listOf(navArgument("postId") { type = NavType.StringType })
                        ) { entry ->
                            val postId = entry.arguments?.getString("postId").orEmpty()
                            val details by viewModel.observePost(postId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            PostDetailScreen(
                                details = details,
                                onBack = { navController.popBackStack() },
                                onUserClick = ::openUser,
                                onHashtagClick = { tag ->
                                    navController.navigate(NavRoutes.explore(tag))
                                },
                                onLikeToggle = viewModel::toggleLikePost,
                                onDoubleTapLike = viewModel::likePostOnDoubleTap,
                                onSaveToggle = viewModel::toggleSavePost,
                                onOpenComments = { post -> commentsPostId = post.post.id },
                                onOpenShare = { post -> sharePostId = post.post.id },
                                onFollowToggle = viewModel::toggleFollow,
                                onDeletePost = viewModel::deletePost,
                                onNavigateToReels = { navigateTopTab(NavRoutes.REELS) }
                            )
                        }

                        composable(NavRoutes.ACTIVITY) {
                            ActivityScreen(
                                activities = activities,
                                onBack = { navController.popBackStack() },
                                onMarkRead = viewModel::markActivitiesRead,
                                onUserClick = ::openUser,
                                onPostClick = { postId ->
                                    navController.navigate(NavRoutes.postDetail(postId))
                                },
                                onFollowToggle = viewModel::toggleFollow
                            )
                        }

                        composable(NavRoutes.MESSAGES) {
                            MessagesInboxScreen(
                                currentUser = currentUser,
                                conversations = conversations,
                                allUsers = allUsers,
                                onBack = { navController.popBackStack() },
                                onOpenChat = { peerId ->
                                    navController.navigate(NavRoutes.chat(peerId))
                                }
                            )
                        }

                        composable(
                            route = NavRoutes.CHAT,
                            arguments = listOf(navArgument("peerUserId") { type = NavType.StringType })
                        ) { entry ->
                            val peerId = entry.arguments?.getString("peerUserId").orEmpty()
                            val peer by viewModel.observeUser(peerId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            val messages by viewModel.observeConversation(peerId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val postsById = remember(feedPosts) {
                                feedPosts.associateBy { it.post.id }
                            }
                            ChatThreadScreen(
                                peer = peer,
                                messages = messages,
                                postsById = postsById,
                                onBack = { navController.popBackStack() },
                                onMarkRead = { viewModel.markConversationRead(peerId) },
                                onSendMessage = { text ->
                                    viewModel.sendDirectMessage(peerId, text)
                                },
                                onToggleLikeMessage = viewModel::toggleLikeMessage,
                                onOpenUserProfile = ::openUser,
                                onOpenPost = { postId ->
                                    navController.navigate(NavRoutes.postDetail(postId))
                                }
                            )
                        }
                    }
                }
            }
        }

        // Comments Bottom Sheet
        val commentTarget = commentsPostId?.let { id ->
            feedPosts.firstOrNull { it.post.id == id }
        }
        if (commentTarget != null) {
            CommentsBottomSheet(
                postDetails = commentTarget,
                onDismiss = { commentsPostId = null },
                onAddComment = { text -> viewModel.addComment(commentTarget.post.id, text) },
                onLikeComment = viewModel::toggleLikeComment,
                onUserClick = ::openUser
            )
        }

        // Share to DM Bottom Sheet
        val shareTargetId = sharePostId
        if (shareTargetId != null) {
            ShareToDmBottomSheet(
                users = allUsers,
                onDismiss = { sharePostId = null },
                onSendToUser = { peer ->
                    viewModel.sendDirectMessage(
                        peerUserId = peer.id,
                        text = "",
                        sharedPostId = shareTargetId
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Sent to @${peer.username}")
                    }
                }
            )
        }

        // Full-Screen Story Viewer Overlay
        val storyGroupIdx = activeStoryGroupIndex
        if (storyGroupIdx != null && storyGroups.isNotEmpty()) {
            StoryViewerOverlay(
                storyGroups = storyGroups,
                initialGroupIndex = storyGroupIdx,
                onClose = { activeStoryGroupIndex = null },
                onStoryViewed = viewModel::markStorySeen,
                onReplyToStory = { peerId, text ->
                    viewModel.sendDirectMessage(peerId, text)
                    scope.launch {
                        snackbarHostState.showSnackbar("Reply sent")
                    }
                },
                onUserClick = ::openUser
            )
        }
    }
}
