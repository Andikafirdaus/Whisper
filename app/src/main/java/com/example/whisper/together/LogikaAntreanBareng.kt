package com.example.whisper.together

internal fun perluKirimAntrean(hashTerakhirBerhasil: Int?, hashSekarang: Int): Boolean =
    hashTerakhirBerhasil != hashSekarang

// null berarti permintaan tidak menghasilkan respons, misalnya karena exception.
internal fun tandaiHashAntrean(sukses: Boolean?): Boolean = sukses == true

internal fun indeksDalamAntreanBersama(indeksAsliYangDibagikan: List<Int>, indeksAktif: Int): Int? =
    indeksAsliYangDibagikan.indexOf(indeksAktif).takeIf { it >= 0 }

internal fun indeksTargetBareng(antrean: List<String>, videoId: String?, indeksKiriman: Int): Int {
    if (videoId.isNullOrBlank()) return indeksKiriman
    // Pertahankan kemunculan yang tepat jika ID yang sama ada beberapa kali.
    if (antrean.getOrNull(indeksKiriman) == videoId) return indeksKiriman
    return antrean.indexOf(videoId).takeIf { it >= 0 } ?: indeksKiriman
}
