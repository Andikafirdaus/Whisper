package com.example.whisper.data.local

import android.content.Context
import com.example.whisper.data.remote.YouTubeMusicApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap

internal fun perluMuatUlangSampul(
    waktuSimpan: Long,
    sekarang: Long,
    batasMs: Long = 7 * 24 * 60 * 60 * 1000L
): Boolean = waktuSimpan <= 0 || waktuSimpan > sekarang || sekarang - waktuSimpan >= batasMs

internal data class SampulGenre(val besar: String?, val kecil: String?)

internal object GenreCoverCache {
    private data class Entri(val sampul: SampulGenre, val waktu: Long)
    private val memori = ConcurrentHashMap<String, Entri>()
    private val permintaan = Semaphore(2)

    fun muat(context: Context, genre: List<String>) = flow {
        val prefs = context.applicationContext.getSharedPreferences("genre_covers", Context.MODE_PRIVATE)
        fun dariCache(nama: String): Entri? {
            val entri = memori[nama] ?: Entri(
                SampulGenre(prefs.getString("besar_$nama", null), prefs.getString("kecil_$nama", null)),
                prefs.getLong("waktu_$nama", 0L)
            )
            return entri.takeUnless { perluMuatUlangSampul(it.waktu, System.currentTimeMillis()) }
                ?.also { memori[nama] = it }
        }
        val segar = genre.mapNotNull { nama -> dariCache(nama)?.let { nama to it.sampul } }.toMap()
        emit(segar)
        val kurang = genre.filterNot(segar::containsKey)
        if (kurang.isNotEmpty()) {
            val baru = coroutineScope {
                kurang.map { nama ->
                    async {
                        permintaan.withPermit {
                            dariCache(nama)?.let { return@withPermit nama to it.sampul }
                            val lagu = YouTubeMusicApi.cariLagu(nama).getOrNull().orEmpty()
                            val besar = lagu.getOrNull(0)?.thumbnailUrl?.takeIf(String::isNotBlank)
                            val kecil = lagu.getOrNull(1)?.thumbnailUrl?.takeIf(String::isNotBlank) ?: besar
                            if (besar == null && kecil == null) return@withPermit null
                            val entri = Entri(SampulGenre(besar, kecil), System.currentTimeMillis())
                            memori[nama] = entri
                            prefs.edit().putString("besar_$nama", besar).putString("kecil_$nama", kecil)
                                .putLong("waktu_$nama", entri.waktu).apply()
                            nama to entri.sampul
                        }
                    }
                }.awaitAll().filterNotNull().toMap()
            }
            emit(segar + baru)
        }
    }.flowOn(Dispatchers.IO)
}
