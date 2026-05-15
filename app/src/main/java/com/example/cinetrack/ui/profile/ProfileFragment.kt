package com.example.cinetrack.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.cinetrack.data.local.db.WatchlistDao
import com.example.cinetrack.databinding.FragmentProfileBinding
import com.example.cinetrack.service.WatchlistExportService
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        FirebaseAuth.getInstance().currentUser?.let { user ->
            binding.tvName.text  = user.displayName ?: "CineTrack User"
            binding.tvEmail.text = user.email ?: ""
        }

        // Ch.7: Lecture SQLite pour afficher le vrai nombre de films
        val count = WatchlistDao(requireContext()).getAllWatchlistItems().size
        binding.tvWatchlistCount.text = "$count film${if (count > 1) "s" else ""} dans la watchlist"

        // Ch.5: Lancer le Service via un Intent explicite (Ch.3)
        binding.btnExportWatchlist.setOnClickListener {
            val intent = Intent(requireContext(), WatchlistExportService::class.java).apply {
                putExtra(WatchlistExportService.EXTRA_FILENAME, "watchlist_export.txt")
            }
            requireContext().startService(intent)
            Toast.makeText(requireContext(), "Export en cours…", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
