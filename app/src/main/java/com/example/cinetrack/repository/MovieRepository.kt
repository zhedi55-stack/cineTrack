package com.example.cinetrack.repository

import com.example.cinetrack.data.remote.RetrofitClient
import com.example.cinetrack.model.Movie
import com.example.cinetrack.model.Resource

class MovieRepository {

    private val api    = RetrofitClient.tmdbApi
    private val apiKey = "17bdc451b0aefa4530d2c92c40cd78b9"

    suspend fun getPopularMovies(): Resource<List<Movie>> = try {
        val response = api.getPopularMovies(apiKey)
        Resource.Success(response.results.map { it.toMovie() })
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load movies")
    }

    suspend fun searchMovies(query: String): Resource<List<Movie>> = try {
        val response = api.searchMovies(apiKey, query)
        Resource.Success(response.results.map { it.toMovie() })
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Search failed")
    }

    suspend fun getMovieDetails(movieId: Int): Resource<Movie> = try {
        val dto = api.getMovieDetails(movieId, apiKey)
        Resource.Success(dto.toMovie())
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Failed to load movie details")
    }

    // Maps a DTO (network shape) to our clean domain model
    private fun com.example.cinetrack.data.remote.dto.MovieDto.toMovie() = Movie(
        id           = id,
        title        = title,
        overview     = overview,
        posterPath   = posterPath   ?: "",
        backdropPath = backdropPath ?: "",
        releaseDate  = releaseDate,
        voteAverage  = voteAverage,
        voteCount    = voteCount,
        popularity   = popularity,
        genreIds     = genreIds
    )
}