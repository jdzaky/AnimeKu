package com.example.animeku

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var usernameTextView: TextView
    private lateinit var watchlistRecyclerView: RecyclerView
    private lateinit var animeRepository: AnimeRepository
    private lateinit var editProfileTextView: TextView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recentlyWatchedRecyclerView: RecyclerView


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // Pastikan UserManager telah diinisialisasi
            if (!UserManager.isLoggedIn()) {
                // Redirect ke login screen
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
                return
            }
        } catch (e: Exception) {
            // Jika UserManager bermasalah, redirect ke login
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_profile)

        // Cek apakah view di setupTopBar tersedia di layout
        if (findViewById<ImageView>(R.id.iv_profile) != null &&
            findViewById<ImageView>(R.id.iv_search) != null) {
            setupTopBar()
        } else {
            // Gunakan Toast untuk memberitahu jika layout bermasalah
            Toast.makeText(this, "Layout error: Missing UI components", Toast.LENGTH_SHORT).show()
        }

        animeRepository = AnimeRepository(this)

        // Initialize database dengan try-catch untuk menangkap error
        try {
            dbHelper = DatabaseHelper.getInstance(this)
        } catch (e: Exception) {
            Toast.makeText(this, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Inisialisasi komponen UI lainnya
        usernameTextView = findViewById(R.id.tv_username)
        watchlistRecyclerView = findViewById(R.id.rv_plan_to_watch)
        editProfileTextView = findViewById(R.id.tv_edit_profile)

        // Set username dari UserManager
        usernameTextView.text = UserManager.getCurrentUsername()

        // Atur event listener untuk edit profile
        editProfileTextView.setOnClickListener {
            val intent = Intent(this, DetailProfileActivity::class.java)
            startActivity(intent)
        }
        // Inisialisasi RecyclerView untuk recently watched
        recentlyWatchedRecyclerView = findViewById(R.id.rv_recently_watched)
        recentlyWatchedRecyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false)

        // Load recently watched episodes
        loadRecentlyWatchedEpisodes()

        // Setup recyclerview dan load watchlist
        watchlistRecyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false)
        loadWatchlist()

        // Inisialisasi RecyclerView untuk completed anime
        val completedRecyclerView = findViewById<RecyclerView>(R.id.rv_completed)
        completedRecyclerView.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false)
        loadCompletedAnime()

    }

    private fun loadCompletedAnime() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty()) {
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val completedAnime = dbHelper.getUserAnimeByStatus(userId, "completed")

                withContext(Dispatchers.Main) {
                    val completedRecyclerView = findViewById<RecyclerView>(R.id.rv_completed)
                    val adapter = WatchlistAdapter(completedAnime) { userAnime ->
                        val intent = Intent(this@ProfileActivity, AnimeDetailActivity::class.java).apply {
                            putExtra("animeId", userAnime.animeId)
                        }
                        startActivity(intent)
                    }
                    completedRecyclerView.adapter = adapter
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProfileActivity, "Error loading completed anime: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    private fun loadRecentlyWatchedEpisodes() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty()) {
            return
        }

        // Menggunakan SQLite Database untuk mendapatkan recently watched episodes
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val recentlyWatched = dbHelper.getRecentlyWatchedEpisodes(userId)

                withContext(Dispatchers.Main) {
                    // Buat adapter untuk recently watched
                    val adapter = RecentlyWatchedAdapter(recentlyWatched) { recentEpisode ->
                        // Ketika item recently watched diklik, buka detail anime
                        val intent = Intent(this@ProfileActivity, AnimeDetailActivity::class.java).apply {
                            putExtra("animeId", recentEpisode.animeId)
                        }
                        startActivity(intent)
                    }
                    recentlyWatchedRecyclerView.adapter = adapter
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProfileActivity, "Error loading recently watched: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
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

    private fun loadWatchlist() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty()) {
            return
        }

        // Menggunakan SQLite Database untuk mendapatkan watchlist lokal
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val watchlist = dbHelper.getUserAnime(userId)

                withContext(Dispatchers.Main) {
                    val adapter = WatchlistAdapter(watchlist) { userAnime ->
                        // Ketika item watchlist diklik, buka detail anime menggunakan Jikan API
                        val intent = Intent(this@ProfileActivity, AnimeDetailActivity::class.java).apply {
                            putExtra("animeId", userAnime.animeId)
                        }
                        startActivity(intent)
                    }
                    watchlistRecyclerView.adapter = adapter
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProfileActivity, "Error loading watchlist: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
