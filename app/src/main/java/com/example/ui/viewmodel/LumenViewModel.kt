package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DirectMessageEntity
import com.example.data.local.LumenDatabase
import com.example.data.local.UserEntity
import com.example.data.repository.ActivityWithActor
import com.example.data.repository.ConversationSummary
import com.example.data.repository.PostWithDetails
import com.example.data.repository.SocialRepository
import com.example.data.repository.UserStoryGroup
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LumenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SocialRepository

    init {
        val dao = LumenDatabase.getInstance(application).socialDao()
        repository = SocialRepository(dao)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedPosts: StateFlow<List<PostWithDetails>> = repository.feedPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reels: StateFlow<List<PostWithDetails>> = repository.reels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storyGroups: StateFlow<List<UserStoryGroup>> = repository.storyGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversations: StateFlow<List<ConversationSummary>> = repository.conversations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadMessageCount: StateFlow<Int> = repository.unreadMessageCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activities: StateFlow<List<ActivityWithActor>> = repository.activities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadActivityCount: StateFlow<Int> = repository.unreadActivityCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val themeMode: StateFlow<ThemeMode> = repository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    fun observeConversation(peerUserId: String): Flow<List<DirectMessageEntity>> =
        repository.observeConversationMessages(peerUserId)

    fun observeUser(userId: String): Flow<UserEntity?> =
        repository.observeUser(userId)

    fun observePost(postId: String): Flow<PostWithDetails?> =
        repository.observePostDetails(postId)

    fun toggleLikePost(postId: String) {
        viewModelScope.launch { repository.toggleLikePost(postId) }
    }

    fun likePostOnDoubleTap(postId: String) {
        viewModelScope.launch { repository.likePostOnDoubleTap(postId) }
    }

    fun toggleSavePost(postId: String) {
        viewModelScope.launch { repository.toggleSavePost(postId) }
    }

    fun addComment(postId: String, text: String) {
        viewModelScope.launch { repository.addComment(postId, text) }
    }

    fun toggleLikeComment(commentId: String) {
        viewModelScope.launch { repository.toggleLikeComment(commentId) }
    }

    fun toggleFollow(userId: String) {
        viewModelScope.launch { repository.toggleFollow(userId) }
    }

    fun createPost(
        mediaUris: List<String>,
        caption: String,
        location: String,
        filterName: String,
        isReel: Boolean,
        category: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createPost(mediaUris, caption, location, filterName, isReel, category)
            onDone()
        }
    }

    fun createStory(mediaUri: String, caption: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createStory(mediaUri, caption)
            onDone()
        }
    }

    fun markStorySeen(storyId: String) {
        viewModelScope.launch { repository.markStorySeen(storyId) }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch { repository.deletePost(postId) }
    }

    fun sendDirectMessage(peerUserId: String, text: String, sharedPostId: String? = null) {
        viewModelScope.launch {
            repository.sendDirectMessage(peerUserId, text, sharedPostId)
        }
    }

    fun toggleLikeMessage(messageId: String) {
        viewModelScope.launch { repository.toggleLikeMessage(messageId) }
    }

    fun markConversationRead(peerUserId: String) {
        viewModelScope.launch { repository.markConversationRead(peerUserId) }
    }

    fun markActivitiesRead() {
        viewModelScope.launch { repository.markActivitiesRead() }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        website: String,
        avatarUri: String?
    ) {
        viewModelScope.launch {
            repository.updateCurrentUserProfile(displayName, username, bio, website, avatarUri)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }
}
