package com.example.kotlinapplication

data class AuthRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val username: String,
    val userId: Int
)

data class RegisterResponse(
    val message: String
)

data class Post(
    val id: Int,
    val title: String,
    val content: String,
    val author: String,
    val date: String,
    val category: String
)

data class Comment(
    val id: Int,
    val post_id: Int,
    val author: String,
    val text: String,
    val date: String
)

data class PostRequest(
    val title: String,
    val content: String,
    val author: String,
    val category: String
)

data class CommentRequest(
    val author: String,
    val text: String
)