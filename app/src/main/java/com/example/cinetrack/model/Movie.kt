package com.example.cinetrack.model

data class Movie(
    val id: Int = 0,
    val title: String = "",
    val overview: String = "",
    val posterPath: String = "",
    val backdropPath: String = "",
    val releaseDate: String = "",
    val voteAverage: Double = 0.0,
    val voteCount: Int = 0,
    val popularity: Double = 0.0,
    val genreIds: List<Int> = emptyList()
) {
    val fullPosterUrl: String
        get() = if (posterPath.isNotEmpty())
            "https://image.tmdb.org/t/p/w500$posterPath"
        else ""

    val fullBackdropUrl: String
        get() = if (backdropPath.isNotEmpty())
            "https://image.tmdb.org/t/p/w1280$backdropPath"
        else ""
}
