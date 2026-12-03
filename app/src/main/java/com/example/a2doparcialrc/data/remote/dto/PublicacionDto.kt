package com.example.a2doparcialrc.data.remote.dto

// GET https://jsonplaceholder.typicode.com/posts  (100 posts, ids del 1 al 100)
data class PublicacionDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
