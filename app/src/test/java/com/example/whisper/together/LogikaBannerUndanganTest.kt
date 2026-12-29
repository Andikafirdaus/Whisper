package com.example.whisper.together

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaBannerUndanganTest {
    private fun undangan(uid: String, waktu: Long) = UndanganMasuk(uid, "Teman", null, "ABCDEFGH", waktu)

    @Test fun undanganBaruKosongDanDuplikat() {
        val lama = undangan("a", 1)
        assertEquals(emptyList<UndanganMasuk>(), undanganBaru(listOf(lama), listOf(lama)))
        assertEquals(emptyList<UndanganMasuk>(), undanganBaru(emptyList(), emptyList()))
    }

    @Test fun undanganBaruTerbaruDulu() {
        val hasil = undanganBaru(emptyList(), listOf(undangan("a", 1), undangan("b", 3), undangan("c", 2)))
        assertEquals(listOf("b", "c", "a"), hasil.map { it.uidPengirim })
    }

    @Test fun perluTampilkanBannerMemenuhiSemuaSyarat() {
        assertTrue(perluTampilkanBanner(true, false, false, true, false))
        assertFalse(perluTampilkanBanner(false, false, false, true, false))
        assertFalse(perluTampilkanBanner(true, true, false, true, false))
        assertFalse(perluTampilkanBanner(true, false, true, true, false))
        assertFalse(perluTampilkanBanner(true, false, false, false, false))
        assertFalse(perluTampilkanBanner(true, false, false, true, true))
    }

    @Test fun adaUndanganBelumDijawab() {
        assertFalse(adaUndanganBelumDijawab(emptyList()))
        assertTrue(adaUndanganBelumDijawab(listOf(undangan("a", 1))))
    }
}
