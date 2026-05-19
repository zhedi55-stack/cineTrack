package com.example.cinetrack.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinetrack.model.Movie
import com.example.cinetrack.model.Resource
import com.example.cinetrack.repository.MovieRepository
import kotlinx.coroutines.launch
import com.example.cinetrack.BuildConfig

class HomeViewModel : ViewModel() {

    private val repository = MovieRepository()

    private val _movies = MutableLiveData<Resource<List<Movie>>>()
    val movies: LiveData<Resource<List<Movie>>> = _movies

    init {
        android.util.Log.d("TMDB_KEY", "Key = '${BuildConfig.TMDB_API_KEY}'")
        loadPopularMovies()
    }

    fun loadPopularMovies() {
        _movies.value = Resource.Loading
        viewModelScope.launch {
            _movies.value = repository.getPopularMovies()
        }
    }
}