package com.example.cinetrack.ui.watchlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cinetrack.adapter.WatchlistAdapter
import com.example.cinetrack.data.local.db.WatchlistDao
import com.example.cinetrack.databinding.FragmentWatchlistBinding

// Ch.6 + Ch.7: Fragment that reads saved movies from SQLite
class WatchlistFragment : Fragment() {

    private var _binding: FragmentWatchlistBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadWatchlist()
    }

    // Reload every time this fragment becomes visible (user may have added/removed)
    override fun onResume() {
        super.onResume()
        loadWatchlist()
    }

    private fun loadWatchlist() {
        // Ch.7: Read from SQLite using WatchlistDao (rawQuery + Cursor)
        val items = WatchlistDao(requireContext()).getAllWatchlistItems()

        if (items.isEmpty()) {
            binding.rvWatchlist.visibility = View.GONE
            binding.tvEmpty.visibility     = View.VISIBLE
        } else {
            binding.rvWatchlist.visibility = View.VISIBLE
            binding.tvEmpty.visibility     = View.GONE
            binding.rvWatchlist.layoutManager = LinearLayoutManager(requireContext())
            binding.rvWatchlist.adapter = WatchlistAdapter(items) { item ->
                WatchlistDao(requireContext()).removeFromWatchlist(item.movieId)
                loadWatchlist()
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}