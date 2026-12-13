package com.example.ui.navigation

object NavRoutes {
    const val FEED = "feed"
    const val EXPLORE = "explore?query={query}"
    const val CREATE = "create"
    const val REELS = "reels"
    const val PROFILE = "profile"

    const val USER_PROFILE = "user_profile/{userId}"
    const val POST_DETAIL = "post_detail/{postId}"
    const val ACTIVITY = "activity"
    const val MESSAGES = "messages"
    const val CHAT = "chat/{peerUserId}"

    fun explore(query: String = ""): String =
        if (query.isBlank()) "explore?query=" else "explore?query=$query"

    fun userProfile(userId: String): String = "user_profile/$userId"
    fun postDetail(postId: String): String = "post_detail/$postId"
    fun chat(peerUserId: String): String = "chat/$peerUserId"
}
