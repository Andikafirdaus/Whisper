package com.example.whisper.ui.screens

import com.example.whisper.data.local.Playlist
import com.example.whisper.data.model.Song
import java.util.Locale

internal enum class TabPustaka(val label: String) {
    DI_HP("Di HP"), FAVORIT("Favorit"), DAFTAR_PUTAR("Daftar putar"), RIWAYAT("Riwayat")
}

internal enum class UrutanLagu(val label: String) {
    TERBARU("Terbaru"), A_Z("A–Z"), ARTIS("Artis")
}

internal enum class UrutanDaftarPutar(val label: String) {
    TERBARU("Terbaru"), A_Z("A–Z"), JUMLAH_LAGU("Jumlah lagu")
}

internal fun urutkanLagu(daftar: List<Song>, urutan: UrutanLagu): List<Song> = when (urutan) {
    UrutanLagu.TERBARU -> daftar
    UrutanLagu.A_Z -> daftar.sortedBy { it.title.trim().lowercase(Locale.ROOT) }
    UrutanLagu.ARTIS -> daftar.sortedWith(compareBy(
        { it.artist.trim().lowercase(Locale.ROOT) }, { it.title.trim().lowercase(Locale.ROOT) }
    ))
}

internal fun urutkanDaftarPutar(
    daftar: List<Playlist>, urutan: UrutanDaftarPutar, jumlahLagu: Map<Long, Int> = emptyMap()
): List<Playlist> = when (urutan) {
    UrutanDaftarPutar.TERBARU -> daftar.sortedByDescending { it.createdAt }
    UrutanDaftarPutar.A_Z -> daftar.sortedBy { it.name.trim().lowercase(Locale.ROOT) }
    UrutanDaftarPutar.JUMLAH_LAGU -> daftar.sortedByDescending { jumlahLagu[it.id] ?: 0 }
}

internal fun saringLagu(daftar: List<Song>, kata: String): List<Song> {
    val kueri = kata.trim()
    if (kueri.isEmpty()) return daftar
    return daftar.filter { it.title.contains(kueri, ignoreCase = true) || it.artist.contains(kueri, ignoreCase = true) }
}

internal fun saringDaftarPutar(daftar: List<Playlist>, kata: String): List<Playlist> {
    val kueri = kata.trim()
    if (kueri.isEmpty()) return daftar
    return daftar.filter { it.name.contains(kueri, ignoreCase = true) }
}

internal fun formatDurasiTotal(totalMs: Long): String {
    val menit = totalMs.coerceAtLeast(0) / 60_000
    val jam = menit / 60
    return if (jam > 0) "$jam jam ${menit % 60} menit" else "$menit menit"
}

internal fun formatDurasiLagu(ms: Long): String {
    val detik = ms.coerceAtLeast(0) / 1_000
    return "${detik / 60}:${(detik % 60).toString().padStart(2, '0')}"
}
