package com.example.animeku


// NewEpisodeAdapter.kt
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class NewEpisodeAdapter(
    private val onItemClick: (Anime) -> Unit,
    private val onAddClick: (Anime) -> Unit
) : ListAdapter<Anime, NewEpisodeAdapter.ViewHolder>(AnimeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_new_episode, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val anime = getItem(position)
        holder.bind(anime)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.iv_anime_thumbnail)
        private val titleView: TextView = itemView.findViewById(R.id.tv_anime_title)
        private val addButton: ImageView = itemView.findViewById(R.id.iv_play_button)

        fun bind(anime: Anime) {
            Glide.with(itemView.context)
                .load(anime.imageUrl)
                .into(imageView)

            titleView.text = anime.title

            itemView.setOnClickListener {
                onItemClick(anime)
            }

            addButton.setOnClickListener {
                onAddClick(anime)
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
