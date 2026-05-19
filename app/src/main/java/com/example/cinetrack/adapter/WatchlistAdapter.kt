package com.example.cinetrack.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinetrack.databinding.ItemWatchlistBinding
import com.example.cinetrack.model.WatchlistItem

class WatchlistAdapter(
    private val items: List<WatchlistItem>,
    private val onRemove: (WatchlistItem) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.WatchlistViewHolder>() {

    inner class WatchlistViewHolder(private val binding: ItemWatchlistBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WatchlistItem) {
            binding.tvTitle.text  = item.title
            binding.tvRating.text = "⭐ ${"%.1f".format(item.voteAverage)}"

            val posterUrl = if (item.posterPath.isNotEmpty())
                "https://image.tmdb.org/t/p/w200${item.posterPath}" else ""

            Glide.with(binding.root.context)
                .load(posterUrl)
                .centerCrop()
                .into(binding.ivPoster)

            binding.btnRemove.setOnClickListener { onRemove(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        WatchlistViewHolder(
            ItemWatchlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: WatchlistViewHolder, position: Int) =
        holder.bind(items[position])

    override fun getItemCount() = items.size
}