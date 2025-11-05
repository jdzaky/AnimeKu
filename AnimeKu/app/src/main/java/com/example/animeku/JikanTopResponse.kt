package com.example.animeku

data class JikanTopResponse(
    val data: List<JikanAnimeData>,
    val pagination: JikanPagination
)