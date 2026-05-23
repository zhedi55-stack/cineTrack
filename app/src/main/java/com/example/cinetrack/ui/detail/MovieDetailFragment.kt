package com.example.cinetrack.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.cinetrack.databinding.FragmentMovieDetailBinding
import com.example.cinetrack.model.WatchlistItem

// Ch.6: Fragment avec son propre cycle de vie — onCreateView + onViewCreated
class MovieDetailFragment : Fragment() {

    private var _binding: FragmentMovieDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieDetailViewModel by viewModels()

    private var movieId     = 0
    private var title       = ""
    private var overview    = ""
    private var posterPath  = ""
    private var backdrop    = ""
    private var rating      = 0.0
    private var releaseDate = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        readArguments()
        populateUI()
        observeViewModel()
        viewModel.checkWatchlistStatus(movieId)
    }

    // Ch.6: lire les données passées par le Fragment précédent via Bundle
    private fun readArguments() {
        arguments?.let {
            movieId     = it.getInt("movieId")
            title       = it.getString("title", "")
            overview    = it.getString("overview", "")
            posterPath  = it.getString("posterPath", "")
            backdrop    = it.getString("backdrop", "")
            rating      = it.getDouble("rating")
            releaseDate = it.getString("releaseDate", "")
        }
    }

    private fun populateUI() {
        binding.tvTitle.text    = title
        binding.tvRating.text   = "⭐ ${"%.1f".format(rating)} / 10"
        binding.tvOverview.text = overview

        val backdropUrl = if (backdrop.isNotEmpty())
            "https://image.tmdb.org/t/p/w1280$backdrop" else ""
        val posterUrl   = if (posterPath.isNotEmpty())
            "https://image.tmdb.org/t/p/w500$posterPath" else ""

        Glide.with(this)
            .load(backdropUrl.ifEmpty { posterUrl })
            .centerCrop()
            .into(binding.ivBackdrop)

        binding.btnAddToWatchlist.setOnClickListener {
            viewModel.toggleWatchlist(
                WatchlistItem(
                    movieId     = movieId,
                    title       = title,
                    posterPath  = posterPath,
                    voteAverage = rating
                )
            )
        }

        // Ch.3: Intent implicite — ACTION_SEND pour partager le film
        binding.btnShare.setOnClickListener {
            val shareText = "Je regarde \"$title\" sur CineTrack !\nNote : ${"%.1f".format(rating)}/10\n\nhttps://www.themoviedb.org/movie/$movieId"
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Film recommandé : $title")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            // Ch.3: Intent implicite — Android choisit l'app (WhatsApp, email, etc.)
            startActivity(Intent.createChooser(shareIntent, "Partager via…"))
        }
    }

    private fun observeViewModel() {
        viewModel.isInWatchlist.observe(viewLifecycleOwner) { inList ->
            binding.btnAddToWatchlist.text =
                if (inList) "Retirer de la watchlist" else "Ajouter à la watchlist"
        }
        viewModel.watchlistMessage.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
