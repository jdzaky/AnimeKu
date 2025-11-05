package com.example.animeku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AnimeAdapter(
    private val onItemClick: (Anime) -> Unit,
    private val onAddToWatchlistClick: (Anime) -> Unit
) : ListAdapter<Anime, AnimeAdapter.ViewHolder>(AnimeDiffCallback()) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_upcoming_anime, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val anime = getItem(position)
        holder.bind(anime)
    }



    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.iv_anime_cover)
        private val titleView: TextView = itemView.findViewById(R.id.tv_anime_title)
        private val releaseDateView: TextView = itemView.findViewById(R.id.tv_release_date)
        private val plotView: TextView = itemView.findViewById(R.id.tv_plot)
        private val addToWatchlistButton: ImageView = itemView.findViewById(R.id.iv_add_watchlist)

        fun bind(anime: Anime) {
            Glide.with(itemView.context)
                .load(anime.poster)
                .into(imageView)

            titleView.text = anime.title

            // Set release date
            releaseDateView.text = when {
                !anime.releaseDate.isNullOrEmpty() && anime.year != null ->
                    "Release: ${anime.releaseDate} ${anime.year}"
                !anime.releaseDate.isNullOrEmpty() ->
                    "Release: ${anime.releaseDate}"
                anime.year != null ->
                    "Release: ${anime.year}"
                else ->
                    "Release: Unknown"
            }

            // Set plot/synopsis
            plotView.text = if (!anime.synopsis.isNullOrEmpty()) {
                anime.synopsis
            } else {
                "No synopsis available"
            }

            // Set click listener for the entire item
            itemView.setOnClickListener {
                onItemClick(anime)
            }

            // Set click listener for the add to watchlist button
            addToWatchlistButton.setOnClickListener {
                onAddToWatchlistClick(anime)
            }
        }
    }

    class AnimeDiffCallback : DiffUtil.ItemCallback<Anime>() {
        override fun areItemsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem == newItem
        }
    }
}


