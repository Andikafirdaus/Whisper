package com.example.whisper.teman

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaPresenceTest {
    @Test fun tidakDiputar() {
        assertNull(putuskanLaguDibagikan(false, true, "Judul", "Artis"))
    }

    @Test fun saklarMati() {
        assertNull(putuskanLaguDibagikan(true, false, "Judul", "Artis"))
    }

    @Test fun judulKosong() {
        assertNull(putuskanLaguDibagikan(true, true, "  ", "Artis"))
        assertNull(putuskanLaguDibagikan(true, true, null, "Artis"))
    }

    @Test fun potongKeduaNilai() {
        val judul = "j".repeat(100)
        val artis = "a".repeat(100)
        assertEquals(judul to artis, putuskanLaguDibagikan(true, true, "$judul j", "$artis a"))
    }

    @Test fun trimKeduaNilai() {
        assertEquals("Judul" to "Artis", putuskanLaguDibagikan(true, true, "  Judul ", " Artis  "))
        val judul = "j".repeat(99)
        assertEquals(judul to "Artis", putuskanLaguDibagikan(true, true, "$judul j", "Artis"))
    }

    @Test fun artisKosong() {
        assertEquals("Judul" to "", putuskanLaguDibagikan(true, true, "Judul", "  "))
        assertEquals("Mendengarkan: Judul", teksStatusTeman(true, "Judul", " "))
    }

    @Test fun offlineMengabaikanLagu() {
        assertEquals("Offline", teksStatusTeman(false, "Judul", "Artis"))
    }

    @Test fun onlineTanpaJudul() {
        assertEquals("Online", teksStatusTeman(true, null, null))
        assertEquals("Online", teksStatusTeman(true, " ", "Artis"))
    }

    @Test fun mendengarkanDenganArtis() {
        assertEquals("Mendengarkan: Judul – Artis", teksStatusTeman(true, " Judul ", " Artis "))
    }

    @Test fun logoutKeluarJikaAdaRuangTanpaMembedakanPeran() {
        assertTrue(perluKeluarRuangSaatLogout("ruang"))
    }

    @Test fun logoutTidakKeluarJikaTidakAdaRuang() {
        assertFalse(perluKeluarRuangSaatLogout(null))
        assertFalse(perluKeluarRuangSaatLogout(" "))
    }

    @Test fun kombinasiLayarDanPemutaran() {
        assertFalse(sebaiknyaOnline(false, false))
        assertTrue(sebaiknyaOnline(true, false))
        assertTrue(sebaiknyaOnline(false, true))
        assertTrue(sebaiknyaOnline(true, true))
    }
}
