package com.example.whisper.teman

import com.example.whisper.akun.KodeTeman

enum class HasilTambahTeman {
    KodeTidakValid,
    KodeSendiri,
    KodeTidakDitemukan,
    SudahBerteman,
    SudahMengirim,
    TerimaSaja,
    KirimPermintaan
}

/**
 * Logika murni untuk menentukan tindakan saat pengguna mencoba menambah teman lewat kode.
 */
fun putuskanTambahTeman(
    kodeInput: String,
    kodeSendiri: String,
    uidSaya: String,
    uidPemilik: String?,
    sudahBerteman: Boolean,
    adaPermintaanDariDia: Boolean,
    sudahMengirimKeDia: Boolean
): HasilTambahTeman {
    val kodeNormal = KodeTeman.normalisasi(kodeInput)
    if (!KodeTeman.adalahValid(kodeNormal)) return HasilTambahTeman.KodeTidakValid

    val kodeSendiriNormal = KodeTeman.normalisasi(kodeSendiri)
    if (kodeNormal == kodeSendiriNormal) return HasilTambahTeman.KodeSendiri

    if (uidPemilik.isNullOrBlank()) return HasilTambahTeman.KodeTidakDitemukan
    if (uidPemilik == uidSaya) return HasilTambahTeman.KodeSendiri
    if (sudahBerteman) return HasilTambahTeman.SudahBerteman
    if (adaPermintaanDariDia) return HasilTambahTeman.TerimaSaja
    if (sudahMengirimKeDia) return HasilTambahTeman.SudahMengirim
    return HasilTambahTeman.KirimPermintaan
}
