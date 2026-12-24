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

private val penandaJudulTidakResmi = Regex(
    "(?:^| )(?:lyric|lyrics|lirik|audio|official audio|visualizer|visualiser|karaoke|cover|" +
        "reaction|slowed|sped up|nightcore|instrumental|8d|bass boosted|reverb|fan made|" +
        "fanmade|unofficial|bootleg|tutorial|lesson|ringtone)(?: |$)"
)
private val penandaKanalTidakResmi = Regex("(?:^| )(?:fan|fans|lyrics|lirik|cover|tribute|archive)(?: |$)")
private val akhiranKanalResmi = listOf("vevo", "official", "channel", "music", "tv")

internal fun adalahVideoResmi(
    namaArtis: String,
    judul: String,
    pengunggah: String?,
    jenisVideoMusik: String?
): Boolean {
    val nama = normalisasiNamaArtis(namaArtis).replace(" ", "")
    if (nama.isEmpty() || penandaJudulTidakResmi.containsMatchIn(normalisasiNamaArtis(judul))) return false
    if (jenisVideoMusik == "MUSIC_VIDEO_TYPE_ATV") return false
    if (jenisVideoMusik == "MUSIC_VIDEO_TYPE_OMV") return true

    val kanal = normalisasiNamaArtis(pengunggah.orEmpty())
    if (penandaKanalTidakResmi.containsMatchIn(kanal)) return false
    var namaKanal = kanal.replace(" ", "")
    while (namaKanal != nama) {
        val akhiran = akhiranKanalResmi.firstOrNull { namaKanal.endsWith(it) } ?: return false
        namaKanal = namaKanal.removeSuffix(akhiran)
    }
    return true
}

internal fun gabungTanpaDuplikat(daftar: List<Song>): List<Song> =
    daftar.distinctBy { it.videoId ?: it.id }
