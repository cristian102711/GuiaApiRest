package com.example.guiaapirest.data.remote

import com.example.guiaapirest.data.model.Post
import retrofit2.http.GET

// Esta interfaz define los endpoints HTTP
interface ApiService {
    // Define una solicitud GET al endpoint /posts
    @GET("posts") // El endpoint correcto es "posts" no "/posts"
    suspend fun getPosts(): List<Post>
}