package com.example.cinetrack.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.cinetrack.data.local.db.WatchlistDao
import com.example.cinetrack.data.local.file.FileStorage

// Ch.5: Started Service — s'exécute en arrière-plan sans interface utilisateur
class WatchlistExportService : Service() {

    companion object {
        private const val TAG = "WatchlistExportService"
        const val EXTRA_FILENAME = "extra_filename"
    }

    // Ch.5: Callback appelé une seule fois à la création du service
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate — service créé")
    }

    // Ch.5: Appelé à chaque startService() — retourne START_NOT_STICKY car opération unique
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand — démarrage de l'export")
        val filename = intent?.getStringExtra(EXTRA_FILENAME) ?: "watchlist_export.txt"
        exportWatchlistToFile(filename)
        stopSelf()  // Ch.5: arrête le service quand le travail est terminé
        return START_NOT_STICKY
    }

    // Ch.7: Lecture SQLite + écriture dans le stockage interne
    private fun exportWatchlistToFile(filename: String) {
        val dao   = WatchlistDao(this)
        val items = dao.getAllWatchlistItems()

        val content = buildString {
            appendLine("=== CineTrack — Ma Watchlist ===")
            appendLine("Exporté le : ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.FRANCE).format(java.util.Date())}")
            appendLine("Nombre de films : ${items.size}")
            appendLine()
            items.forEachIndexed { i, item ->
                appendLine("${i + 1}. ${item.title}  ⭐ ${"%.1f".format(item.voteAverage)}/10")
            }
        }

        FileStorage(this).writeFile(filename, content)
        Log.d(TAG, "Export terminé — ${items.size} films écrits dans $filename")
    }

    // Ch.5: Service non lié — onBind retourne null
    override fun onBind(intent: Intent?): IBinder? = null

    // Ch.5: Callback appelé quand le service est détruit
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy — service arrêté")
    }
}
