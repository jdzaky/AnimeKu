package com.example.animeku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DecadeAdapter(
    private val decades: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<DecadeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_decade, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(decades[position])
    }

    override fun getItemCount() = decades.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.tv_decade)

        fun bind(decade: String) {
            textView.text = decade
            itemView.setOnClickListener { onItemClick(decade) }
        }
    }
}
