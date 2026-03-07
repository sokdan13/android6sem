package com.example.android6sem

data class SocialPost(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val avatarUrl: String
)

data class Comment(
    val postId: Int,
    val id: Int,
    val name: String,
    val body: String
)

data class PostWithData(
    val postId: SocialPost,
    val comments: List<Comment> = emptyList(),
    val avatarState: LoadState = LoadState.LOADING,
    val commentsState: LoadState = LoadState.LOADING
)

enum class LoadState {
    LOADING, SUCCESS, ERROR
}