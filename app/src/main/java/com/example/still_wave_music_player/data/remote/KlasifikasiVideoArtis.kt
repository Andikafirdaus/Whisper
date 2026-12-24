package com.example.still_wave_music_player.data.remote

import com.example.still_wave_music_player.data.model.Song

internal enum class KelompokVideoArtis { KLIP, LIVE }

private val penandaLive = Regex("(?:^| )(?:live|konser|in concert|concert|tour)(?: |$)")
private val pemisahKata = Regex("""[^\p{L}\p{M}\p{N}]+""")

internal fun normalisasiNamaArtis(teks: String): String =
    teks.lowercase().replace(pemisahKata, " ").trim()

internal fun klasifikasiVideoArtis(judul: String): KelompokVideoArtis =
    if (penandaLive.containsMatchIn(normalisasiNamaArtis(judul))) {
        KelompokVideoArtis.LIVE
    } else {
        KelompokVideoArtis.KLIP
    }

internal fun cocokDenganArtis(namaArtis: String, judul: String, pengunggah: String?): Boolean {
    val nama = normalisasiNamaArtis(namaArtis)
    if (nama.isEmpty()) return false
    val frasa = " $nama "
    return " ${normalisasiNamaArtis(judul)} ".contains(frasa) ||
        " ${normalisasiNamaArtis(pengunggah.orEmpty())} ".contains(frasa)
}

internal fun gabungTanpaDuplikat(daftar: List<Song>): List<Song> =
    daftar.distinctBy { it.videoId ?: it.id }
