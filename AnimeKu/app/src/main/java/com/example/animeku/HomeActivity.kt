package com.example.animeku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var ongoingAnimeViewPager: ViewPager2
    private lateinit var newEpisodesRecyclerView: RecyclerView
    private lateinit var handler: Handler
    private lateinit var ongoingAnimeAdapter: OngoingAnimeAdapter
    private val lastClickMap = mutableMapOf<String, Long>()



    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            val currentItem = ongoingAnimeViewPager.currentItem
            val count = ongoingAnimeAdapter.itemCount
            if (count > 0) {
                ongoingAnimeViewPager.setCurrentItem((currentItem + 1) % count, true)
            }
            handler.postDelayed(this, 3000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        handler = Handler(Looper.getMainLooper())

        UserManager.init(applicationContext)

        // Setup UI components
        setupOngoingAnimeSlider()
        setupNewEpisodes()
        setupTopBar()
        setupNavigationButtons()
        setupFilterCategories()

        // Load data
        loadOngoingAnime()
        loadNewReleases()
    }

    // Di HomeActivity.kt
    private fun setupFilterCategories() {
        val genres = listOf("Action", "Adventure", "Comedy", "Drama", "Fantasy", "Horror", "Romance", "Sci-Fi", "Slice of Life")
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val years = (currentYear downTo currentYear - 9).map { it.toString() }
        val decades = listOf("2020", "2010", "2000", "1990", "1980")

        // Setup genre RecyclerView
        val genreRecyclerView = findViewById<RecyclerView>(R.id.rv_genres)
        genreRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val genreAdapter = GenreAdapter(genres) { genre ->
            navigateToFilterAnime("genre", genre)
        }
        genreRecyclerView.adapter = genreAdapter

        // Setup decade RecyclerView
        val decadeRecyclerView = findViewById<RecyclerView>(R.id.rv_decades)
        decadeRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val decadeAdapter = DecadeAdapter(decades) { decade ->
            navigateToFilterAnime("decade", decade)
        }
        decadeRecyclerView.adapter = decadeAdapter

        // Setup year RecyclerView
        val yearRecyclerView = findViewById<RecyclerView>(R.id.rv_years)
        yearRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val yearAdapter = YearAdapter(years) { year ->
            navigateToFilterAnime("year", year)
        }
        yearRecyclerView.adapter = yearAdapter
    }




    private fun setupNavigationButtons() {
        findViewById<View>(R.id.btn_premiers).setOnClickListener {
            startActivity(Intent(this, UpcomingActivity::class.java))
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

    private fun setupOngoingAnimeSlider() {
        ongoingAnimeViewPager = findViewById(R.id.vp_ongoing_anime)
        ongoingAnimeAdapter = OngoingAnimeAdapter { anime ->
            navigateToAnimeDetail(anime)
        }
        ongoingAnimeViewPager.adapter = ongoingAnimeAdapter
        ongoingAnimeViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                // Reset auto-scroll timer when user manually changes page
                handler.removeCallbacks(autoScrollRunnable)
                startAutoScroll()
            }
        })
    }

    private fun setupNewEpisodes() {
        newEpisodesRecyclerView = findViewById(R.id.rv_new_episodes)
        newEpisodesRecyclerView.layoutManager = LinearLayoutManager(this
            , LinearLayoutManager.VERTICAL, false)
        val newEpisodesAdapter = NewEpisodeAdapter(
            onItemClick = { anime ->
                navigateToAnimeDetail(anime)
            },
            onAddClick = { anime ->
                addToWatchlist(anime)
            }
        )
        newEpisodesRecyclerView.adapter = newEpisodesAdapter
    }

    private fun loadOngoingAnime() {
        val repository = AnimeRepository(this)
        repository.getOngoingAnime { animeList, error ->
            if (error == null && animeList != null) {
                ongoingAnimeAdapter.submitList(animeList)
                if (animeList.isNotEmpty()) {
                    startAutoScroll()
                }
            } else {
                Toast.makeText(this@HomeActivity, "Failed to load ongoing anime: ${error?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadNewReleases() {
        val repository = AnimeRepository(this)
        repository.getUpcomingAnime { animeList, error ->
            if (error == null && animeList != null) {
                (newEpisodesRecyclerView.adapter as NewEpisodeAdapter).submitList(animeList.take(5))
            } else {
                Toast.makeText(this@HomeActivity, "Failed to load new releases: ${error?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }




    private fun addToWatchlist(anime: Anime) {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty()) {
            Toast.makeText(this, "Please login to add to watchlist", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val animeRepository = AnimeRepository(this@HomeActivity)
            val isInWatchlist = animeRepository.isInWatchlist(userId, anime.id)

            if (isInWatchlist) {
                Toast.makeText(this@HomeActivity, "${anime.title} already in watchlist", Toast.LENGTH_SHORT).show()
            } else {
                val userAnime = UserAnime(
                    id = "${userId}_${anime.id}",
                    userId = userId,
                    animeId = anime.id,
                    title = anime.title,
                    poster = anime.poster,
                    status = "plan_to_watch",
                    userRating = null,
                    malRating = anime.malRating
                )
                val success = animeRepository.addToWatchlist(userAnime)
                if (success > 0) {
                    Toast.makeText(this@HomeActivity, "${anime.title} added to watchlist", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@HomeActivity, "Failed to add to watchlist", Toast.LENGTH_SHORT).show()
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

    private fun navigateToFilterAnime(filterType: String, filterValue: String) {
        val tag = "$filterType:$filterValue"
        val lastClickTime = lastClickMap[tag] ?: 0L
        val currentTime = System.currentTimeMillis()

        // Tetapkan delay minimal antara klik ke 2000ms (2 detik)
        if (currentTime - lastClickTime < 2000) {
            Toast.makeText(this, "Please wait before making another request", Toast.LENGTH_SHORT).show()
            return
        }

        // Catat waktu klik ini
        lastClickMap[tag] = currentTime

        // Lanjutkan ke FilterAnimeActivity
        val intent = Intent(this, FilterAnimeActivity::class.java).apply {
            putExtra("filterType", filterType)
            putExtra("filterValue", filterValue)
            putExtra("limitResults", 5)
        }
        startActivity(intent)
    }




    private fun startAutoScroll() {
        handler.postDelayed(autoScrollRunnable, 2000) // 2 seconds
    }

    private fun stopAutoScroll() {
        handler.removeCallbacks(autoScrollRunnable)
    }

    override fun onResume() {
        super.onResume()
        startAutoScroll()
    }

    override fun onPause() {
        super.onPause()
        stopAutoScroll()
    }
}
