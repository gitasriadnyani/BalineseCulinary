package com.gitaa.kulinerbali

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

object JsonHelper {
    fun getKulinerData(context: Context): List<Kuliner> {
        val jsonString: String
        try {
            // Membaca file JSON dari folder assets
            jsonString = context.assets.open("deskripsi(fix).json")
                .bufferedReader()
                .use { it.readText() }
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            return emptyList()
        }

        // Mengubah teks JSON menjadi List<Kuliner>
        val listKulinerType = object : TypeToken<List<Kuliner>>() {}.type
        return Gson().fromJson(jsonString, listKulinerType)
    }
}