package com.example.cinetrack.data.local.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Ch.7: Extend SQLiteOpenHelper to manage our local database
class MovieDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {

    // Ch.7: onCreate — called once when the database is first created
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_WATCHLIST_TABLE)
    }

    // Ch.7: onUpgrade — called when DATABASE_VERSION increases
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WATCHLIST")
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME    = "cinetrack.db"
        const val DATABASE_VERSION = 1

        const val TABLE_WATCHLIST  = "watchlist"
        const val COL_ID           = "movie_id"
        const val COL_TITLE        = "title"
        const val COL_POSTER       = "poster_path"
        const val COL_RATING       = "vote_average"
        const val COL_ADDED_AT     = "added_at"

        private const val CREATE_WATCHLIST_TABLE = """
            CREATE TABLE $TABLE_WATCHLIST (
                $COL_ID       INTEGER PRIMARY KEY,
                $COL_TITLE    TEXT NOT NULL,
                $COL_POSTER   TEXT,
                $COL_RATING   REAL,
                $COL_ADDED_AT INTEGER
            )
        """
    }
}