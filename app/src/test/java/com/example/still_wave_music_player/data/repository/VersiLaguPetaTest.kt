package com.example.still_wave_music_player.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VersiLaguPetaTest {
    private class PenyimpananMemori : PenyimpananVersiLagu {
        val data = mutableMapOf<String, String>()
        override fun baca() = data.toMap()
        override fun simpan(videoId: String, nilai: String) { data[videoId] = nilai }
    }

    private val penyimpanan = PenyimpananMemori()
    private var sekarang = 1_000L
    private var bareng = false
    private val minggu = 7L * 24 * 60 * 60 * 1000
    private val lagu = KandidatVersiLagu("baru", "Run", "Joji", 210_000L)
    private fun buka() = VersiLaguPeta(penyimpanan, { bareng }, { sekarang })

    @Test fun gantiPermanenDanTerbacaUlang() {
        buka().simpanHasil("lama", lagu)
        sekarang += minggu * 2
        assertEquals(StatusVersiLagu.Ganti("baru", 210_000L), buka().status("lama"))
    }

    @Test fun samaPermanenDanTidakDitimpa() {
        val peta = buka()
        peta.simpanHasil("lama", lagu.copy(videoId = "lama"))
        sekarang += minggu * 2
        peta.simpanHasil("lama", lagu)
        assertEquals(StatusVersiLagu.Sama, buka().status("lama"))
        assertEquals("lama", peta.idEfektif("lama"))
    }

    @Test fun tidakAdaKedaluwarsaTepatTujuhHari() {
        val peta = buka()
        peta.simpanHasil("lama", null)
        sekarang += minggu - 1L
        assertEquals(StatusVersiLagu.TidakAda(sekarang + 1L), buka().status("lama"))
        sekarang++
        assertNull(peta.status("lama"))
        peta.simpanHasil("lama", lagu)
        assertEquals("baru", buka().idEfektif("lama"))
    }

    @Test fun membacaIdDanDurasiEfektif() {
        val peta = buka()
        peta.simpanHasil("lama", lagu)
        assertEquals("baru", peta.idEfektif("lama"))
        assertEquals(210_000L, peta.durasiEfektifMs("lama", 230_000L))
        assertEquals(230_000L, peta.durasiEfektifMs("asing", 230_000L))
    }

    @Test fun barengMemakaiIdDanDurasiAsli() {
        val peta = buka()
        peta.simpanHasil("lama", lagu)
        bareng = true
        peta.simpanHasil("lain", lagu)
        assertEquals("lama", peta.idEfektif("lama"))
        assertEquals(230_000L, peta.durasiEfektifMs("lama", 230_000L))
        assertNull(peta.status("lain"))
        bareng = false
        assertEquals("baru", peta.idEfektif("lama"))
    }
}
