package com.example.whisper.teman

internal fun putuskanLaguDibagikan(
    sedangDiputar: Boolean,
    saklarAktif: Boolean,
    judul: String?,
    artis: String?
): Pair<String, String>? {
    if (!sedangDiputar || !saklarAktif) return null
    val judulBersih = judul.orEmpty().trim().take(100).trimEnd()
    if (judulBersih.isEmpty()) return null
    return judulBersih to artis.orEmpty().trim().take(100).trimEnd()
}

internal fun teksStatusTeman(online: Boolean, laguJudul: String?, laguArtis: String?): String {
    if (!online) return "Offline"
    val judul = laguJudul.orEmpty().trim()
    if (judul.isEmpty()) return "Online"
    val artis = laguArtis.orEmpty().trim()
    return if (artis.isEmpty()) "Mendengarkan: $judul" else "Mendengarkan: $judul – $artis"
}

internal fun sebaiknyaOnline(layarDepan: Boolean, sedangDiputar: Boolean): Boolean =
    layarDepan || sedangDiputar

internal fun perluKeluarRuangSaatLogout(kodeRuang: String?): Boolean = !kodeRuang.isNullOrBlank()

data class StatusTeman(val online: Boolean = false, val judul: String? = null, val artis: String? = null)

// Nilai wire nonkosong untuk metadata sumber yang tidak memiliki artis.
internal const val ARTIS_TIDAK_DIKETAHUI = "–"
internal const val PATH_STATUS = "status"
internal const val PATH_KONEKSI = ".info/connected"
