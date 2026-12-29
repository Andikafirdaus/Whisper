package com.example.whisper.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.whisper.together.ListenTogetherManager
import java.util.concurrent.ConcurrentHashMap

internal sealed interface StatusVersiLagu {
    data class Ganti(val idBaru: String, val durasiBaruMs: Long) : StatusVersiLagu
    data object Sama : StatusVersiLagu
    data class TidakAda(val kedaluwarsaMs: Long) : StatusVersiLagu
}

internal interface PenyimpananVersiLagu {
    fun baca(): Map<String, String>
    fun simpan(videoId: String, nilai: String)
}

internal class VersiLaguPeta(
    private val penyimpanan: PenyimpananVersiLagu,
    private val barengAktif: () -> Boolean,
    private val sekarangMs: () -> Long = System::currentTimeMillis
) {
    private val peta = ConcurrentHashMap<String, StatusVersiLagu>().apply {
        penyimpanan.baca().forEach { (id, nilai) -> urai(nilai)?.let { put(id, it) } }
    }

    fun status(videoId: String): StatusVersiLagu? = peta[videoId]?.takeUnless {
        it is StatusVersiLagu.TidakAda && sekarangMs() >= it.kedaluwarsaMs
    }

    fun pengganti(videoId: String): StatusVersiLagu.Ganti? =
        if (barengAktif()) null else status(videoId) as? StatusVersiLagu.Ganti

    fun idEfektif(videoId: String): String = pengganti(videoId)?.idBaru ?: videoId

    fun durasiEfektifMs(videoId: String, durasiAsliMs: Long): Long =
        pengganti(videoId)?.durasiBaruMs ?: durasiAsliMs

    @Synchronized
    fun simpanHasil(videoId: String, kandidat: KandidatVersiLagu?) {
        if (barengAktif() || status(videoId) != null) return
        val nilai = when {
            kandidat == null -> StatusVersiLagu.TidakAda(sekarangMs() + TTL_MS)
            kandidat.videoId == videoId -> StatusVersiLagu.Sama
            else -> StatusVersiLagu.Ganti(kandidat.videoId, kandidat.durasiMs)
        }
        peta[videoId] = nilai
        penyimpanan.simpan(videoId, when (nilai) {
            is StatusVersiLagu.Ganti -> "ganti|${nilai.idBaru}|${nilai.durasiBaruMs}"
            StatusVersiLagu.Sama -> "sama"
            is StatusVersiLagu.TidakAda -> "tidak_ada|${nilai.kedaluwarsaMs}"
        })
    }

    private fun urai(nilai: String): StatusVersiLagu? {
        val bagian = nilai.split('|')
        return when {
            bagian.size == 3 && bagian[0] == "ganti" && bagian[1].isNotBlank() ->
                bagian[2].toLongOrNull()?.takeIf { it > 0L }?.let { StatusVersiLagu.Ganti(bagian[1], it) }
            nilai == "sama" -> StatusVersiLagu.Sama
            bagian.size == 2 && bagian[0] == "tidak_ada" ->
                bagian[1].toLongOrNull()?.let(StatusVersiLagu::TidakAda)
            else -> null
        }
    }

    companion object {
        private const val TTL_MS = 7L * 24 * 60 * 60 * 1000
        @Volatile private var instance: VersiLaguPeta? = null

        fun getInstance(context: Context): VersiLaguPeta = instance ?: synchronized(this) {
            instance ?: VersiLaguPeta(
                PreferensiVersiLagu(context.applicationContext), ListenTogetherManager::isConnected
            ).also { instance = it }
        }

        internal fun buatUntukUji(
            penyimpanan: PenyimpananVersiLagu,
            barengAktif: () -> Boolean,
            sekarangMs: () -> Long
        ) = VersiLaguPeta(penyimpanan, barengAktif, sekarangMs)
    }
}

private class PreferensiVersiLagu(private val context: Context) : PenyimpananVersiLagu {
    override fun baca(): Map<String, String> = try {
        context.getSharedPreferences("versi_lagu_peta", Context.MODE_PRIVATE).all
            .mapNotNull { (id, nilai) -> (nilai as? String)?.let { id to it } }.toMap()
    } catch (e: Exception) {
        Log.w("MusikPlayer", "Gagal membaca peta versi lagu" + " (${e.javaClass.simpleName})")
        emptyMap()
    }

    override fun simpan(videoId: String, nilai: String) {
        try {
            context.getSharedPreferences("versi_lagu_peta", Context.MODE_PRIVATE)
                .edit().putString(videoId, nilai).apply()
        } catch (e: Exception) {
            Log.w("MusikPlayer", "Gagal menyimpan peta versi lagu" + " (${e.javaClass.simpleName})")
        }
    }
}
