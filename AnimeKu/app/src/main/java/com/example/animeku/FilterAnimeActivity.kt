package com.example.animeku

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.ArrayAdapter
import java.util.UUID

class FilterAnimeActivity : AppCompatActivity() {

    private lateinit var animeRecyclerView: RecyclerView
    private lateinit var allAnimeTitleTextView: TextView
    private lateinit var animeRepository: AnimeRepository
    private lateinit var filterSpinner: Spinner
    private lateinit var valueSpinner: Spinner


    private var filterType: String = ""
    private var filterValue: String = ""


    // Define filter options
    private val filterTypes = listOf("genre", "year", "decade")
    private val genreValues = listOf("Action", "Adventure", "Comedy", "Drama", "Fantasy", "Horror", "Romance", "Sci-Fi", "Slice of Life")
    private val yearValues = (2025 downTo 1950).map { it.toString() }
    private val decadeValues = listOf("2020", "2010", "2000", "1990", "1980", "1970", "1960")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filter_anime)

        animeRepository = AnimeRepository(this)


        // Get filter parameters
        filterType = intent.getStringExtra("filterType") ?: ""
        filterValue = intent.getStringExtra("filterValue") ?: ""

        // Validasi filter type dan value
        if (!validateFilter()) {
            Toast.makeText(this, "Invalid filter parameters", Toast.LENGTH_SHORT).show()
            finish()
            return
        }


        // Initialize UI components
        animeRecyclerView = findViewById(R.id.rv_filtered_anime)
        allAnimeTitleTextView = findViewById(R.id.tv_all_anime_title)

        filterSpinner = findViewById(R.id.spinner_filter_type)
        valueSpinner = findViewById(R.id.spinner_filter_value)

        // Set title based on filter type
        setFilterTitle()

        setupFilterSpinners()


        // Setup RecyclerView
        animeRecyclerView.layoutManager = LinearLayoutManager(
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
        animeRecyclerView.adapter = adapter

        // Load filtered anime
        loadFilteredAnime(adapter)
        setupTopBar()
    }

    private fun validateFilter(): Boolean {
        // Validasi filterType
        if (!filterTypes.contains(filterType)) {
            return false
        }

        // Validasi filterValue berdasarkan tipe
        return when (filterType) {
            "genre" -> genreValues.contains(filterValue)
            "year" -> yearValues.contains(filterValue)
            "decade" -> decadeValues.contains(filterValue)
            else -> false
        }
    }

    private fun setupFilterSpinners() {
        // Setup filter type spinner
        val filterAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, filterTypes.map {
            it.capitalize()
        })
        filterSpinner.adapter = filterAdapter
        // Atur tampilan dropdown
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        filterSpinner.adapter = filterAdapter

        // Set initial selection based on intent or default
        val filterTypeIndex = filterTypes.indexOf(filterType)
        if (filterTypeIndex != -1) {
            filterSpinner.setSelection(filterTypeIndex)
        }

        // Setup value spinner based on filter type
        updateValueSpinner(filterType)

        // Set initial selection for value spinner
        if (filterValue.isNotEmpty()) {
            val valueIndex = when (filterType) {
                "genre" -> genreValues.indexOf(filterValue)
                "year" -> yearValues.indexOf(filterValue)
                "decade" -> decadeValues.indexOf(filterValue)
                else -> -1
            }
            if (valueIndex != -1) {
                valueSpinner.setSelection(valueIndex)
            }
        }

        // Setup listener for filter type changes
        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedFilter = filterTypes[position]
                updateValueSpinner(selectedFilter)
                filterType = selectedFilter
                // Apply filter when type changes
                if (valueSpinner.selectedItem != null) {
                    filterValue = valueSpinner.selectedItem.toString()
                    applyFilter()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }

        // Setup listener for value changes
        valueSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterValue = parent?.getItemAtPosition(position).toString()
                applyFilter()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }
    }

    private fun updateValueSpinner(filterType: String) {
        val values = when (filterType) {
            "genre" -> genreValues
            "year" -> yearValues
            "decade" -> decadeValues
            else -> listOf()
        }

        // Gunakan custom adapter untuk value spinner
        val valueAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, values)
        valueAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        valueSpinner.adapter = valueAdapter
    }

    private fun applyFilter() {
        // Update title
        setFilterTitle()

        // Reload anime with new filter
        val adapter = animeRecyclerView.adapter as AnimeAdapter
        loadFilteredAnime(adapter)
    }



    // Tambahkan fungsi untuk menambahkan anime ke watchlist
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
            id = UUID.randomUUID().toString(),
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

    private fun loadFilteredAnime(adapter: AnimeAdapter) {
        // Use the current class variables instead of intent extras
        val animeRepository = AnimeRepository(this)


        when (filterType) {
            "genre" -> {
                animeRepository.getAnimeByGenre(filterValue) { animeList, error ->
                    handleAnimeResult(animeList, error, adapter)
                }
            }
            "year" -> {
                animeRepository.getAnimeByYear(filterValue) { animeList, error ->
                    handleAnimeResult(animeList, error, adapter)
                }
            }
            "decade" -> {
                animeRepository.getAnimeByDecade(filterValue) { animeList, error ->
                    handleAnimeResult(animeList, error, adapter)
                }
            }
        }
    }




    private fun handleAnimeResult(animeList: List<Anime>?, error: Exception?, adapter: AnimeAdapter) {
        runOnUiThread {
            if (error == null && animeList != null) {
                adapter.submitList(animeList)
                if (animeList.isEmpty()) {
                    Toast.makeText(this, "No anime found", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Error: ${error?.message ?: "Unknown error"}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setFilterTitle() {
        val title = when (filterType) {
            "genre" -> "Genre: $filterValue"
            "year" -> "Year: $filterValue"
            "decade" -> "${filterValue}s"
            else -> "Filtered Anime"
        }
        allAnimeTitleTextView.text = title
    }

    private fun navigateToAnimeDetail(anime: Anime) {
        val intent = Intent(this, AnimeDetailActivity::class.java).apply {
            putExtra("animeId", anime.id)
        }
        startActivity(intent)
    }
}
