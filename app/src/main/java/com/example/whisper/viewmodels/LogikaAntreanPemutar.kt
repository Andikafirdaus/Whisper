package com.example.whisper.viewmodels

import com.example.whisper.data.model.Song

internal fun indeksAktifAntrean(queue: List<Song>, mediaIndex: Int, mediaId: String?): Int =
    mediaIndex.takeIf { index ->
        !mediaId.isNullOrBlank() && queue.getOrNull(index)?.let { it.id == mediaId || it.videoId == mediaId } == true
    } ?: -1

internal fun bolehHapusAntrean(queue: List<Song>, indeksAktif: Int, index: Int, lagu: Song): Boolean =
    indeksAktif in queue.indices && index > indeksAktif && queue.getOrNull(index) == lagu

/** Posisi tujuan adalah indeks akhir, baik saat bergerak naik maupun turun. */
internal fun <T> urutanSetelahPindah(daftar: List<T>, dari: Int, ke: Int): List<T> {
    if (dari == ke || dari !in daftar.indices || ke !in daftar.indices) return daftar
    return daftar.toMutableList().apply { add(ke, removeAt(dari)) }
}

internal fun indeksAbsolutAntrean(aktif: Int, jumlah: Int, posisi: Int): Int? {
    if (aktif !in 0 until jumlah || posisi !in 0 until (jumlah - aktif - 1)) return null
    return aktif + 1 + posisi
}
