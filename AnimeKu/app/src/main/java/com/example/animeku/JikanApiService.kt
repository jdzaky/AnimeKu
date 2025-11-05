package com.example.animeku

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JikanApiService {
    @GET("anime")
    fun searchAnime(
        @Query("q") query: String,
        @Query("limit") limit: Int = 5
    ): Call<JikanSearchResponse>

    @GET("anime/{id}/full")
    fun getAnimeFullById(
        @Path("id") id: Int
    ): Call<JikanAnimeResponse>

    @GET("anime/{id}")
    fun getAnimeById(
        @Path("id") id: Int
    ): Call<JikanAnimeResponse>

    @GET("top/anime")
    fun getTopAnime(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Call<JikanTopResponse>

    @GET("anime")
    fun getAnimeByStatus(
        @Query("status") status: String,
        @Query("limit") limit: Int = 20
    ): Call<JikanSearchResponse>

    @GET("anime/{id}/episodes")
    fun getAnimeEpisodes(
        @Path("id") id: Int,
        @Query("page") page: Int? = null
    ): Call<JikanEpisodesResponse>



    @GET("anime")
    fun getAnimeByDateRange(
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String,
        @Query("limit") limit: Int = 5
    ): Call<JikanSearchResponse>

}
