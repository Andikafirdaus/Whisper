package com.example.still_wave_music_player.data.repository

import com.example.still_wave_music_player.data.model.JenisLagu
import java.util.Locale
import kotlin.math.abs

internal fun jenisPerluDipetakan(jenis: JenisLagu): Boolean = jenis == JenisLagu.TAK_DIKETAHUI

internal data class KandidatVersiLagu(
    val videoId: String,
    val judul: String,
    val artis: String,
    val durasiMs: Long
)

internal object PencocokVersiLagu {
    private val kurung = Regex("""\([^()]*\)|\[[^\[\]]*\]""")
    private val pemisah = Regex("""[^\p{L}\p{M}\p{N}]+""")
    private val label = Regex("""\b(?:official|music video|video|lyrics?|audio)\b""")
    private val varian = Regex("""\b(?:live|remix|cover|acoustic|instrumental|karaoke|sped up|slowed)\b""")
    private val spasi = Regex(" +")

    private fun kata(teks: String) = pemisah.replace(teks.lowercase(Locale.ROOT), " ").trim()

    internal fun judulBersih(teks: String): String {
        var judul = teks
        while (kurung.containsMatchIn(judul)) judul = kurung.replace(judul, " ")
        return spasi.replace(label.replace(kata(judul), " "), " ").trim()
    }

    fun pilih(
        judulLama: String,
        artisLama: String,
        durasiLamaMs: Long,
        kandidat: List<KandidatVersiLagu>
    ): KandidatVersiLagu? {
        val judul = judulBersih(judulLama)
        if (judul.isEmpty()) return null
        val artis = kata(artisLama)
        // Perbaiki varian sebelum menghapus kurung: "(Live)" tetap terdeteksi.
        val varianLama = varian.findAll(kata(judulLama)).map { it.value }.toSet()
        var terbaik: KandidatVersiLagu? = null
        var skorTerbaik = 3
        for (item in kandidat) {
            if (item.videoId.isBlank() || varian.findAll(kata(item.judul)).any { it.value !in varianLama }) continue
            val judulBaru = judulBersih(item.judul)
            if (judulBaru.isEmpty()) continue
            val artisBaru = kata(item.artis)
            val selisih = if (durasiLamaMs > 0 && item.durasiMs > 0) abs(durasiLamaMs - item.durasiMs) else null
            if (selisih != null && selisih > 90_000L) continue
            val skorJudul = when {
                judul == judulBaru -> 3
                judul.contains(judulBaru) || judulBaru.contains(judul) -> 1
                else -> 0
            }
            val skorArtis = when {
                artis.isEmpty() || artisBaru.isEmpty() -> 1
                artis == artisBaru -> 2
                else -> 0
            }
            val skorDurasi = when {
                selisih == null -> 0
                selisih <= 3_000L -> 2
                selisih <= 15_000L -> 1
                else -> 0
            }
            val skor = skorJudul + skorArtis + skorDurasi
            if (skor > skorTerbaik) {
                terbaik = item
                skorTerbaik = skor
            }
        }
        return terbaik
    }
}
