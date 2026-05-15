package com.example.cinetrack.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.fragment.app.Fragment
import com.example.cinetrack.data.local.prefs.AppPreferences
import com.example.cinetrack.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = AppPreferences(requireContext())

        // Ch.7: SharedPreferences — charger et sauvegarder le mode sombre
        binding.switchDarkMode.isChecked = prefs.isDarkMode
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.isDarkMode = isChecked
        }

        // Ch.4: ToggleButton avec OnCheckedChangeListener — notifications
        binding.toggleNotifications.isChecked = prefs.notificationsEnabled
        binding.toggleNotifications.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            prefs.notificationsEnabled = isChecked  // Ch.7: persisté via SharedPreferences
        }

        // Ch.2: CheckBox avec OnCheckedChangeListener — filtre top rated
        binding.checkBoxTopRated.isChecked = prefs.showTopRatedOnly
        binding.checkBoxTopRated.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            prefs.showTopRatedOnly = isChecked  // Ch.7: persisté via SharedPreferences
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
