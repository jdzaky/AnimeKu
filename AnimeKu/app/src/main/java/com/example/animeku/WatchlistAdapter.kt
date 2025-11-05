package com.example.animeku

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.animeku.databinding.ItemProfileAnimeBinding

class WatchlistAdapter(
    private val animeList: List<UserAnime>,
    private val onItemClick: (UserAnime) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.AnimeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimeViewHolder {
        val binding = ItemProfileAnimeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return AnimeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnimeViewHolder, position: Int) {
        holder.bind(animeList[position])
    }

    override fun getItemCount() = animeList.size

    inner class AnimeViewHolder(private val binding: ItemProfileAnimeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(anime: UserAnime) {
            binding.tvAnimeTitle.text = anime.title
            binding.tvRating.text = "Your Rating: ${anime.userRating}/10"
            binding.tvEpisodeInfo.text = "Status: ${anime.status}"

            // Load image
            Glide.with(binding.root.context)
                .load(anime.poster)
                .placeholder(R.drawable.placeholder_anime)
                .error(R.drawable.error_anime)
                .into(binding.ivAnimePoster)

            binding.root.setOnClickListener {
                onItemClick(anime)
            }
        }
    }
}
