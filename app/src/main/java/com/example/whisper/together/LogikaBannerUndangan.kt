package com.example.whisper.together

internal data class KunciUndangan(val pengirim: String, val waktu: Long)

internal fun UndanganMasuk.kunci(): KunciUndangan = KunciUndangan(uidPengirim, waktu)

internal fun undanganBaru(
    sebelumnya: List<UndanganMasuk>, sekarang: List<UndanganMasuk>
): List<UndanganMasuk> {
    val kunciSebelumnya = sebelumnya.mapTo(mutableSetOf()) { it.kunci() }
    return sekarang.filterNot { it.kunci() in kunciSebelumnya }
        .distinctBy { it.kunci() }.sortedByDescending { it.waktu }
}

internal fun perluTampilkanBanner(
    undanganBaru: Boolean,
    sedangDiBersama: Boolean,
    sedangDiRuang: Boolean,
    sudahLogin: Boolean,
    sudahDitampilkan: Boolean
): Boolean = undanganBaru && !sedangDiBersama && !sedangDiRuang && sudahLogin && !sudahDitampilkan

internal fun adaUndanganBelumDijawab(daftar: List<UndanganMasuk>): Boolean = daftar.isNotEmpty()
