package com.example.whisper.data.repository

import android.content.Context
import android.util.Log

/**
 * Ingatan ID video supaya item yang sama dianggap video lagi saat
 * diputar dari Favorit/Riwayat/Playlist.
 *
 * Pola sama dengan [VersiLaguPeta]: antarmuka penyimpanan + implementasi
 * SharedPreferences ("jenis_video_peta"), semua akses dibungkus try/catch,
 * maksimal 2000 ID; jika penuh, ID tertua dibuang.
 */
internal interface PenyimpananJenisVideo {
    fun baca(): String?
    fun simpan(nilai: String)
}

internal class JenisVideoPeta(private val penyimpanan: PenyimpananJenisVideo) {
    private val ids = LinkedHashSet<String>().apply {
        penyimpanan.baca()?.lineSequence()?.filter(POLA_ID::matches)?.forEach {
            if (add(it) && size > MAKSIMAL_ID) remove(first())
        }
    }

    @Synchronized
    fun catat(videoId: String) {
        if (!POLA_ID.matches(videoId) || !ids.add(videoId)) return
        if (ids.size > MAKSIMAL_ID) ids.remove(ids.first())
        penyimpanan.simpan(ids.joinToString("\n"))
    }

    @Synchronized
    fun adalah(videoId: String): Boolean = videoId in ids

    companion object {
        private const val MAKSIMAL_ID = 2000
        private val POLA_ID = Regex("[A-Za-z0-9_-]+")
        @Volatile private var instance: JenisVideoPeta? = null

        fun getInstance(context: Context): JenisVideoPeta = instance ?: synchronized(this) {
            instance ?: JenisVideoPeta(PreferensiJenisVideo(context.applicationContext)).also { instance = it }
        }
    }
}

private class PreferensiJenisVideo(private val context: Context) : PenyimpananJenisVideo {
    private fun prefs() = context.getSharedPreferences("jenis_video_peta", Context.MODE_PRIVATE)

    override fun baca(): String? = try {
        prefs().getString("ids", null)
    } catch (e: Exception) {
        Log.w("MusikPlayer", "Gagal membaca peta jenis video" + " (${e.javaClass.simpleName})")
        null
    }

    override fun simpan(nilai: String) {
        try {
            prefs().edit().putString("ids", nilai).apply()
        } catch (e: Exception) {
            Log.w("MusikPlayer", "Gagal menyimpan peta jenis video" + " (${e.javaClass.simpleName})")
        }
    }
}
