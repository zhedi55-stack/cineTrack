package com.example.cinetrack.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.cinetrack.R
import com.example.cinetrack.adapter.MovieAdapter
import com.example.cinetrack.databinding.FragmentHomeBinding
import com.example.cinetrack.model.Resource

// Ch.6 — Fragment: onCreateView inflates the layout, onViewCreated sets up UI logic
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var movieAdapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeMovies()
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter { movie ->
            // Pass all needed fields via Bundle (no SafeArgs needed)
            val bundle = Bundle().apply {
                putInt("movieId",       movie.id)
                putString("title",      movie.title)
                putString("overview",   movie.overview)
                putString("posterPath", movie.posterPath)
                putString("backdrop",   movie.backdropPath)
                putDouble("rating",     movie.voteAverage)
                putString("releaseDate",movie.releaseDate)
            }
            findNavController().navigate(R.id.movieDetailFragment, bundle)
        }
        binding.rvMovies.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = movieAdapter
        }
    }

    private fun observeMovies() {
        viewModel.movies.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.rvMovies.visibility    = View.GONE
                    binding.tvError.visibility     = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.rvMovies.visibility    = View.VISIBLE
                    movieAdapter.submitList(resource.data)
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.tvError.visibility     = View.VISIBLE
                    binding.tvError.text           = resource.message
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}