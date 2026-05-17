package com.example.cinetrack.model

data class WatchlistItem(
    val movieId: Int = 0,
    val title: String = "",
    val posterPath: String = "",
    val voteAverage: Double = 0.0,
    val addedAt: Long = System.currentTimeMillis()
)
