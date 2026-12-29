package com.example.whisper.ui.screens

import com.example.whisper.teman.StatusTeman
import com.example.whisper.teman.Teman
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaBersamaTest {
    @Test fun temanOnlineLebihDuluLaluNamaTanpaKapital() {
        val nama = listOf("Zara", "  ", "budi", "Ayu", "ana", "")
        val daftar = nama.mapIndexed { index, teks -> Teman(index.toString(), teks, null, 0L) }
        val online = listOf(0, 1, 3).associate { it.toString() to StatusTeman(online = true) }
        assertEquals(listOf("3", "0", "1", "4", "2", "5"), urutkanTeman(daftar, online).map { it.uid })
    }

    @Test fun daftarTemanKosong() {
        assertEquals(emptyList<Teman>(), urutkanTeman(emptyList(), emptyMap()))
    }

    @Test fun waktuUndanganPadaBatasMenitDanJam() {
        assertEquals("Baru saja", waktuUndangan(-1L))
        assertEquals("Baru saja", waktuUndangan(0L))
        assertEquals("Baru saja", waktuUndangan(59_999L))
        assertEquals("1 menit lalu", waktuUndangan(60_000L))
        assertEquals("59 menit lalu", waktuUndangan(3_599_999L))
        assertEquals("1 jam lalu", waktuUndangan(3_600_000L))
        assertEquals("2 jam lalu", waktuUndangan(7_200_000L))
    }

    @Test fun kodeValidSetelahTrimDanKapitalisasi() {
        assertTrue(bisaTambahTeman("  abcd2345\t"))
        assertFalse(bisaTambahTeman(""))
        assertFalse(bisaTambahTeman("ABCD234"))
        assertFalse(bisaTambahTeman("ABCD23456"))
        assertFalse(bisaTambahTeman("ABCD2340"))
        assertFalse(bisaTambahTeman("ABC 2345"))
    }

    @Test fun ringkasanAnggotaMemakaiNamaJikaTersedia() {
        assertEquals("Kamu", ringkasanAnggotaRuang(emptyList()))
        assertEquals("Kamu dan Ayu", ringkasanAnggotaRuang(listOf(" Ayu ")))
        assertEquals("Kamu dan 1 lainnya", ringkasanAnggotaRuang(listOf(" ")))
        assertEquals("Kamu dan 1 lainnya", ringkasanAnggotaRuang(listOf(null)))
        assertEquals("Kamu dan 2 lainnya", ringkasanAnggotaRuang(listOf("Ayu", "Budi")))
    }
}
