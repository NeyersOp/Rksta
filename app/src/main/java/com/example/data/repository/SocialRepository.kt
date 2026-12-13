package com.example.data.repository

import com.example.data.local.ActivityEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CommentEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.PostEntity
import com.example.data.local.SocialDao
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

data class PostWithDetails(
    val post: PostEntity,
    val author: UserEntity,
    val comments: List<CommentWithAuthor>,
    val mediaList: List<String>
)

data class CommentWithAuthor(
    val comment: CommentEntity,
    val author: UserEntity
)

data class UserStoryGroup(
    val user: UserEntity,
    val stories: List<StoryEntity>,
    val hasUnseen: Boolean
)

data class ConversationSummary(
    val peer: UserEntity,
    val lastMessage: DirectMessageEntity,
    val unreadCount: Int
)

data class ActivityWithActor(
    val activity: ActivityEntity,
    val actor: UserEntity,
    val post: PostEntity?
)

object SampleMedia {
    const val TOKYO_NEON = "drawable:img_feed_tokyo_neon_1797157405288"
    const val ALPINE_SUNRISE = "drawable:img_feed_alpine_sunrise_1797157405604"
    const val ARTISAN_COFFEE = "drawable:img_feed_artisan_coffee_1797157403795"
    const val COASTAL_SURF = "drawable:img_feed_coastal_skate_1797157405620"

    val allCurated = listOf(
        TOKYO_NEON to "Tokyo Night",
        ALPINE_SUNRISE to "Alpine Dawn",
        ARTISAN_COFFEE to "Morning Cafe",
        COASTAL_SURF to "Golden Coast"
    )
}

class SocialRepository(private val dao: SocialDao) {

    val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()

    val currentUser: Flow<UserEntity?> = dao.observeCurrentUser()

    val themeMode: Flow<ThemeMode> = dao.observeSettings().map { settings ->
        when (settings?.darkModePref) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val feedPosts: Flow<List<PostWithDetails>> = combine(
        dao.observeAllPosts(),
        dao.observeAllUsers(),
        dao.observeAllComments()
    ) { posts, users, comments ->
        val userMap = users.associateBy { it.id }
        val commentsByPost = comments.groupBy { it.postId }
        posts.mapNotNull { post ->
            val author = userMap[post.authorId] ?: return@mapNotNull null
            val postComments = (commentsByPost[post.id] ?: emptyList()).mapNotNull { c ->
                val cAuthor = userMap[c.authorId] ?: return@mapNotNull null
                CommentWithAuthor(c, cAuthor)
            }
            val mediaList = post.mediaUrisCsv
                .split("|")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            PostWithDetails(
                post = post,
                author = author,
                comments = postComments,
                mediaList = mediaList
            )
        }
    }

    val reels: Flow<List<PostWithDetails>> = feedPosts.map { list ->
        list.filter { it.post.isReel }
    }

    val storyGroups: Flow<List<UserStoryGroup>> = combine(
        dao.observeAllStories(),
        dao.observeAllUsers()
    ) { stories, users ->
        val userMap = users.associateBy { it.id }
        val grouped = stories.groupBy { it.authorId }
        val current = users.firstOrNull { it.isCurrentUser }
        val groups = mutableListOf<UserStoryGroup>()

        // Current user stories first if they exist
        if (current != null) {
            val myStories = grouped[current.id].orEmpty()
            if (myStories.isNotEmpty()) {
                groups.add(
                    UserStoryGroup(
                        user = current,
                        stories = myStories,
                        hasUnseen = myStories.any { !it.isSeen }
                    )
                )
            }
        }

        // Followed / other creators sorted by unseen first
        grouped.entries
            .filter { it.key != current?.id }
            .mapNotNull { (authorId, userStories) ->
                val user = userMap[authorId] ?: return@mapNotNull null
                UserStoryGroup(
                    user = user,
                    stories = userStories,
                    hasUnseen = userStories.any { !it.isSeen }
                )
            }
            .sortedByDescending { it.hasUnseen }
            .forEach { groups.add(it) }

        groups
    }

    val conversations: Flow<List<ConversationSummary>> = combine(
        dao.observeAllMessages(),
        dao.observeAllUsers()
    ) { messages, users ->
        val userMap = users.associateBy { it.id }
        messages.groupBy { it.peerUserId }
            .mapNotNull { (peerId, thread) ->
                val peer = userMap[peerId] ?: return@mapNotNull null
                val last = thread.maxByOrNull { it.createdAt } ?: return@mapNotNull null
                val unread = thread.count { !it.senderIsMe && !it.isRead }
                ConversationSummary(peer, last, unread)
            }
            .sortedByDescending { it.lastMessage.createdAt }
    }

    val unreadMessageCount: Flow<Int> = dao.observeAllMessages().map { list ->
        list.count { !it.senderIsMe && !it.isRead }
    }

    val activities: Flow<List<ActivityWithActor>> = combine(
        dao.observeActivities(),
        dao.observeAllUsers(),
        dao.observeAllPosts()
    ) { activities, users, posts ->
        val userMap = users.associateBy { it.id }
        val postMap = posts.associateBy { it.id }
        activities.mapNotNull { act ->
            val actor = userMap[act.actorId] ?: return@mapNotNull null
            ActivityWithActor(act, actor, act.postId?.let { postMap[it] })
        }
    }

    val unreadActivityCount: Flow<Int> = dao.observeActivities().map { list ->
        list.count { !it.isRead }
    }

    fun observeConversationMessages(peerUserId: String): Flow<List<DirectMessageEntity>> =
        dao.observeConversation(peerUserId)

    fun observeUser(userId: String): Flow<UserEntity?> = dao.observeUserById(userId)

    fun observePostDetails(postId: String): Flow<PostWithDetails?> =
        feedPosts.map { list -> list.firstOrNull { it.post.id == postId } }

    suspend fun ensureSeeded() {
        if (dao.getUserCount() > 0) return

        val now = System.currentTimeMillis()
        val hour = 3_600_000L

        val users = listOf(
            UserEntity(
                id = "me",
                username = "alex.creates",
                displayName = "Alex Rivera",
                bio = "Visual storyteller & 35mm film lover.\nChasing golden hour across coasts & mountains.",
                website = "lumen.gallery/alex",
                avatarUri = SampleMedia.ARTISAN_COFFEE,
                accentHex = 0xFFFF4D6D,
                isVerified = true,
                isCurrentUser = true,
                isFollowing = false,
                followersCount = 2480,
                followingCount = 312,
                isOnline = true
            ),
            UserEntity(
                id = "u_kenji",
                username = "kenji.frames",
                displayName = "Kenji Takahashi",
                bio = "Night street photographer in Tokyo. Neon, rain & 50mm f/1.4.",
                website = "kenjiframes.jp",
                avatarUri = SampleMedia.TOKYO_NEON,
                accentHex = 0xFF0095F6,
                isVerified = true,
                isFollowing = true,
                followersCount = 48200,
                followingCount = 420,
                isOnline = true
            ),
            UserEntity(
                id = "u_elena",
                username = "elena.peaks",
                displayName = "Elena Vance",
                bio = "Alpine mountaineer & landscape minimalist. Living above the clouds.",
                website = "elenavance.co",
                avatarUri = SampleMedia.ALPINE_SUNRISE,
                accentHex = 0xFF7B2CBF,
                isVerified = true,
                isFollowing = true,
                followersCount = 19400,
                followingCount = 285,
                isOnline = true
            ),
            UserEntity(
                id = "u_milo",
                username = "milo.roast",
                displayName = "Milo & Kin",
                bio = "Specialty espresso, warm ceramics & slow Sunday mornings.",
                website = "miloandkin.cafe",
                avatarUri = SampleMedia.ARTISAN_COFFEE,
                accentHex = 0xFFFF9F1C,
                isVerified = false,
                isFollowing = true,
                followersCount = 8640,
                followingCount = 510,
                isOnline = false
            ),
            UserEntity(
                id = "u_kaia",
                username = "kaia.tides",
                displayName = "Kaia Solis",
                bio = "Big Sur coastlines, surf diaries & analog sunsets.",
                website = "kaiatides.surf",
                avatarUri = SampleMedia.COASTAL_SURF,
                accentHex = 0xFFD62976,
                isVerified = true,
                isFollowing = false,
                followersCount = 32100,
                followingCount = 198,
                isOnline = true
            )
        )

        val posts = listOf(
            PostEntity(
                id = "p_1",
                authorId = "u_kenji",
                mediaUrisCsv = "${SampleMedia.TOKYO_NEON}|${SampleMedia.ARTISAN_COFFEE}",
                caption = "Midnight rain in Shibuya hits different when the neon reflects across every puddle. Swipe for the quiet morning after. #streetphotography #tokyo #neon #35mm",
                location = "Shibuya, Tokyo",
                filterName = "Original",
                isReel = false,
                likesCount = 1482,
                isLiked = false,
                isSaved = true,
                category = "Street",
                createdAt = now - 1 * hour
            ),
            PostEntity(
                id = "p_2",
                authorId = "u_elena",
                mediaUrisCsv = SampleMedia.ALPINE_SUNRISE,
                caption = "First light breaking over the Dolomites ridge at 2,900m. Worth the 4 AM headlamp hike. #mountains #goldenhour #landscape #travel",
                location = "Dolomites, Italy",
                filterName = "Golden",
                isReel = true,
                audioTitle = "Golden Horizon · Ambient Tape",
                likesCount = 3290,
                isLiked = true,
                isSaved = false,
                category = "Travel",
                createdAt = now - 3 * hour
            ),
            PostEntity(
                id = "p_3",
                authorId = "u_milo",
                mediaUrisCsv = SampleMedia.ARTISAN_COFFEE,
                caption = "Sunday ritual: single-origin cortado, flaky butter croissant, and a fresh roll of Portra 400. #coffee #minimal #morningroutine",
                location = "Copenhagen, Denmark",
                filterName = "Matte",
                isReel = false,
                likesCount = 864,
                isLiked = false,
                isSaved = false,
                category = "Coffee & Food",
                createdAt = now - 6 * hour
            ),
            PostEntity(
                id = "p_4",
                authorId = "u_kaia",
                mediaUrisCsv = SampleMedia.COASTAL_SURF,
                caption = "Walking the cliff trail right as the Pacific turns liquid gold. Nothing beats dusk sessions. #surf #california #goldenhour #ocean",
                location = "Big Sur, California",
                filterName = "Vivid",
                isReel = true,
                audioTitle = "Salt & Sunsets · Lo-Fi Waves",
                likesCount = 4120,
                isLiked = false,
                isSaved = true,
                category = "Travel",
                createdAt = now - 9 * hour
            ),
            PostEntity(
                id = "p_5",
                authorId = "me",
                mediaUrisCsv = "${SampleMedia.ALPINE_SUNRISE}|${SampleMedia.COASTAL_SURF}",
                caption = "Two moods from this month's film roll — high altitude silence and coastal salt air. #photography #film #travel",
                location = "Pacific Northwest",
                filterName = "Original",
                isReel = false,
                likesCount = 342,
                isLiked = true,
                isSaved = false,
                category = "Photography",
                createdAt = now - 16 * hour
            ),
            PostEntity(
                id = "p_6",
                authorId = "me",
                mediaUrisCsv = SampleMedia.TOKYO_NEON,
                caption = "Testing slow-shutter street shots in the rain. #street #nightphotography #lumen",
                location = "Downtown District",
                filterName = "Noir",
                isReel = true,
                audioTitle = "Rain on Asphalt · Original Audio",
                likesCount = 519,
                isLiked = false,
                isSaved = false,
                category = "Street",
                createdAt = now - 28 * hour
            )
        )

        val comments = listOf(
            CommentEntity(
                id = "c_1",
                postId = "p_1",
                authorId = "u_elena",
                text = "Those reflections on the asphalt are unreal!",
                likesCount = 24,
                createdAt = now - 45 * 60_000L
            ),
            CommentEntity(
                id = "c_2",
                postId = "p_1",
                authorId = "u_milo",
                text = "What lens did you shoot this on? So crisp.",
                likesCount = 9,
                createdAt = now - 30 * 60_000L
            ),
            CommentEntity(
                id = "c_3",
                postId = "p_2",
                authorId = "u_kaia",
                text = "Above the clouds never gets old.",
                likesCount = 17,
                createdAt = now - 2 * hour
            ),
            CommentEntity(
                id = "c_4",
                postId = "p_4",
                authorId = "me",
                text = "That warm glow along the cliffside is magic!",
                likesCount = 12,
                createdAt = now - 5 * hour
            )
        )

        val stories = listOf(
            StoryEntity(
                id = "s_1",
                authorId = "u_kenji",
                mediaUri = SampleMedia.TOKYO_NEON,
                caption = "Out shooting late tonight in Shibuya",
                isSeen = false,
                createdAt = now - 2 * hour
            ),
            StoryEntity(
                id = "s_2",
                authorId = "u_elena",
                mediaUri = SampleMedia.ALPINE_SUNRISE,
                caption = "2,900m sunrise check-in",
                isSeen = false,
                createdAt = now - 3 * hour
            ),
            StoryEntity(
                id = "s_3",
                authorId = "u_milo",
                mediaUri = SampleMedia.ARTISAN_COFFEE,
                caption = "Fresh morning pours",
                isSeen = false,
                createdAt = now - 4 * hour
            ),
            StoryEntity(
                id = "s_4",
                authorId = "u_kaia",
                mediaUri = SampleMedia.COASTAL_SURF,
                caption = "Swell looks clean at dusk",
                isSeen = true,
                createdAt = now - 5 * hour
            )
        )

        val messages = listOf(
            DirectMessageEntity(
                id = "m_1",
                peerUserId = "u_kenji",
                senderIsMe = false,
                text = "Hey Alex! Loved that night reel you posted.",
                isRead = false,
                createdAt = now - 50 * 60_000L
            ),
            DirectMessageEntity(
                id = "m_2",
                peerUserId = "u_kenji",
                senderIsMe = false,
                text = "Let me know if you want the LUT settings for rainy neon shots.",
                isRead = false,
                createdAt = now - 48 * 60_000L
            ),
            DirectMessageEntity(
                id = "m_3",
                peerUserId = "u_elena",
                senderIsMe = true,
                text = "The Dolomites shot is insane! Which trail did you take?",
                isRead = true,
                createdAt = now - 4 * hour
            ),
            DirectMessageEntity(
                id = "m_4",
                peerUserId = "u_elena",
                senderIsMe = false,
                text = "Seceda ridge before sunrise — total silence up there!",
                isRead = true,
                createdAt = now - 3 * hour
            ),
            DirectMessageEntity(
                id = "m_5",
                peerUserId = "u_milo",
                senderIsMe = false,
                text = "Saving a croissant for you next time you're in town.",
                sharedPostId = "p_3",
                isRead = true,
                createdAt = now - 10 * hour
            )
        )

        val activities = listOf(
            ActivityEntity(
                id = "a_1",
                actorId = "u_kenji",
                type = "LIKE",
                postId = "p_5",
                message = "liked your photo.",
                isRead = false,
                createdAt = now - 25 * 60_000L
            ),
            ActivityEntity(
                id = "a_2",
                actorId = "u_kaia",
                type = "FOLLOW",
                postId = null,
                message = "started following you.",
                isRead = false,
                createdAt = now - 2 * hour
            ),
            ActivityEntity(
                id = "a_3",
                actorId = "u_elena",
                type = "COMMENT",
                postId = "p_6",
                message = "commented: \"Love the monochrome contrast!\"",
                isRead = true,
                createdAt = now - 5 * hour
            ),
            ActivityEntity(
                id = "a_4",
                actorId = "u_milo",
                type = "MENTION",
                postId = "p_3",
                message = "mentioned you in a morning story.",
                isRead = true,
                createdAt = now - 14 * hour
            )
        )

        dao.insertUsers(users)
        dao.insertPosts(posts)
        dao.insertComments(comments)
        dao.insertStories(stories)
        dao.insertMessages(messages)
        dao.insertActivities(activities)
        dao.upsertSettings(AppSettingsEntity(id = 0, darkModePref = "SYSTEM"))
    }

    suspend fun toggleLikePost(postId: String) {
        val post = dao.getPostById(postId) ?: return
        val newLiked = !post.isLiked
        val delta = if (newLiked) 1 else -1
        dao.updatePost(
            post.copy(
                isLiked = newLiked,
                likesCount = (post.likesCount + delta).coerceAtLeast(0)
            )
        )
    }

    suspend fun likePostOnDoubleTap(postId: String) {
        val post = dao.getPostById(postId) ?: return
        if (!post.isLiked) {
            dao.updatePost(
                post.copy(
                    isLiked = true,
                    likesCount = post.likesCount + 1
                )
            )
        }
    }

    suspend fun toggleSavePost(postId: String) {
        val post = dao.getPostById(postId) ?: return
        dao.updatePost(post.copy(isSaved = !post.isSaved))
    }

    suspend fun addComment(postId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        dao.insertComment(
            CommentEntity(
                id = "c_${UUID.randomUUID()}",
                postId = postId,
                authorId = "me",
                text = trimmed,
                likesCount = 0,
                isLiked = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleLikeComment(commentId: String) {
        val comment = dao.getCommentById(commentId) ?: return
        val newLiked = !comment.isLiked
        dao.updateComment(
            comment.copy(
                isLiked = newLiked,
                likesCount = (comment.likesCount + if (newLiked) 1 else -1).coerceAtLeast(0)
            )
        )
    }

    suspend fun toggleFollow(userId: String) {
        if (userId == "me") return
        val target = dao.getUserById(userId) ?: return
        val me = dao.getUserById("me") ?: return
        val newFollowing = !target.isFollowing
        val delta = if (newFollowing) 1 else -1
        dao.updateUser(
            target.copy(
                isFollowing = newFollowing,
                followersCount = (target.followersCount + delta).coerceAtLeast(0)
            )
        )
        dao.updateUser(
            me.copy(
                followingCount = (me.followingCount + delta).coerceAtLeast(0)
            )
        )
    }

    suspend fun createPost(
        mediaUris: List<String>,
        caption: String,
        location: String,
        filterName: String,
        isReel: Boolean,
        category: String
    ) {
        if (mediaUris.isEmpty()) return
        val post = PostEntity(
            id = "p_${UUID.randomUUID()}",
            authorId = "me",
            mediaUrisCsv = mediaUris.joinToString("|"),
            caption = caption.trim(),
            location = location.trim(),
            filterName = filterName,
            isReel = isReel,
            audioTitle = if (isReel) "Original Audio · alex.creates" else "",
            likesCount = 0,
            isLiked = false,
            isSaved = false,
            category = category,
            createdAt = System.currentTimeMillis()
        )
        dao.insertPost(post)
    }

    suspend fun createStory(mediaUri: String, caption: String) {
        dao.insertStory(
            StoryEntity(
                id = "s_${UUID.randomUUID()}",
                authorId = "me",
                mediaUri = mediaUri,
                caption = caption.trim(),
                isSeen = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markStorySeen(storyId: String) {
        dao.markStorySeen(storyId)
    }

    suspend fun deletePost(postId: String) {
        dao.deletePostById(postId)
    }

    suspend fun sendDirectMessage(
        peerUserId: String,
        text: String,
        sharedPostId: String? = null
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && sharedPostId == null) return
        dao.insertMessage(
            DirectMessageEntity(
                id = "m_${UUID.randomUUID()}",
                peerUserId = peerUserId,
                senderIsMe = true,
                text = trimmed,
                sharedPostId = sharedPostId,
                isLiked = false,
                isRead = true,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleLikeMessage(messageId: String) {
        val msg = dao.getMessageById(messageId) ?: return
        dao.updateMessage(msg.copy(isLiked = !msg.isLiked))
    }

    suspend fun markConversationRead(peerUserId: String) {
        dao.markConversationRead(peerUserId)
    }

    suspend fun markActivitiesRead() {
        dao.markAllActivitiesRead()
    }

    suspend fun updateCurrentUserProfile(
        displayName: String,
        username: String,
        bio: String,
        website: String,
        avatarUri: String?
    ) {
        val me = dao.getUserById("me") ?: return
        dao.updateUser(
            me.copy(
                displayName = displayName.trim().ifEmpty { me.displayName },
                username = username.trim().lowercase().replace(" ", "_").ifEmpty { me.username },
                bio = bio.trim(),
                website = website.trim(),
                avatarUri = avatarUri ?: me.avatarUri
            )
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dao.upsertSettings(AppSettingsEntity(id = 0, darkModePref = mode.name))
    }
}
