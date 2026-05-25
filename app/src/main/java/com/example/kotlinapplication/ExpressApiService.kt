package com.example.kotlinapplication

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path
import retrofit2.http.Header

interface ExpressApiService {
    @POST("/api/register")
    suspend fun register(@Body request: AuthRequest): Response<RegisterResponse>

    @POST("/api/login")
    suspend fun login(@Body request: AuthRequest): Response<LoginResponse>

    @GET("/api/posts")
    suspend fun getPosts(@Query("category") category: String? = null): retrofit2.Response<List<Post>>

    @POST("/api/posts")
    suspend fun createPost(
        @Header("Authorization") token: String,
        @Body post: PostRequest
    ): retrofit2.Response<Post>

    // Редагування поста
    @PUT("/api/posts/{id}")
    suspend fun updatePost(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body post: PostRequest
    ): retrofit2.Response<Post>

    @DELETE("/api/posts/{id}")
    suspend fun deletePost(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): retrofit2.Response<Any>

    @GET("/api/posts/{postId}/comments")
    suspend fun getComments(@Path("postId") postId: Int): retrofit2.Response<List<Comment>>

    @POST("/api/posts/{postId}/comments")
    suspend fun addComment(
        @Path("postId") postId: Int,
        @Body comment: CommentRequest
    ): retrofit2.Response<Comment>

    @DELETE("/api/comments/{id}")
    suspend fun deleteComment(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): retrofit2.Response<Any>
}

