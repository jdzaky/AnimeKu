package com.example.animeku

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window

class AnimeDetailActivity : AppCompatActivity() {
    private lateinit var titleTextView: TextView
    private lateinit var synopsisTextView: TextView
    private lateinit var genresTextView: TextView
    private lateinit var statusTextView: TextView
    private lateinit var episodesTextView: TextView
    private lateinit var posterImageView: ImageView
    private lateinit var malRatingTextView: TextView
    private lateinit var userRatingBar: TextView
    private lateinit var addToWatchlistButton: Button
    private lateinit var episodesRecyclerView: RecyclerView
    private lateinit var episodeAdapter: EpisodeAdapter
    private lateinit var watchTrailerButton: Button



    private lateinit var animeRepository: AnimeRepository
    private var animeId: String? = null
    private var anime: Anime? = null
    private var selectedRating: Int = 0


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anime_detail)

        titleTextView = findViewById(R.id.tv_anime_title)
        synopsisTextView = findViewById(R.id.tv_synopsis)
        genresTextView = findViewById(R.id.tv_anime_genres)
        statusTextView = findViewById(R.id.tv_anime_status)
        episodesTextView = findViewById(R.id.tv_episode_count)
        posterImageView = findViewById(R.id.iv_anime_cover)
        malRatingTextView = findViewById(R.id.tv_mal_rating)
        userRatingBar = findViewById(R.id.tv_my_rating)
        addToWatchlistButton = findViewById(R.id.btn_add_watchlist)
        watchTrailerButton = findViewById(R.id.btn_watch_trailer)



        animeRepository = AnimeRepository(this)
        animeId = intent.getStringExtra("animeId")

        if (animeId == null) {
            Toast.makeText(this, "Error: Anime ID not provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        userRatingBar = findViewById(R.id.tv_my_rating)
        userRatingBar.setOnClickListener {
            showRatingDialog()
        }

        val markAsCompletedButton = findViewById<Button>(R.id.btn_watched_all)

        markAsCompletedButton.setOnClickListener {
            markAnimeAsCompleted()
        }

        episodesRecyclerView = findViewById(R.id.rv_episodes)
        episodeAdapter = EpisodeAdapter(
            onItemClick = { episode ->
                Toast.makeText(this, "Playing episode ${episode.title}", Toast.LENGTH_SHORT).show()
            },
            onAddToRecentlyWatchedClick = { episode ->
                anime?.let {
                    addToRecentlyWatched(episode, it.title, it.id)
                }
            }
        )


        episodesRecyclerView.adapter = episodeAdapter
        episodesRecyclerView.layoutManager = LinearLayoutManager(this)
        loadAnimeDetails()



        addToWatchlistButton.setOnClickListener {
            lifecycleScope.launch {
                val userId = UserManager.getCurrentUserId()
                if (userId.isEmpty()) {
                    Toast.makeText(this@AnimeDetailActivity, "Please login to add to watchlist", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val isInWatchlist = animeRepository.isInWatchlist(userId, animeId!!)
                if (isInWatchlist) {
                    val success = animeRepository.removeFromWatchlist(userId, animeId!!)
                    if (success > 0) {
                        addToWatchlistButton.text = "Add to Watchlist"
                        Toast.makeText(this@AnimeDetailActivity, "Removed from watchlist", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@AnimeDetailActivity, "Failed to remove from watchlist", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val anime = anime ?: return@launch
                    val userAnime = UserAnime(
                        id = "${userId}_${animeId}",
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
                        addToWatchlistButton.text = "Remove from Watchlist"
                        Toast.makeText(this@AnimeDetailActivity, "Added to watchlist", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@AnimeDetailActivity, "Failed to add to watchlist", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        watchTrailerButton.setOnClickListener {
            anime?.let {
                openTrailer(it)
            } ?: Toast.makeText(this, "Anime data not loaded yet", Toast.LENGTH_SHORT).show()
        }

        loadUserRating()
        setupTopBar()

    }

    private fun setupTopBar() {
        findViewById<ImageView>(R.id.iv_profile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<ImageView>(R.id.iv_search).setOnClickListener {
            startActivity(Intent(this, SearchAnimeActivity::class.java))
        }
    }

    private fun loadUserRating() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty() || animeId == null) {
            userRatingBar.text = "Tap to rate"
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val rating = animeRepository.getUserRating(userId, animeId!!)
            withContext(Dispatchers.Main) {
                if (rating > 0) {
                    updateUserRatingDisplay(rating)
                } else {
                    userRatingBar.text = "Tap to rate"
                }
            }
        }
    }

    private fun showRatingDialog() {
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to rate anime", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.layout_rate_anime)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val stars = mutableListOf<ImageView>()
        for (i in 1..10) {
            val starId = resources.getIdentifier("star_$i", "id", packageName)
            val star = dialog.findViewById<ImageView>(starId)
            stars.add(star)

            star.setOnClickListener { view ->
                val rating = view.tag.toString().toInt()
                updateStars(stars, rating)
                selectedRating = rating
                dialog.findViewById<TextView>(R.id.tv_rating_value).text = "$rating / 10"
            }
        }

        val userId = UserManager.getCurrentUserId()
        if (userId.isNotEmpty() && animeId != null) {
            lifecycleScope.launch(Dispatchers.IO) {
                val rating = animeRepository.getUserRating(userId, animeId!!)
                withContext(Dispatchers.Main) {
                    if (rating > 0) {
                        selectedRating = rating
                        updateStars(stars, rating)
                        dialog.findViewById<TextView>(R.id.tv_rating_value).text = "$rating / 10"
                    }
                }
            }
        }

        val saveButton = dialog.findViewById<Button>(R.id.btn_save_rating)
        saveButton.setOnClickListener {
            if (selectedRating > 0) {
                saveUserRating(selectedRating)
                updateUserRatingDisplay(selectedRating)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show()
            }
        }

        val cancelButton = dialog.findViewById<Button>(R.id.btn_cancel)
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun updateUserRatingDisplay(rating: Int) {
        userRatingBar.text = "My Rating: $rating/10"
        userRatingBar.visibility = View.VISIBLE
    }

    private fun updateStars(stars: List<ImageView>, rating: Int) {
        for (i in stars.indices) {
            val starPosition = i + 1
            if (starPosition <= rating) {
                stars[i].setImageResource(android.R.drawable.btn_star_big_on)
            } else {
                stars[i].setImageResource(android.R.drawable.btn_star_big_off)
            }
        }
    }

    private fun markAnimeAsCompleted() {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty() || animeId == null || anime == null) {
            Toast.makeText(this, "Failed to mark anime as completed", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                animeRepository.removeAllStatusFromWatchlist(userId, animeId!!)

                val userAnime = UserAnime(
                    id = "${userId}_${animeId}",
                    userId = userId,
                    animeId = anime!!.id,
                    title = anime!!.title,
                    poster = anime!!.poster,
                    status = "completed",
                    userRating = null,
                    malRating = anime!!.malRating
                )

                val result = animeRepository.addToCompleted(userAnime)

                runOnUiThread {
                    if (result > 0) {
                        Toast.makeText(this@AnimeDetailActivity, "Anime marked as completed!", Toast.LENGTH_SHORT).show()

                    } else {
                        Toast.makeText(this@AnimeDetailActivity, "Failed to mark as completed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@AnimeDetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }



    private fun updateWatchlistButtonText(isInWatchlist: Boolean) {
        addToWatchlistButton.text = if (isInWatchlist) "Remove from Watchlist" else "Add to Watchlist"
    }


    private fun loadAnimeDetails() {
        animeRepository.getAnimeDetails(animeId!!) { animeDetails, error ->
            if (error != null) {
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                return@getAnimeDetails
            }

            anime = animeDetails
            if (anime != null) {
                runOnUiThread {
                    updateUI(anime!!)

                    checkWatchlistStatus(animeId!!)
                }

                loadAnimeEpisodes()
            }
        }
    }

    private fun checkWatchlistStatus(animeId: String) {
        if (!UserManager.isLoggedIn()) {
            updateWatchlistButtonText(false)
            return
        }

        val userId = UserManager.getCurrentUserId()
        val dbHelper = DatabaseHelper.getInstance(this)

        val isInWatchlist = dbHelper.isAnimeInWatchlist(userId, animeId)

        updateWatchlistButtonText(isInWatchlist)
    }


    fun openTrailer(anime: Anime) {
        if (!anime.trailerUrl.isNullOrEmpty()) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(anime.trailerUrl))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to open trailer: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "No trailer available for this anime", Toast.LENGTH_SHORT).show()
        }
    }


    private fun loadAnimeEpisodes() {
        animeId?.let { id ->
            animeRepository.getAnimeEpisodes(id) { episodes, error ->
                if (error != null) {
                    Toast.makeText(this, "Error loading episodes: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@getAnimeEpisodes
                }

                if (episodes.isNullOrEmpty()) {
                    Toast.makeText(this, "No episodes available", Toast.LENGTH_SHORT).show()
                    return@getAnimeEpisodes
                }

                runOnUiThread {
                    episodeAdapter.submitList(episodes)
                }
            }
        }
    }



    private fun addToRecentlyWatched(episode: Episode, animeTitle: String, animeId: String) {
        if (!UserManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to track watched episodes", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = UserManager.getCurrentUserId()
        val dbHelper = DatabaseHelper.getInstance(this)

        val recentlyWatched = RecentlyWatchedEpisode(
            id = UUID.randomUUID().toString(),
            userId = userId,
            animeId = animeId,
            episodeId = episode.id.toString(),
            episodeTitle = episode.title,
            animeTitle = animeTitle,
            thumbnailUrl = episode.thumbnailUrl,
            watchedAt = System.currentTimeMillis()
        )

        val result = dbHelper.addToRecentlyWatched(recentlyWatched)

        if (result > 0) {
            Toast.makeText(this, "Added to recently watched", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to add to recently watched", Toast.LENGTH_SHORT).show()
        }
    }



    private fun updateUI(anime: Anime) {
        titleTextView.text = anime.title
        synopsisTextView.text = anime.synopsis ?: "No synopsis available"
        genresTextView.text = anime.genres ?: "Unknown"
        statusTextView.text = anime.status ?: "Unknown"
        episodesTextView.text = anime.episodes?.toString() ?: "Unknown"

        val malRatingStr = if (anime.malRating != null)
            "${anime.malRating}/10" else "No MAL rating"
        malRatingTextView.text = "MAL Rating: $malRatingStr"

        if (!anime.poster.isNullOrEmpty()) {
            Glide.with(this)
                .load(anime.poster)
                .placeholder(R.drawable.placeholder_anime)
                .error(R.drawable.error_anime)
                .into(posterImageView)
        } else {
            posterImageView.setImageResource(R.drawable.placeholder_anime)
        }
    }


    private fun saveUserRating(rating: Int) {
        val userId = UserManager.getCurrentUserId()
        if (userId.isEmpty() || animeId == null) return

        lifecycleScope.launch {
            val success = animeRepository.updateUserRating(userId, animeId!!, rating)
            if (success > 0) {
                Toast.makeText(this@AnimeDetailActivity, "Rating saved", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@AnimeDetailActivity, "Failed to save rating, watchlist or watch all this anime before rating", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
