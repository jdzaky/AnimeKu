package com.example.animeku

import com.google.gson.annotations.SerializedName

data class Anime(
    val id: String,
    val title: String,

    @SerializedName("poster")
    val poster: String? = null,

    @SerializedName("poster_url")
    val imageUrl: String? = null,

    val year: Int? = null,
    val status: String? = null,
    val episodes: Int? = null,
    val synopsis: String? = null,
    val genres: String = null.toString(),

    @SerializedName("mal_rating")
    val malRating: Float? = null,
    val trailerUrl: String? = null,

    val releaseDate: String?,
)


