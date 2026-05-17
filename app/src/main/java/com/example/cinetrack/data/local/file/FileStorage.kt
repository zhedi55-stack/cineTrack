package com.example.cinetrack.data.local.file

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

// Ch.7: Stockage interne — openFileOutput / openFileInput
class FileStorage(private val context: Context) {

    fun writeFile(filename: String, content: String) {
        context.openFileOutput(filename, Context.MODE_PRIVATE).use { out ->
            out.write(content.toByteArray())
        }
    }

    fun readFile(filename: String): String? = try {
        val sb = StringBuilder()
        context.openFileInput(filename).use { input ->
            BufferedReader(InputStreamReader(input)).forEachLine { sb.appendLine(it) }
        }
        sb.toString()
    } catch (e: Exception) {
        null
    }
}
