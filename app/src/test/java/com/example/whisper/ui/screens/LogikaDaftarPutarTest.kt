package com.example.whisper.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class LogikaDaftarPutarTest {
    @Test fun kosongTidakMenampilkanDurasi() {
        assertEquals("0 lagu", ringkasanDaftarPutar(0, 120_000))
    }

    @Test fun satuLaguEmpatMenit() {
        assertEquals("1 lagu • 4 menit", ringkasanDaftarPutar(1, 240_000))
    }

    @Test fun banyakLaguDiBawahSatuJam() {
        assertEquals("12 lagu • 48 menit", ringkasanDaftarPutar(12, 2_880_000))
    }

    @Test fun durasiDenganJamDanMenit() {
        assertEquals("30 lagu • 1 jam 5 menit", ringkasanDaftarPutar(30, 3_900_000))
    }

    @Test fun durasiDiBawahSemenit() {
        assertEquals("1 lagu • kurang dari 1 menit", ringkasanDaftarPutar(1, 59_999))
    }

    @Test fun durasiNol() {
        assertEquals("2 lagu • kurang dari 1 menit", ringkasanDaftarPutar(2, 0))
    }

    @Test fun durasiTepatSemenit() {
        assertEquals("1 lagu • 1 menit", ringkasanDaftarPutar(1, 60_000))
    }
}
