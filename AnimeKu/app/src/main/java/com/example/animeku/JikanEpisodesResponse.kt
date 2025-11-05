package com.example.animeku

data class JikanEpisodesResponse(
    val data: List<JikanEpisode>,
    val pagination: JikanPagination
)
