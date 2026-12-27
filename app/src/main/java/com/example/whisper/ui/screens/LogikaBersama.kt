package com.example.whisper.ui.screens

import com.example.whisper.akun.KodeTeman
import com.example.whisper.teman.StatusTeman
import com.example.whisper.teman.Teman
import java.util.Locale

internal fun urutkanTeman(daftar: List<Teman>, status: Map<String, StatusTeman>): List<Teman> =
    daftar.sortedWith(compareBy<Teman>(
        { status[it.uid]?.online != true },
        { it.nama.isBlank() },
        { it.nama.trim().lowercase(Locale.ROOT) }
    ))

internal fun waktuUndangan(selisihMs: Long): String {
    val menit = selisihMs / 60_000L
    return when {
        menit < 1 -> "Baru saja"
        menit < 60 -> "$menit menit lalu"
        else -> "${menit / 60} jam lalu"
    }
}

internal fun bisaTambahTeman(kode: String): Boolean =
    KodeTeman.adalahValid(kode.trim().uppercase(Locale.ROOT))

internal fun ringkasanAnggotaRuang(anggotaLain: List<String?>): String = when (anggotaLain.size) {
    0 -> "Kamu"
    1 -> "Kamu dan ${anggotaLain.first()?.trim().orEmpty().ifBlank { "1 lainnya" }}"
    else -> "Kamu dan ${anggotaLain.size} lainnya"
}
