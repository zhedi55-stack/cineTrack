package com.example.cinetrack.data.remote

import com.example.cinetrack.data.remote.dto.MovieDto
import com.example.cinetrack.data.remote.dto.MovieListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("page")    page: Int = 1
    ): MovieListResponseDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query")   query: String,
        @Query("page")    page: Int = 1
    ): MovieListResponseDto

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id")       movieId: Int,
        @Query("api_key") apiKey: String
    ): MovieDto
}