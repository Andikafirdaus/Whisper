package com.example.still_wave_music_player.playback

/** Jendela 9 sampel sah terakhir, tanpa dependensi Android. */
class JedaMulaiEstimator(private val kompensasiBawaanMs: Long = DEFAULT_COMPENSATION_MS) {
    companion object {
        const val DEFAULT_COMPENSATION_MS = 360L
        private const val UKURAN_JENDELA = 9
    }

    private val jendela = ArrayDeque<Long>(UKURAN_JENDELA)

    val jumlah: Int get() = jendela.size

    /** Mengembalikan false agar pemanggil bisa mencatat sampel yang ditolak. */
    fun tambah(sampelMs: Long): Boolean {
        if (sampelMs !in 50L..1500L) return false
        if (jendela.size == UKURAN_JENDELA) jendela.removeFirst()
        jendela.addLast(sampelMs)
        return true
    }

    /** Untuk jumlah genap, rata-rata dua nilai tengah dibulatkan ke bawah (ms utuh). */
    fun median(): Long? {
        if (jumlah < 5) return null
        val urut = jendela.sorted()
        val tengah = jumlah / 2
        return if (jumlah % 2 == 0) (urut[tengah - 1] + urut[tengah]) / 2 else urut[tengah]
    }

    fun kompensasi(): Long = median()?.coerceIn(150L, 500L) ?: kompensasiBawaanMs

    fun snapshot(): List<Long> = jendela.toList()
}
