package com.example.whisper.ui.screens

internal fun ringkasanDaftarPutar(jumlahLagu: Int, totalMs: Long): String {
    if (jumlahLagu <= 0) return "0 lagu"
    val durasi = if (totalMs < 60_000L) "kurang dari 1 menit" else formatDurasiTotal(totalMs)
    return "$jumlahLagu lagu • $durasi"
}
