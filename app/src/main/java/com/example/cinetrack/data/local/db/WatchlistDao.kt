package com.example.cinetrack.data.local.db

import android.content.ContentValues
import android.content.Context
import com.example.cinetrack.model.WatchlistItem

// Ch.7: Uses SQLiteDatabase (execSQL + rawQuery) and Cursor
class WatchlistDao(context: Context) {

    private val dbHelper = MovieDbHelper(context)

    // Ch.7: rawQuery returns a Cursor — iterate it to read rows
    fun getAllWatchlistItems(): List<WatchlistItem> {
        val items = mutableListOf<WatchlistItem>()
        val db     = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ${MovieDbHelper.TABLE_WATCHLIST} ORDER BY ${MovieDbHelper.COL_ADDED_AT} DESC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                items.add(
                    WatchlistItem(
                        movieId     = it.getInt(it.getColumnIndexOrThrow(MovieDbHelper.COL_ID)),
                        title       = it.getString(it.getColumnIndexOrThrow(MovieDbHelper.COL_TITLE)),
                        posterPath  = it.getString(it.getColumnIndexOrThrow(MovieDbHelper.COL_POSTER)) ?: "",
                        voteAverage = it.getDouble(it.getColumnIndexOrThrow(MovieDbHelper.COL_RATING)),
                        addedAt     = it.getLong(it.getColumnIndexOrThrow(MovieDbHelper.COL_ADDED_AT))
                    )
                )
            }
        }
        return items
    }

    // Ch.7: execSQL via insert() to add a row
    fun addToWatchlist(item: WatchlistItem) {
        val db     = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MovieDbHelper.COL_ID,       item.movieId)
            put(MovieDbHelper.COL_TITLE,    item.title)
            put(MovieDbHelper.COL_POSTER,   item.posterPath)
            put(MovieDbHelper.COL_RATING,   item.voteAverage)
            put(MovieDbHelper.COL_ADDED_AT, item.addedAt)
        }
        db.insertWithOnConflict(
            MovieDbHelper.TABLE_WATCHLIST,
            null,
            values,
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    // Ch.7: execSQL to delete a row by primary key
    fun removeFromWatchlist(movieId: Int) {
        val db = dbHelper.writableDatabase
        db.execSQL(
            "DELETE FROM ${MovieDbHelper.TABLE_WATCHLIST} WHERE ${MovieDbHelper.COL_ID} = $movieId"
        )
    }

    // Ch.7: rawQuery + Cursor to check existence
    fun isInWatchlist(movieId: Int): Boolean {
        val db     = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM ${MovieDbHelper.TABLE_WATCHLIST} WHERE ${MovieDbHelper.COL_ID} = ?",
            arrayOf(movieId.toString())
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }
}