package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val website: String = "",
    val avatarUri: String = "",
    val accentHex: Long = 0xFFFF4D6D,
    val isVerified: Boolean = false,
    val isCurrentUser: Boolean = false,
    val isFollowing: Boolean = false,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isOnline: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val mediaUrisCsv: String,
    val caption: String,
    val location: String = "",
    val filterName: String = "Original",
    val isReel: Boolean = false,
    val audioTitle: String = "",
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val category: String = "Photography",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val text: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val mediaUri: String,
    val caption: String = "",
    val isSeen: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey val id: String,
    val peerUserId: String,
    val senderIsMe: Boolean,
    val text: String,
    val sharedPostId: String? = null,
    val isLiked: Boolean = false,
    val isRead: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val actorId: String,
    val type: String, // LIKE, COMMENT, FOLLOW, MENTION
    val postId: String? = null,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 0,
    val darkModePref: String = "SYSTEM" // SYSTEM, LIGHT, DARK
)
