package com.example.whisper.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class LogikaDokTest {
    @Test fun gulirTurunMenciutDiAmbang() {
        assertEquals(HasilDok(true, 0f), keputusanDok(-30f, -10f, false, true))
    }

    @Test fun gulirNaikMembukaDiAmbang() {
        assertEquals(HasilDok(false, 0f), keputusanDok(30f, 10f, true, true))
    }

    @Test fun diBawahAmbangMempertahankanKeadaanDanAkumulasi() {
        assertEquals(HasilDok(false, -39f), keputusanDok(-20f, -19f, false, true))
        assertEquals(HasilDok(true, 39f), keputusanDok(20f, 19f, true, true))
    }

    @Test fun arahBerbalikMemulaiAkumulasiDariDeltaBaru() {
        assertEquals(HasilDok(false, 12f), keputusanDok(-39f, 12f, false, true))
        assertEquals(HasilDok(true, -12f), keputusanDok(39f, -12f, true, true))
    }

    @Test fun tanpaLaguTetapTerbukaDanTidakMenyimpanGulir() {
        assertEquals(HasilDok(false, 0f), keputusanDok(0f, -100f, false, false))
        assertEquals(HasilDok(false, 0f), keputusanDok(-35f, 0f, true, false))
    }

    @Test fun sudahMenciutDanGulirTurunTetapMenciut() {
        assertEquals(HasilDok(true, -100f), keputusanDok(0f, -100f, true, true))
    }

    @Test fun sudahTerbukaDanGulirNaikTetapTerbuka() {
        assertEquals(HasilDok(false, 100f), keputusanDok(0f, 100f, false, true))
    }

    @Test fun deltaNolTidakMengubahAkumulasi() {
        assertEquals(HasilDok(true, 20f), keputusanDok(20f, 0f, true, true))
    }
}
