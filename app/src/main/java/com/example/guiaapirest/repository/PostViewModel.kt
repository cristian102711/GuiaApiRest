package com.example.guiaapirest.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guiaapirest.data.model.Post
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    private val repository = PostRepository()

    var postList: List<Post> by mutableStateOf(emptyList())
        private set

    init {
        fetchPosts()
    }

    private fun fetchPosts() {
        viewModelScope.launch {
            try {
                val posts = repository.getPosts()
                postList = posts
            } catch (e: Exception) {
                println("Error: ${e.message}")
            }
        }
    }
}
