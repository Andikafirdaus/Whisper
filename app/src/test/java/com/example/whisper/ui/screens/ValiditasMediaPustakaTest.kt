package com.example.whisper.ui.screens

import com.example.whisper.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class ValiditasMediaPustakaTest {
    private fun lagu(id: String, uri: String? = null, videoId: String? = null) =
        Song(id = id, title = "", artist = "", contentUri = uri, videoId = videoId)

    @Test fun hanyaTampilkanMediaDaringDanLokalYangValidTanpaMengubahUrutan() {
        val valid = lagu("a", "lokal-a", videoId = " ")
        val daring = lagu("b", "lokal-b", videoId = "b")
        val rusak = lagu("c", "lokal-c")
        val masukan = listOf(rusak, valid, daring, lagu("d"), valid)
        val cache = mapOf("lokal-a" to true, "lokal-b" to false, "lokal-c" to false)
        assertEquals(listOf(valid, daring, valid), saringMediaPustaka(masukan, cache))
    }

    @Test fun entriBaruMenungguHasilTanpaMenyembunyikanEntriYangSudahValid() {
        val lama = lagu("a", "lokal-a")
        val baru = lagu("b", "lokal-b")
        val masukan = listOf(baru, lama)
        assertEquals(listOf(lama), saringMediaPustaka(masukan, mapOf("lokal-a" to true)))
        assertEquals(masukan, saringMediaPustaka(masukan, mapOf("lokal-a" to true, "lokal-b" to true)))
    }

    @Test fun cacheMengingatHasilPositifDanNegatifSertaMemeriksaUriYangBerubah() {
        val valid = lagu("a", "lokal-a")
        val rusak = lagu("b", "lokal-b")
        val cache = mutableMapOf<String, Boolean>()
        val diperiksa = mutableListOf<String>()
        val periksa: (String) -> Boolean = { diperiksa.add(it); it != "lokal-b" }
        periksaMediaPustaka(listOf(valid, rusak, valid, lagu("c", "lokal-c", "c")), cache, periksa)
        periksaMediaPustaka(listOf(rusak, valid.copy(contentUri = "lokal-a-baru"), valid), cache, periksa)
        assertEquals(listOf("lokal-a", "lokal-b", "lokal-a-baru"), diperiksa)
        assertEquals(false, cache["lokal-b"])
    }
}
