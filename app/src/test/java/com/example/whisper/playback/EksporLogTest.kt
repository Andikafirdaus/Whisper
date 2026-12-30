package com.example.whisper.playback

import java.io.IOException
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class EksporLogTest {
    @Test fun insertGagalTidakMenulisAtauMenghapus() {
        val hasil = simpanEksporLog<String>("ekspor.txt", { null }, { error("entri tidak ada") }, { error("entri tidak ada") })
        assertNull(hasil)
    }

    @Test fun streamTidakTersediaMenghapusEntriDanMengembalikanNull() {
        val dihapus = mutableListOf<Int>()
        val hasil = simpanEksporLog("ekspor.txt", { 1 }, { false }, { dihapus.add(it) })
        assertNull(hasil)
        assertEquals(listOf(1), dihapus)
    }

    @Test fun penulisanSelesaiMengembalikanNamaTanpaMenghapus() {
        val hasil = simpanEksporLog("ekspor.txt", { 1 }, { it == 1 }, { error("entri sukses tidak dihapus") })
        assertEquals("ekspor.txt", hasil)
    }

    @Test fun kegagalanPenulisanMenghapusEntriSebelumMeneruskanException() {
        val gagal = IOException()
        val dihapus = mutableListOf<Int>()
        val aktual = assertThrows(IOException::class.java) {
            simpanEksporLog("ekspor.txt", { 1 }, { throw gagal }, { dihapus.add(it) })
        }
        assertSame(gagal, aktual)
        assertEquals(listOf(1), dihapus)
    }

    @Test fun pembatalanMenghapusEntriTanpaMenelanPembatalan() {
        val batal = CancellationException()
        val dihapus = mutableListOf<Int>()
        val aktual = assertThrows(CancellationException::class.java) {
            simpanEksporLog("ekspor.txt", { 1 }, { throw batal }, { dihapus.add(it) })
        }
        assertSame(batal, aktual)
        assertEquals(listOf(1), dihapus)
    }
}
