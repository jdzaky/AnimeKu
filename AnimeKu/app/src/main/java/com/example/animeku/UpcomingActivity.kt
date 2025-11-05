package com.example.animeku

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Toast

class UpcomingActivity : AppCompatActivity() {

    private lateinit var upcomingRecyclerView: RecyclerView
    private lateinit var animeRepository: AnimeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upcoming)

        // Initialize repository
        animeRepository = AnimeRepository(this)

        // Initialize UI components
        upcomingRecyclerView = findViewById(R.id.rv_upcoming_anime)

        // Setup RecyclerView
        upcomingRecyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false)
        val adapter = AnimeAdapter(
            onItemClick = { anime ->
                navigateToAnimeDetail(anime)
            },
            onAddToWatchlistClick = { anime ->
                addAnimeToWatchlist(anime)
            }
        )
        upcomingRecyclerView.adapter = adapter

        // Load upcoming anime
        loadUpcomingAnime(adapter)
        setupTopBar()
    }

    private fun addAnimeToWatchlist(anime: Anime) {
        // Cek apakah user sudah login
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to add to watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = UserManager.getCurrentUserId()

        // Cek apakah anime sudah ada di watchlist
        val dbHelper = DatabaseHelper.getInstance(this)
        if (dbHelper.isAnimeInWatchlist(userId, anime.id)) {
            Toast.makeText(this, "${anime.title} is already in your watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        // Buat objek UserAnime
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

        // Tambahkan ke database
        val result = dbHelper.addAnimeToWatchlist(userAnime)

        if (result > 0) {
            Toast.makeText(this, "${anime.title} added to watchlist", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to add to watchlist", Toast.LENGTH_SHORT).show()
        }
    }


    private fun setupTopBar() {
        findViewById<ImageView>(R.id.iv_profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<ImageView>(R.id.iv_search).setOnClickListener {
            startActivity(Intent(this, SearchAnimeActivity::class.java))
        }
    }

    private fun loadUpcomingAnime(adapter: AnimeAdapter) {
        animeRepository.getUpcomingAnime { animeList, error ->
            if (error != null) {
                Toast.makeText(
                    this@UpcomingActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                animeList?.let {
                    adapter.submitList(it)
                }
            }
        }
    }

    private fun navigateToAnimeDetail(anime: Anime) {
        val intent = Intent(this, AnimeDetailActivity::class.java).apply {
            putExtra("animeId", anime.id)
        }
        startActivity(intent)
    }
}
