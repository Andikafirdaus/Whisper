package com.example.whisper.data.local

import com.example.whisper.data.model.MoodData
import com.example.whisper.data.model.OnlinePlaylistSearchResult
import com.example.whisper.data.remote.MoodCategorySection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodCoverCacheTest {
    private val santai = MoodData.getMoodByTitle("Santai")
    private val galau = MoodData.getMoodByTitle("Galau")
    private val ttl = 24 * 60 * 60 * 1000L
    private val waktu = ttl * 2
    private val entri = EntriSampulSuasana("sampul-a", "a", "sampul-b", "b", waktu)

    @Test
    fun memilihDuaPlaylistBerbedaDalamUrutanKategori() {
        assertEquals(listOf("a", "b"), ids(pilihDuaSampul(santai, listOf(bagian("a", "a", "b", "c")), emptySet())))
    }

    @Test
    fun keduaSlotMenghindariIdDariKartuLain() {
        assertEquals(listOf("b", "d"), ids(pilihDuaSampul(santai, listOf(bagian("a", "b", "c", "d")), setOf("a", "c"))))
        assertTrue(pilihDuaSampul(santai, listOf(bagian("a")), setOf("a")).isEmpty())
    }

    @Test
    fun galauMemprioritaskanJudulPlaylistUntukSlotPertama() {
        val pilihan = pilihDuaSampul(galau, listOf(bagian("a", "b"),
            MoodCategorySection("Lainnya", listOf(OnlinePlaylistSearchResult("c", "Lagu GALAU")))), emptySet())
        assertEquals(listOf("c", "a"), ids(pilihan))
    }

    @Test
    fun galauMemakaiBagianPrioritasJikaJudulPlaylistTidakCocok() {
        val pilihan = pilihDuaSampul(galau, listOf(bagian("a"), bagian("b").copy(title = "Patah Hati")), emptySet())
        assertEquals(listOf("b", "a"), ids(pilihan))
    }

    @Test
    fun kategoriDenganSatuPlaylistMembiarkanSlotKeduaKosong() {
        assertEquals(listOf("a"), ids(pilihDuaSampul(santai, listOf(bagian("a")), emptySet())))
    }

    @Test
    fun kategoriKosongTidakMemilihSampul() {
        assertTrue(pilihDuaSampul(santai, emptyList(), emptySet()).isEmpty())
    }

    @Test
    fun pasanganValidHanyaSelamaDuaPuluhEmpatJam() {
        assertTrue(entri.masihValid(waktu + ttl - 1))
        assertFalse(entri.masihValid(waktu + ttl))
        assertFalse(entri.masihValid(waktu - 1))
    }

    @Test
    fun entriLamaAtauPasanganDuplikatTidakValid() {
        assertFalse(entri.copy(urlKedua = null, browseIdKedua = null).masihValid(waktu))
        assertFalse(entri.copy(browseIdKedua = null).masihValid(waktu))
        assertFalse(entri.copy(browseIdKedua = "a").masihValid(waktu))
    }

    @Test
    fun slotKeduaYangTelahDiperiksaTetapValidDanMenghasilkanPlaceholder() {
        val satu = entri.copy(urlKedua = "", browseIdKedua = "")
        assertTrue(satu.masihValid(waktu))
        assertEquals(SampulSuasana("sampul-a", null), satu.sampul)
        assertEquals(listOf("a"), satu.ids)
    }

    private fun bagian(vararg ids: String) = MoodCategorySection("Bagian", ids.map { OnlinePlaylistSearchResult(it, it) })
    private fun ids(daftar: List<OnlinePlaylistSearchResult>) = daftar.map { it.browseId }
}
