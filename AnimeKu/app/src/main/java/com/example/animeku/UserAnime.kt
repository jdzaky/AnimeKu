package com.example.animeku

data class UserAnime(
    val id: String,
    val userId: String,
    val animeId: String,
    val title: String,
    val poster: String?,
    val status: String, // completed, watching, plan_to_watch
    val userRating: Float? = null,
    val malRating: Float? = null,
    val dateAdded: Long = System.currentTimeMillis()
)
