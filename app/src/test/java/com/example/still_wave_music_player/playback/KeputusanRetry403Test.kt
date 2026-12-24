package com.example.still_wave_music_player.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class KeputusanRetry403Test {
    private val sekarang = 300_000L

    @Test fun percobaanNolTetapRetryBiasa() {
        assertEquals(AksiRetry403.RETRY_BIASA, putuskanRetry403(0, Long.MAX_VALUE, sekarang, sekarang))
    }

    @Test fun percobaanSatuUrlBaruBelumPernahSegarkan() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(1, 50_000, null, sekarang))
    }

    @Test fun urlLebihTuaDari120Detik() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(1, 120_001, null, sekarang))
    }

    @Test fun segarkan30DetikLaluMasihCooldown() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(1, 50_000, sekarang - 30_000, sekarang))
    }

    @Test fun segarkan60DetikLaluBolehSegarkanLagi() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(1, 50_000, sekarang - 60_000, sekarang))
    }

    @Test fun percobaanDuaDiLuarCooldown() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(2, 50_000, sekarang - 60_001, sekarang))
    }

    @Test fun keduaBatasInklusif() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(1, 120_000, sekarang - 60_000, sekarang))
    }

    @Test fun terakhirSegarkanNullTidakMembatasiPercobaanDua() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(2, 0, null, sekarang))
    }
}
