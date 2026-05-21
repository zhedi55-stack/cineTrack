package com.example.cinetrack.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinetrack.model.Movie
import com.example.cinetrack.model.Resource
import com.example.cinetrack.repository.MovieRepository
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val repository = MovieRepository()

    private val _results = MutableLiveData<Resource<List<Movie>>>()
    val results: LiveData<Resource<List<Movie>>> = _results

    fun search(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _results.value = Resource.Loading
            _results.value = repository.searchMovies(query)
        }
    }

    // Ch.4: tri des résultats selon le critère du Spinner
    fun sortResults(criterion: String) {
        val current = (_results.value as? Resource.Success)?.data ?: return
        val sorted = when (criterion) {
            "Note"          -> current.sortedByDescending { it.voteAverage }
            "Date de sortie" -> current.sortedByDescending { it.releaseDate }
            else             -> current.sortedByDescending { it.popularity }
        }
        _results.value = Resource.Success(sorted)
    }
}
