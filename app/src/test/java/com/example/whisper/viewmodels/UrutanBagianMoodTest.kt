package com.example.whisper.viewmodels

import com.example.whisper.data.model.OnlinePlaylistSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrutanBagianMoodTest {
    private val resmi = listOf(
        MoodSectionUiState("Bagian 1", listOf(playlist("resmi-1"))),
        MoodSectionUiState("Bagian 2", listOf(playlist("resmi-2")))
    )

    @Test
    fun semuaBagianResmiTetapDiAtasKomunitas() {
        val hasil = urutkanBagianMood(resmi, listOf(playlist("komunitas")))
        assertEquals(resmi, hasil.dropLast(1))
        assertEquals(COMMUNITY_SECTION_TITLE, hasil.last().title)
    }

    @Test
    fun komunitasMembuangIdResmiDanDuplikatInternal() {
        val pertama = playlist("komunitas", "Pertama")
        val hasil = urutkanBagianMood(resmi, listOf(playlist("resmi-2"), pertama, playlist("komunitas", "Kedua")))
        assertEquals(listOf(pertama), hasil.last().playlists)
    }

    @Test
    fun filterRegionalDanDedupDilakukanSebelumBatasDuaBelas() {
        val lokal = (1..13).map { playlist("lokal-$it") }
        val hasil = urutkanBagianMood(resmi, listOf(playlist("resmi-1"), playlist("asing", "Bollywood")) + lokal)
        assertEquals(lokal.take(12), hasil.last().playlists)
    }

    @Test
    fun tanpaResmiHanyaBagianKomunitas() {
        val komunitas = listOf(playlist("komunitas"))
        assertEquals(listOf(MoodSectionUiState(COMMUNITY_SECTION_TITLE, komunitas)),
            urutkanBagianMood(emptyList(), komunitas))
    }

    @Test
    fun komunitasTidakDitampilkanJikaSemuaHasilSudahAdaDiResmi() {
        assertEquals(resmi, urutkanBagianMood(resmi, listOf(playlist("resmi-1"))))
    }

    @Test
    fun keduanyaKosongTidakMenghasilkanBagian() {
        assertTrue(urutkanBagianMood(emptyList(), emptyList()).isEmpty())
    }

    private fun playlist(id: String, judul: String = id) = OnlinePlaylistSearchResult(id, judul)
}
