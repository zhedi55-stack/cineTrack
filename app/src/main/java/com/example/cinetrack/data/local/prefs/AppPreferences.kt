package com.example.cinetrack.data.local.prefs

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var isOnboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING, value).apply()

    var userDisplayName: String
        get() = prefs.getString(KEY_DISPLAY_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_DISPLAY_NAME, value).apply()

    // Ch.4: préférence ToggleButton — notifications activées
    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFICATIONS, value).apply()

    // Ch.4: préférence CheckBox — afficher uniquement les films bien notés (>7)
    var showTopRatedOnly: Boolean
        get() = prefs.getBoolean(KEY_TOP_RATED_ONLY, false)
        set(value) = prefs.edit().putBoolean(KEY_TOP_RATED_ONLY, value).apply()

    fun clear() = prefs.edit().clear().apply()

    companion object {
        private const val PREFS_NAME        = "cinetrack_prefs"
        private const val KEY_DARK_MODE     = "dark_mode"
        private const val KEY_ONBOARDING    = "onboarding_done"
        private const val KEY_DISPLAY_NAME  = "display_name"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
        private const val KEY_TOP_RATED_ONLY = "top_rated_only"
    }
}
