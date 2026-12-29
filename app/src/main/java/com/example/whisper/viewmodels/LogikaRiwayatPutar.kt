package com.example.whisper.viewmodels

private const val TOLERANSI_TICK_MS = 100L

internal data class SampelRiwayatPutar(
    val kunciLagu: String? = null,
    val posisiMs: Long? = null,
    val waktuDengarMs: Long = 0L
) {
    fun tick(kunci: String, posisiBaruMs: Long, sedangBermain: Boolean, intervalMs: Long): SampelRiwayatPutar {
        val sebelumnya = if (kunciLagu == kunci) this else SampelRiwayatPutar(kunci)
        val selisih = sebelumnya.posisiMs?.let { posisiBaruMs - it } ?: 0L
        val tambahan = if (sedangBermain && selisih in 1L..(intervalMs + TOLERANSI_TICK_MS)) selisih else 0L
        return sebelumnya.copy(
            posisiMs = posisiBaruMs.takeIf { sedangBermain },
            waktuDengarMs = sebelumnya.waktuDengarMs + tambahan
        )
    }
}
