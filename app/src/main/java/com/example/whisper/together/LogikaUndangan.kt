package com.example.whisper.together

internal enum class IzinAjak { Boleh, TemanOffline, SudahDiajak, SedangMemproses }

// Terkirim tetap terlihat meski teman offline atau ada operasi lain; setelah itu, operasi aktif
// mengunci tombol sebelum kondisi online dinilai.
internal fun putuskanBolehAjak(
    temanOnline: Boolean,
    sudahDiajak: Boolean,
    sedangMemproses: Boolean
): IzinAjak = when {
    sudahDiajak -> IzinAjak.SudahDiajak
    sedangMemproses -> IzinAjak.SedangMemproses
    !temanOnline -> IzinAjak.TemanOffline
    else -> IzinAjak.Boleh
}

internal const val UMUR_UNDANGAN_MS = 3_600_000L

internal fun undanganKedaluwarsa(
    waktuUndanganMs: Long,
    sekarangMs: Long,
    batasMs: Long = UMUR_UNDANGAN_MS
): Boolean = sekarangMs >= waktuUndanganMs && sekarangMs - waktuUndanganMs >= batasMs
