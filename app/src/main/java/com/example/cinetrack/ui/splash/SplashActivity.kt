package com.example.cinetrack.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.airbnb.lottie.LottieAnimationView
import com.example.cinetrack.R
import com.example.cinetrack.data.local.prefs.AppPreferences
import com.example.cinetrack.ui.auth.AuthActivity
import com.example.cinetrack.ui.main.MainActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var prefs: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        prefs = AppPreferences(this)

        val lottie = findViewById<LottieAnimationView>(R.id.lottieView)

        // Wait for animation then navigate
        lottie.addAnimatorListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                navigateNext()
            }
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationCancel(animation: android.animation.Animator) { navigateNext() }
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

    }

    private fun navigateNext() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val destination = if (currentUser != null) {
            // User is logged in → go to main app
            Intent(this, MainActivity::class.java)
        } else {
            // User not logged in → go to auth
            Intent(this, AuthActivity::class.java)
        }
        startActivity(destination)
        finish() // Remove splash from back stack so pressing Back doesn't return here
    }
}
