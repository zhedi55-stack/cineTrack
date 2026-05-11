package com.example.cinetrack.ui.main

import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupWithNavController
import com.example.cinetrack.R
import com.example.cinetrack.data.local.prefs.AppPreferences
import com.example.cinetrack.databinding.ActivityMainBinding
import com.example.cinetrack.receiver.NetworkChangeReceiver
import com.example.cinetrack.ui.auth.AuthActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    // Ch.5: instance du receiver pour l'enregistrement dynamique
    private val networkReceiver = NetworkChangeReceiver()

    // Ch.2: onCreate — initialisation de l'activité
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupNavigation()
        setupDrawerHeader()
    }

    // Ch.2: onStart — l'activité devient visible
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
        // Ch.5: enregistrement dynamique du BroadcastReceiver
        @Suppress("DEPRECATION")
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(networkReceiver, filter)
    }

    // Ch.2: onResume — l'activité est au premier plan, interaction possible
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    // Ch.2: onPause — l'activité perd le focus (autre app au-dessus)
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    // Ch.2: onStop — l'activité n'est plus visible
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
        // Ch.5: désenregistrement du receiver pour éviter les fuites mémoire
        unregisterReceiver(networkReceiver)
    }

    // Ch.2: onDestroy — l'activité est détruite
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.mainNavHostFragment) as NavHostFragment
        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.searchFragment,
                R.id.watchlistFragment,
                R.id.profileFragment
            ),
            binding.drawerLayout
        )

        // Ch.6: Navigation Component câble la BottomNav au FragmentManager
        binding.bottomNavView.setupWithNavController(navController)

        binding.navView.setNavigationItemSelectedListener { item ->
            binding.drawerLayout.closeDrawers()
            when (item.itemId) {
                R.id.nav_settings -> { navController.navigate(R.id.settingsFragment); true }
                R.id.nav_logout   -> { logout(); true }
                else -> false
            }
        }
    }

    private fun setupDrawerHeader() {
        val header  = binding.navView.getHeaderView(0)
        val tvName  = header.findViewById<TextView>(R.id.tvUserName)
        val tvEmail = header.findViewById<TextView>(R.id.tvUserEmail)
        FirebaseAuth.getInstance().currentUser?.let { user ->
            tvName.text  = user.displayName ?: "CineTrack User"
            tvEmail.text = user.email ?: ""
        }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        AppPreferences(this).clear()
        // Ch.3: Intent explicite vers AuthActivity
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
