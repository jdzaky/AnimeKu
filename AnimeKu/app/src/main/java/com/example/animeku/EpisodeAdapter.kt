// EpisodeAdapter.kt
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

class EpisodeAdapter(
    private val onItemClick: (Episode) -> Unit,
    private val onAddToRecentlyWatchedClick: (Episode) -> Unit
) : ListAdapter<Episode, EpisodeAdapter.ViewHolder>(EpisodeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_episode, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val episode = getItem(position)
        holder.bind(episode)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val thumbnailView: ImageView = itemView.findViewById(R.id.iv_episode_thumbnail)
        private val numberView: TextView = itemView.findViewById(R.id.tv_episode_number)
        private val titleView: TextView = itemView.findViewById(R.id.tv_episode_title)
        private val playButton: ImageView = itemView.findViewById(R.id.iv_add_episode)

        fun bind(episode: Episode) {
            // Tampilkan nomor episode
            numberView.text = "Episode ${episode.id}"

            // Tampilkan judul episode jika ada
            titleView.text = episode.title ?: "Episode ${episode.id}"

            // Tampilkan thumbnail jika ada
            if (!episode.thumbnailUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(episode.thumbnailUrl)
                    .placeholder(R.drawable.placeholder_anime)
                    .error(R.drawable.placeholder_anime)
                    .into(thumbnailView)
            } else {
                thumbnailView.setImageResource(R.drawable.placeholder_anime)
            }

            // Fungsi ketika item diklik
            itemView.setOnClickListener {
                onItemClick(episode)
            }

            // Fungsi ketika tombol play diklik - ubah untuk menambahkan ke recently watched
            playButton.setOnClickListener {
                onAddToRecentlyWatchedClick(episode) // Gunakan callback yang baru
            }
        }
    }

    class EpisodeDiffCallback : DiffUtil.ItemCallback<Episode>() {
        override fun areItemsTheSame(oldItem: Episode, newItem: Episode): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Episode, newItem: Episode): Boolean {
            return oldItem == newItem
        }
    }
}
