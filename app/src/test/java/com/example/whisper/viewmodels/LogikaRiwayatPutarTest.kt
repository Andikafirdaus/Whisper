package com.example.whisper.viewmodels

import org.junit.Assert.assertEquals
import org.junit.Test

class LogikaRiwayatPutarTest {
    private val awal = SampelRiwayatPutar().tick("a", 0L, true, 250L).tick("a", 250L, true, 250L)

    @Test fun putarNormal() {
        assertEquals(500L, awal.tick("a", 500L, true, 250L).waktuDengarMs)
    }

    @Test fun seekMajuBesarTidakDihitung() {
        val sesudahSeek = awal.tick("a", 120_000L, true, 250L)
        assertEquals(250L, sesudahSeek.waktuDengarMs)
        assertEquals(500L, sesudahSeek.tick("a", 120_250L, true, 250L).waktuDengarMs)
    }

    @Test fun seekMundurTidakDihitung() {
        assertEquals(250L, awal.tick("a", 100L, true, 250L).waktuDengarMs)
    }

    @Test fun jedaTidakMenambahWaktu() {
        val jeda = awal.tick("a", 400L, false, 250L)
        assertEquals(250L, jeda.waktuDengarMs)
        assertEquals(250L, jeda.tick("a", 550L, true, 250L).waktuDengarMs)
    }

    @Test fun tepatBatasToleransiDihitung() {
        assertEquals(600L, awal.tick("a", 600L, true, 250L).waktuDengarMs)
    }

    @Test fun lewatBatasToleransiTidakDihitung() {
        assertEquals(250L, awal.tick("a", 601L, true, 250L).waktuDengarMs)
    }

    @Test fun gantiLaguMeresetAkumulasi() {
        val laguBaru = awal.tick("b", 500L, true, 250L)
        assertEquals(0L, laguBaru.waktuDengarMs)
        assertEquals(250L, laguBaru.tick("b", 750L, true, 250L).waktuDengarMs)
    }
}
