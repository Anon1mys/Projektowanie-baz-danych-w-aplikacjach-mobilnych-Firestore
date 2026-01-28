package com.example.firestoreapp.data

import android.content.Context
import java.io.InputStream

object AssetReader {
    fun readAssetsFile(context: Context, filename: String): String {
        return context.assets.open(filename).use { inputStream ->
            inputStream.bufferedReader().use { it.readText() }
        }
    }
}
