// Episode.kt
package com.example.animeku

data class Episode(
    val id: Int,
    val title: String,
    val japaneseTitle: String?,
    val duration: Int?,
    val aired: String?,
    val isFiller: Boolean,
    val isRecap: Boolean,
    val synopsis: String?,
    val thumbnailUrl: String? = null

)
