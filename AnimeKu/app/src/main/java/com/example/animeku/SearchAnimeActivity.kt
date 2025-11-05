// SearchAnimeActivity.kt
package com.example.animeku

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchAnimeActivity : AppCompatActivity() {
    private lateinit var searchEditText: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var animeRepository: AnimeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_anime)

        searchEditText = findViewById(R.id.et_search)
        recyclerView = findViewById(R.id.rv_search_results)

        recyclerView.layoutManager = LinearLayoutManager(this)
        animeRepository = AnimeRepository(this)

        // You might want to add an onEditorAction listener or button click from XML instead
        searchEditText.setOnEditorActionListener { _, _, _ ->
            val query = searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                searchAnime(query)
            } else {
                Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            }
            true
        }

        // Load trending anime when activity starts
        loadTrendingAnime()
    }

    private fun searchAnime(query: String) {
        animeRepository.searchAnime(query) { animeList, error ->
            if (error != null) {
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                return@searchAnime
            }

            if (animeList.isNullOrEmpty()) {
                Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
                return@searchAnime
            }

            val adapter = AnimeAdapter(
                onItemClick = { anime ->
                    // Navigate to detail screen
                    val intent = Intent(this, AnimeDetailActivity::class.java)
                    intent.putExtra("animeId", anime.id)
                    startActivity(intent)
                },
                onAddToWatchlistClick = { anime ->
                    addAnimeToWatchlist(anime)
                }
            )
            adapter.submitList(animeList)
            recyclerView.adapter = adapter
        }
    }

    private fun loadTrendingAnime() {
        animeRepository.getTrendingAnime { animeList, error ->
            if (error != null) {
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                return@getTrendingAnime
            }

            if (!animeList.isNullOrEmpty()) {
                val adapter = AnimeAdapter(
                    onItemClick = { anime ->
                        // Navigate to detail screen
                        val intent = Intent(this, AnimeDetailActivity::class.java)
                        intent.putExtra("animeId", anime.id)
                        startActivity(intent)
                    },
                    onAddToWatchlistClick = { anime ->
                        addAnimeToWatchlist(anime)
                    }
                )
                adapter.submitList(animeList)
                recyclerView.adapter = adapter
            }
        }
    }

    // Add this function to handle adding anime to watchlist
    private fun addAnimeToWatchlist(anime: Anime) {
        // Check if user is logged in
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to add to watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = UserManager.getCurrentUserId()

        // Check if anime is already in watchlist
        val dbHelper = DatabaseHelper.getInstance(this)
        if (dbHelper.isAnimeInWatchlist(userId, anime.id)) {
            Toast.makeText(this, "${anime.title} is already in your watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        // Create UserAnime object
        val userAnime = UserAnime(
            id = java.util.UUID.randomUUID().toString(),
            userId = userId,
            animeId = anime.id,
            title = anime.title,
            poster = anime.poster,
            status = "plan_to_watch",
            userRating = null,
            malRating = null,
            dateAdded = System.currentTimeMillis()
        )

        // Add to database
        val result = dbHelper.addAnimeToWatchlist(userAnime)

        if (result > 0) {
            Toast.makeText(this, "${anime.title} added to watchlist", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to add to watchlist", Toast.LENGTH_SHORT).show()
        }
    }

}
