package com.example.whisper.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Repository lokal untuk riwayat pencarian pengguna.
 * Menggunakan SharedPreferences dengan kuota maksimal 10 item, tanpa duplikat,
 * dan pencarian terbaru selalu di posisi paling atas.
 */
class SearchHistoryRepository private constructor(context: Context) {

    companion object {
        private const val PREFS_NAME = "riwayat_pencarian"
        private const val KEY_HISTORY = "daftar_riwayat"

        @Volatile
        private var instance: SearchHistoryRepository? = null

        fun getInstance(context: Context): SearchHistoryRepository {
            return instance ?: synchronized(this) {
                instance ?: SearchHistoryRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _history = MutableStateFlow<List<String>>(loadHistory())
    val history: StateFlow<List<String>> = _history.asStateFlow()

    private fun loadHistory(): List<String> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(raw)
            val list = ArrayList<String>(jsonArray.length())
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.optString(i)?.trim()
                if (!item.isNullOrEmpty()) {
                    list.add(item)
                }
            }
            rapikanRiwayat(list, "").also { rapi ->
                if (rapi.size != jsonArray.length()) tulisRiwayat(rapi)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun tulisRiwayat(list: List<String>) {
        val jsonArray = JSONArray()
        list.forEach { jsonArray.put(it) }
        prefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply()
    }

    private fun saveHistory(list: List<String>) {
        tulisRiwayat(list)
        _history.value = list
    }

    /** Menyimpan kueri terbaru di awal riwayat. */
    fun addSearch(query: String) {
        if (query.isBlank()) return
        saveHistory(rapikanRiwayat(_history.value, query))
    }

    /**
     * Menghapus satu item pencarian dari riwayat.
     */
    fun removeSearch(query: String) {
        val current = _history.value.toMutableList()
        current.removeAll { it.equals(query.trim(), ignoreCase = true) }
        saveHistory(current)
    }

    /**
     * Menghapus semua riwayat pencarian.
     */
    fun clearAll() {
        saveHistory(emptyList())
    }
}

internal fun rapikanRiwayat(lama: List<String>, baru: String, maks: Int = 10): List<String> =
    (sequenceOf(baru) + lama.asSequence())
        .map(String::trim)
        .filter(String::isNotEmpty)
        .distinctBy { it.lowercase() }
        .take(maks.coerceAtLeast(0))
        .toList()
