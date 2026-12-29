package com.example.whisper.playback

/** Mengembalikan nama hanya setelah penulisan selesai, termasuk penutupan stream. */
internal inline fun <T : Any> simpanEksporLog(
    nama: String,
    buat: () -> T?,
    tulis: (T) -> Boolean,
    hapus: (T) -> Unit
): String? {
    val entri = buat() ?: return null
    var selesai = false
    try {
        selesai = tulis(entri)
        return if (selesai) nama else null
    } finally {
        if (!selesai) hapus(entri)
    }
}
