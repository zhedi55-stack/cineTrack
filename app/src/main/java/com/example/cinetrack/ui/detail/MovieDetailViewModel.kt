package com.example.cinetrack.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cinetrack.data.local.db.WatchlistDao
import com.example.cinetrack.model.WatchlistItem

class MovieDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val watchlistDao = WatchlistDao(application)

    private val _isInWatchlist = MutableLiveData<Boolean>()
    val isInWatchlist: LiveData<Boolean> = _isInWatchlist

    private val _watchlistMessage = MutableLiveData<String>()
    val watchlistMessage: LiveData<String> = _watchlistMessage

    fun checkWatchlistStatus(movieId: Int) {
        _isInWatchlist.value = watchlistDao.isInWatchlist(movieId)
    }

    fun toggleWatchlist(item: WatchlistItem) {
        val inWatchlist = watchlistDao.isInWatchlist(item.movieId)
        if (inWatchlist) {
            watchlistDao.removeFromWatchlist(item.movieId)
            _isInWatchlist.value    = false
            _watchlistMessage.value = "Removed from watchlist"
        } else {
            watchlistDao.addToWatchlist(item)
            _isInWatchlist.value    = true
            _watchlistMessage.value = "Added to watchlist"
        }
    }
}
