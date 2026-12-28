package com.example.whisper.viewmodels

import com.example.whisper.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaAntreanPemutarTest {
    private val a = Song("a", "A", "Artis")
    private val b = Song("yt_b", "B", "Artis", videoId = "b")
    private val c = Song("c", "C", "Artis")

    @Test
    fun pindahKeAtasMemakaiIndeksAbsolutDanMenjagaBagianAktif() {
        val daftar = listOf("sebelum", "aktif", "A", "B", "C")
        val dari = requireNotNull(indeksAbsolutAntrean(1, daftar.size, 2))
        val ke = requireNotNull(indeksAbsolutAntrean(1, daftar.size, 0))
        assertEquals(4, dari)
        assertEquals(2, ke)
        assertEquals(listOf("sebelum", "aktif", "C", "A", "B"), urutanSetelahPindah(daftar, dari, ke))
    }

    @Test
    fun pindahKeBawahMemakaiIndeksTujuanAkhir() {
        val daftar = listOf("aktif", "A", "B", "C")
        val dari = requireNotNull(indeksAbsolutAntrean(0, daftar.size, 0))
        val ke = requireNotNull(indeksAbsolutAntrean(0, daftar.size, 2))
        assertEquals(1, dari)
        assertEquals(3, ke)
        assertEquals(listOf("aktif", "B", "C", "A"), urutanSetelahPindah(daftar, dari, ke))
        assertEquals(listOf("aktif", "A", "B", "C"), daftar)
    }

    @Test
    fun posisiSamaTidakMengubahUrutan() {
        val daftar = listOf(a, b, c)
        val posisi = requireNotNull(indeksAbsolutAntrean(0, daftar.size, 1))
        assertEquals(daftar, urutanSetelahPindah(daftar, posisi, posisi))
    }

    @Test
    fun batasAwalDanAkhirHanyaMengizinkanLaguBerikutnya() {
        assertEquals(null, indeksAbsolutAntrean(1, 4, -1))
        assertEquals(2, indeksAbsolutAntrean(1, 4, 0))
        assertEquals(3, indeksAbsolutAntrean(1, 4, 1))
        assertEquals(null, indeksAbsolutAntrean(1, 4, 2))
        assertEquals(null, indeksAbsolutAntrean(3, 4, 0))
        assertEquals(null, indeksAbsolutAntrean(-1, 4, 0))
        val daftar = listOf(a, b, c)
        assertEquals(daftar, urutanSetelahPindah(daftar, -1, 1))
        assertEquals(daftar, urutanSetelahPindah(daftar, 1, daftar.size))
    }

    @Test
    fun indeksMediaMembedakanLaguDuplikat() {
        assertEquals(2, indeksAktifAntrean(listOf(a, b, a), 2, "a"))
    }

    @Test
    fun indeksMediaMengenaliIdVideo() {
        assertEquals(1, indeksAktifAntrean(listOf(a, b), 1, "b"))
    }

    @Test
    fun indeksMediaTidakMenebakSaatTimelineTidakCocok() {
        val queue = listOf(a, b)
        assertEquals(-1, indeksAktifAntrean(queue, 0, "b"))
        assertEquals(-1, indeksAktifAntrean(queue, 2, "b"))
        assertEquals(-1, indeksAktifAntrean(queue, 1, null))
    }

    @Test
    fun geserBeruntunMemakaiIndeksTerbaru() {
        assertTrue(bolehHapusAntrean(listOf(a, b, c), 0, 1, b))
        val tersisa = listOf(a, c)
        assertFalse(bolehHapusAntrean(tersisa, 0, 1, b))
        assertFalse(bolehHapusAntrean(tersisa, 0, 2, c))
        assertTrue(bolehHapusAntrean(tersisa, 0, 1, c))
    }

    @Test
    fun geserTidakBolehMenghapusLaguAktifAtauSebelumnya() {
        val queue = listOf(a, b, c)
        assertFalse(bolehHapusAntrean(queue, 1, 1, b))
        assertFalse(bolehHapusAntrean(queue, 1, 0, a))
        assertFalse(bolehHapusAntrean(queue, -1, 2, c))
    }
}
