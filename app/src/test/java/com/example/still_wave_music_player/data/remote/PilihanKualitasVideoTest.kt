package com.example.still_wave_music_player.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class PilihanKualitasVideoTest {
    @Test
    fun nilaiNullMemakaiBawaan() = assertEquals(360, normalisasiTinggiVideo(null))

    @Test
    fun nilaiNolMemakaiBawaan() = assertEquals(360, normalisasiTinggiVideo(0))

    @Test
    fun nilai360Tetap360() = assertEquals(360, normalisasiTinggiVideo(360))

    @Test
    fun nilai999MemakaiBawaan() = assertEquals(360, normalisasiTinggiVideo(999))

    @Test
    fun nilaiNegatifMemakaiBawaan() = assertEquals(360, normalisasiTinggiVideo(-1))

    @Test
    fun semuaPilihanLolosUtuh() {
        DAFTAR_TINGGI_VIDEO.forEach { assertEquals(it, normalisasiTinggiVideo(it)) }
    }

    @Test
    fun labelMemakaiSatuanP() = assertEquals("720p", labelKualitas(720))

    @Test
    fun labelAktualSamaTidakMenambahKeterangan() =
        assertEquals("360p", labelKualitasAktual(360, 360))

    @Test
    fun labelAktualBerbedaMenunjukkanTinggiKlip() =
        assertEquals("360p (klip: 240p)", labelKualitasAktual(360, 240))

    @Test
    fun labelAktualNolHanyaMenunjukkanPilihan() =
        assertEquals("360p", labelKualitasAktual(360, 0))

    @Test
    fun daftarBerisiEnamPilihanBerurutanNaik() =
        assertEquals(listOf(144, 240, 360, 480, 720, 1080), DAFTAR_TINGGI_VIDEO)
}
