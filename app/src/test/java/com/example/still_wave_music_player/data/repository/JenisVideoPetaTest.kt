package com.example.still_wave_music_player.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JenisVideoPetaTest {

    private class PenyimpananMemori : PenyimpananJenisVideo {
        var nilai: String? = null
        override fun baca() = nilai
        override fun simpan(nilai: String) { this.nilai = nilai }
    }

    private fun baru(penyimpanan: PenyimpananMemori? = null): Pair<JenisVideoPeta, PenyimpananMemori> {
        val penyimpanan = penyimpanan ?: PenyimpananMemori()
        return JenisVideoPeta(penyimpanan) to penyimpanan
    }

    @Test fun catatLaluAdalah() {
        val (peta, _) = baru()
        assertFalse(peta.adalah("abc"))
        peta.catat("abc")
        assertTrue(peta.adalah("abc"))
        assertFalse(peta.adalah("DEF"))
    }

    @Test fun duplikatTidakMengubahKeadaan() {
        val (peta, penyimpanan) = baru()
        peta.catat("a")
        peta.catat("b")
        peta.catat("a")
        assertEquals("a\nb", penyimpanan.nilai)
        assertTrue(peta.adalah("a"))
        assertTrue(peta.adalah("b"))
    }

    @Test fun batas2000BuangYangTertua() {
        val (peta, penyimpanan) = baru()
        for (i in 1..2000) peta.catat("id$i")
        assertEquals(2000, penyimpanan.nilai!!.lines().size)
        assertTrue(peta.adalah("id1"))
        assertTrue(peta.adalah("id2000"))

        val dibukaUlang = JenisVideoPeta(penyimpanan)
        dibukaUlang.catat("baru")
        assertEquals(2000, penyimpanan.nilai!!.lines().size)
        assertFalse(dibukaUlang.adalah("id1"))
        assertTrue(dibukaUlang.adalah("id2"))
        assertTrue(dibukaUlang.adalah("baru"))
        assertFalse(JenisVideoPeta(penyimpanan).adalah("id1"))
    }

    @Test fun dataRusakDiabaikan() {
        val penyimpanan = PenyimpananMemori()
        penyimpanan.nilai = """
            |id-1
            |
            |
            |###invalid###
            |id_2
            |123xYz-A_b
        """.trimMargin()
        val (peta, _) = baru(penyimpanan)
        assertTrue(peta.adalah("id-1"))
        assertTrue(peta.adalah("id_2"))
        assertTrue(peta.adalah("123xYz-A_b"))
        // Baris kosong dan tidak valid (###invalid###) diabaikan
        assertFalse(peta.adalah(""))
        assertFalse(peta.adalah("###invalid###"))
    }

    @Test fun bacaDariPenyimpananPersisten() {
        val penyimpanan = PenyimpananMemori()
        penyimpanan.nilai = "a\nb\nc"
        val (peta, _) = baru(penyimpanan)
        assertTrue(peta.adalah("a"))
        assertTrue(peta.adalah("b"))
        assertTrue(peta.adalah("c"))
    }

    @Test fun idKosongAtauTidakValidDitolak() {
        val (peta, penyimpanan) = baru()
        peta.catat("")
        peta.catat("   ")
        peta.catat("bad id!")
        assertEquals(null, penyimpanan.nilai)
        assertFalse(peta.adalah(""))
        assertFalse(peta.adalah("bad id!"))
    }

    @Test fun dataTersimpanYangMelebihiBatasMembuangIdTertua() {
        val penyimpanan = PenyimpananMemori().apply {
            nilai = (1..2001).joinToString("\n") { "id$it" }
        }
        val peta = JenisVideoPeta(penyimpanan)
        assertFalse(peta.adalah("id1"))
        assertTrue(peta.adalah("id2"))
        assertTrue(peta.adalah("id2001"))
    }
}
