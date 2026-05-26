package com.example.cinetrack.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.widget.Toast

// Ch.5: BroadcastReceiver — reçoit les broadcasts système (changement réseau)
class NetworkChangeReceiver : BroadcastReceiver() {

    // Ch.5: onReceive est le point d'entrée du receiver
    override fun onReceive(context: Context, intent: Intent) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        @Suppress("DEPRECATION")
        val isConnected = cm.activeNetworkInfo?.isConnected == true
        val message = if (isConnected) "Connexion internet rétablie" else "Connexion internet perdue"
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
