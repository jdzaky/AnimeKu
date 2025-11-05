package com.example.animeku

data class JikanEpisode(
    val mal_id: Int,
    val url: String?,
    val title: String?,
    val title_japanese: String?,
    val title_romanji: String?,
    val duration: Int?,
    val aired: String?,
    val filler: Boolean?,
    val recap: Boolean?,
    val synopsis: String?
)
