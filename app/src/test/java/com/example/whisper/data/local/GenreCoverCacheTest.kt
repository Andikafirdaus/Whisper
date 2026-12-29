package com.example.whisper.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreCoverCacheTest {
    private val tujuhHari = 7 * 24 * 60 * 60 * 1000L
    private val waktuSimpan = tujuhHari * 2

    @Test fun belumTujuhHari() = assertFalse(perluMuatUlangSampul(waktuSimpan, waktuSimpan + tujuhHari - 1))
    @Test fun tepatTujuhHari() = assertTrue(perluMuatUlangSampul(waktuSimpan, waktuSimpan + tujuhHari))
    @Test fun lewatTujuhHari() = assertTrue(perluMuatUlangSampul(waktuSimpan, waktuSimpan + tujuhHari + 1))
    @Test fun waktuSimpanDiMasaDepan() = assertTrue(perluMuatUlangSampul(waktuSimpan, waktuSimpan - 1))
    @Test fun belumDisimpan() = assertTrue(perluMuatUlangSampul(0, waktuSimpan))
}
