package com.example.still_wave_music_player.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JedaMulaiEstimatorTest {
    @Test
    fun kurangDariLimaMemakaiKompensasiBawaan() {
        val estimator = JedaMulaiEstimator()
        assertNull(estimator.median())
        assertEquals(360L, estimator.kompensasi())
        listOf(200L, 230L, 240L, 290L).forEach { estimator.tambah(it) }
        assertNull(estimator.median())
        assertEquals(360L, estimator.kompensasi())
    }

    @Test
    fun tepatLimaPakaiMedianGanjil() {
        val estimator = estimatorDengan(410L, 210L, 320L, 400L, 230L)
        assertEquals(320L, estimator.median())
        assertEquals(320L, estimator.kompensasi())
    }

    @Test
    fun medianGenapMerataRatankanDuaNilaiTengahDalamMsUtuh() {
        val estimator = estimatorDengan(400L, 210L, 321L, 500L, 200L, 300L)
        assertEquals(310L, estimator.median())
        assertEquals(310L, estimator.kompensasi())
    }

    @Test
    fun sampelKesepuluhMenggeserSampelPertama() {
        val estimator = JedaMulaiEstimator()
        (100L..180L step 10).forEach { estimator.tambah(it) }
        assertEquals(140L, estimator.median())
        estimator.tambah(190L)
        assertEquals(9, estimator.jumlah)
        assertEquals((110L..190L step 10).toList(), estimator.snapshot())
        assertEquals(150L, estimator.median())
    }

    @Test
    fun sampelDiLuarBatasDitolakTanpaMenggeserJendela() {
        val estimator = JedaMulaiEstimator()
        assertTrue(estimator.tambah(50L))
        (100L..700L step 100).forEach { estimator.tambah(it) }
        assertTrue(estimator.tambah(1500L))
        val sebelum = estimator.snapshot()
        assertFalse(estimator.tambah(49L))
        assertFalse(estimator.tambah(1501L))
        assertEquals(sebelum, estimator.snapshot())
        assertEquals(9, estimator.jumlah)
    }

    @Test
    fun kompensasiDibatasiMinimal150Ms() {
        val estimator = estimatorDengan(50L, 70L, 100L, 110L, 120L)
        assertEquals(100L, estimator.median())
        assertEquals(150L, estimator.kompensasi())
    }

    @Test
    fun kompensasiDibatasiMaksimal500Ms() {
        val estimator = estimatorDengan(530L, 600L, 650L, 900L, 1500L)
        assertEquals(650L, estimator.median())
        assertEquals(500L, estimator.kompensasi())
    }

    private fun estimatorDengan(vararg sampel: Long): JedaMulaiEstimator =
        JedaMulaiEstimator().apply { sampel.forEach { tambah(it) } }
}
