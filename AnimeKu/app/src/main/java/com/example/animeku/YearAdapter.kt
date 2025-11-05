package com.example.animeku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class YearAdapter(
    private val years: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<YearAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_year, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(years[position])
    }

    override fun getItemCount() = years.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textView: TextView = itemView.findViewById(R.id.tv_year)

        fun bind(year: String) {
            textView.text = year
            itemView.setOnClickListener { onItemClick(year) }
        }
    }
}
