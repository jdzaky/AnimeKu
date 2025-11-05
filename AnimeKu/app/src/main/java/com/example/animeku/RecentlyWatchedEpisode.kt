package com.example.animeku

data class RecentlyWatchedEpisode(
    val id: String,
    val userId: String,
    val animeId: String,
    val episodeId: String,
    val episodeTitle: String,
    val animeTitle: String,
    val thumbnailUrl: String?,
    val watchedAt: Long
)
