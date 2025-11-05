package com.example.animeku

import android.content.Context
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AnimeRepository(private val context: Context) {
    private val apiService = JikanApiClient.apiService
    private val dbHelper = DatabaseHelper.getInstance(context)


    private fun convertToAnime(jikanAnime: JikanAnimeData): Anime {
        return Anime(
            id = jikanAnime.mal_id.toString(),
            title = jikanAnime.title,
            imageUrl = jikanAnime.images.jpg.large_image_url,
            poster = jikanAnime.images.jpg.large_image_url,
            status = jikanAnime.status ?: "Unknown",
            episodes = jikanAnime.episodes,
            synopsis = jikanAnime.synopsis,
            genres = jikanAnime.genres.joinToString(", ") { it.name },
            malRating = jikanAnime.score?.toFloat(),
            trailerUrl = jikanAnime.trailer?.url ?: "",
            releaseDate = jikanAnime.season
        )
    }

    fun searchAnime(query: String, callback: (List<Anime>?, Exception?) -> Unit) {
        val call = apiService.searchAnime(query)
        call.enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun removeAllStatusFromWatchlist(userId: String, animeId: String): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            DatabaseHelper.TABLE_USER_ANIME,
            "${DatabaseHelper.COLUMN_USER_ID} = ? AND ${DatabaseHelper.COLUMN_ANIME_ID} = ?",
            arrayOf(userId, animeId)
        )
    }


    fun getAnimeDetails(animeId: String, callback: (Anime?, Exception?) -> Unit) {
        val id = animeId.toIntOrNull() ?: return callback(null, Exception("Invalid anime ID"))

        JikanApiClient.apiService.getAnimeById(id).enqueue(object : Callback<JikanAnimeResponse> {
            override fun onResponse(call: Call<JikanAnimeResponse>, response: Response<JikanAnimeResponse>) {
                if (response.isSuccessful) {
                    val animeData = response.body()?.data
                    if (animeData != null) {
                        val anime = Anime(
                            id = animeData.mal_id.toString(),
                            title = animeData.title,
                            poster = animeData.images.jpg.large_image_url,
                            year = animeData.year,
                            status = animeData.status,
                            episodes = animeData.episodes,
                            synopsis = animeData.synopsis,
                            genres = animeData.genres.joinToString(", ") { it.name },
                            malRating = animeData.score?.toFloat(),
                            trailerUrl = animeData.trailer?.url ?: "",
                            releaseDate = animeData.aired?.from ?: ""
                        )
                        callback(anime, null)
                    } else {
                        callback(null, Exception("No data found"))
                    }
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanAnimeResponse>, t: Throwable) {
                callback(null, Exception(t.message ?: "Unknown error"))
            }
        })
    }



    fun getTrendingAnime(callback: (List<Anime>?, Exception?) -> Unit) {
        val call = apiService.getTopAnime(limit = 20)
        call.enqueue(object : Callback<JikanTopResponse> {
            override fun onResponse(call: Call<JikanTopResponse>, response: Response<JikanTopResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanTopResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun getOngoingAnime(callback: (List<Anime>?, Exception?) -> Unit) {
        val call = apiService.getAnimeByStatus("airing")
        call.enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun getUpcomingAnime(callback: (List<Anime>?, Exception?) -> Unit) {
        val call = apiService.getAnimeByStatus("upcoming")
        call.enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun getAnimeByDecade(decade: String, callback: (List<Anime>?, Exception?) -> Unit) {
        val startYear = decade.toIntOrNull() ?: return callback(null, Exception("Invalid decade format"))
        val endYear = startYear + 9

        val startDate = "$startYear-01-01"
        val endDate = "$endYear-12-31"

        JikanApiClient.apiService.getAnimeByDateRange(startDate, endDate, 20).enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun getAnimeByYear(year: String, callback: (List<Anime>?, Exception?) -> Unit) {
        val yearInt = year.toIntOrNull() ?: return callback(null, Exception("Invalid year format"))

        val startDate = "$yearInt-01-01"
        val endDate = "$yearInt-12-31"

        JikanApiClient.apiService.getAnimeByDateRange(startDate, endDate, 20).enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }


    fun addToWatchlist(userAnime: UserAnime): Long {
        return dbHelper.addAnimeToWatchlist(userAnime)
    }

    fun addToCompleted(userAnime: UserAnime): Long {
        return dbHelper.addAnimeToCompleted(userAnime)
    }

    fun removeFromWatchlist(userId: String, animeId: String): Int {
        return dbHelper.removeAnimeFromWatchlist(userId, animeId)
    }

    fun isInWatchlist(userId: String, animeId: String): Boolean {
        return dbHelper.isAnimeInWatchlist(userId, animeId)
    }

    fun updateUserRating(userId: String, animeId: String, rating: Int): Int {
        return dbHelper.updateAnimeUserRating(userId, animeId, rating)
    }



    fun getUserRating(userId: String, animeId: String): Int {
        val dbHelper = DatabaseHelper.getInstance(context)
        return dbHelper.getUserRating(userId, animeId)
    }


    fun getAnimeByGenre(genreName: String, callback: (List<Anime>?, Exception?) -> Unit) {
        val call = apiService.searchAnime(genreName, 20)
        call.enqueue(object : Callback<JikanSearchResponse> {
            override fun onResponse(call: Call<JikanSearchResponse>, response: Response<JikanSearchResponse>) {
                if (response.isSuccessful) {
                    val animeList = response.body()?.data?.map { convertToAnime(it) }
                    callback(animeList, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanSearchResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }

    fun getAnimeEpisodes(animeId: String, page: Int = 1, callback: (List<Episode>?, Exception?) -> Unit) {
        val call = apiService.getAnimeEpisodes(animeId.toInt(), page)
        call.enqueue(object : Callback<JikanEpisodesResponse> {
            override fun onResponse(call: Call<JikanEpisodesResponse>, response: Response<JikanEpisodesResponse>) {
                if (response.isSuccessful) {
                    val episodes = response.body()?.data?.map { jikanEpisode ->
                        Episode(
                            id = jikanEpisode.mal_id,
                            title = jikanEpisode.title ?: "Unknown title",
                            japaneseTitle = jikanEpisode.title_japanese,
                            duration = jikanEpisode.duration,
                            aired = jikanEpisode.aired,
                            isFiller = jikanEpisode.filler ?: false,
                            isRecap = jikanEpisode.recap ?: false,
                            synopsis = jikanEpisode.synopsis,
                            thumbnailUrl = jikanEpisode.url

                        )
                    }
                    callback(episodes, null)
                } else {
                    callback(null, Exception("Error: ${response.code()}"))
                }
            }

            override fun onFailure(call: Call<JikanEpisodesResponse>, t: Throwable) {
                callback(null, Exception(t.message))
            }
        })
    }


}
