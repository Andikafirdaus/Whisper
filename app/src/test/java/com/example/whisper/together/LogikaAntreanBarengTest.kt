package com.example.whisper.together

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaAntreanBarengTest {
    @Test fun responsSuksesMenandaiHash() {
        assertTrue(tandaiHashAntrean(true))
    }

    @Test fun responsHttpGagalTidakMenandaiHash() {
        assertFalse(tandaiHashAntrean(false))
    }

    @Test fun exceptionTanpaResponsTidakMenandaiHash() {
        assertFalse(tandaiHashAntrean(null))
    }

    @Test fun antreanKosongDikirimLagiJikaBelumDiterima() {
        val sebelumnya = listOf("a").hashCode()
        val kosong = emptyList<String>().hashCode()
        assertTrue(perluKirimAntrean(sebelumnya, kosong))
        val setelahGagal = if (tandaiHashAntrean(false)) kosong else sebelumnya
        assertTrue(perluKirimAntrean(setelahGagal, kosong))
        assertFalse(perluKirimAntrean(kosong, kosong))
    }

    @Test fun tanpaLaguLokalIndeksTetap() {
        assertEquals(1, indeksDalamAntreanBersama(listOf(0, 1, 2), 1))
    }

    @Test fun laguLokalSebelumAktifMenggeserIndeks() {
        assertEquals(0, indeksDalamAntreanBersama(listOf(1, 2), 1))
    }

    @Test fun laguLokalSesudahAktifTidakMenggeserIndeks() {
        assertEquals(1, indeksDalamAntreanBersama(listOf(0, 1), 1))
    }

    @Test fun laguAktifLokalTidakMemilikiIndeksBersama() {
        assertNull(indeksDalamAntreanBersama(listOf(0, 2), 1))
    }

    @Test fun semuaLaguLokalMenghasilkanAntreanBersamaKosong() {
        assertNull(indeksDalamAntreanBersama(emptyList(), 1))
    }

    @Test fun penerimaMengutamakanIdYangDitemukan() {
        assertEquals(2, indeksTargetBareng(listOf("a", "b", "c"), "c", 0))
    }

    @Test fun penerimaPakaiIndeksJikaIdTidakDitemukan() {
        assertEquals(1, indeksTargetBareng(listOf("a", "b"), "c", 1))
    }

    @Test fun penerimaPakaiIndeksJikaIdTidakDikirim() {
        assertEquals(1, indeksTargetBareng(listOf("a", "b"), null, 1))
        assertEquals(1, indeksTargetBareng(listOf("a", "b"), "", 1))
    }

    @Test fun penerimaPertahankanKemunculanJikaIdBerulang() {
        assertEquals(2, indeksTargetBareng(listOf("a", "b", "a"), "a", 2))
    }

    @Test fun hashSamaTidakMengirimAntrean() {
        val hash = listOf("a", "b").hashCode()
        assertFalse(perluKirimAntrean(hash, hash))
    }
}
