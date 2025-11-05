package com.example.animeku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide


class RecentlyWatchedAdapter(
    private val episodes: List<RecentlyWatchedEpisode>,
    private val onItemClick: (RecentlyWatchedEpisode) -> Unit
) : RecyclerView.Adapter<RecentlyWatchedAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile_anime, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val episode = episodes[position]
        holder.bind(episode)
    }

    override fun getItemCount(): Int = episodes.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val thumbnailView: ImageView = itemView.findViewById(R.id.iv_anime_poster)
        private val animeNameView: TextView = itemView.findViewById(R.id.tv_anime_title)
        private val episodeTitleView: TextView = itemView.findViewById(R.id.tv_episode_info)
//        private val watchedDateView: TextView = itemView.findViewById(R.id.tv_watched_date)

        fun bind(episode: RecentlyWatchedEpisode) {
            // Set anime name
            animeNameView.text = episode.animeTitle

            // Set episode title
            episodeTitleView.text = "Episode ${episode.episodeId}: ${episode.episodeTitle}"


            // Load thumbnail
            if (!episode.thumbnailUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(episode.thumbnailUrl)
                    .placeholder(R.drawable.placeholder_anime)
                    .error(R.drawable.placeholder_anime)
                    .into(thumbnailView)
            } else {
                thumbnailView.setImageResource(R.drawable.placeholder_anime)
            }

            // Set click listener
            itemView.setOnClickListener {
                onItemClick(episode)
            }
        }
    }
}
