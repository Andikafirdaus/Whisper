package com.example.whisper.ui.screens

import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.ArtistSearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class KunciItemDaftarTest {
    @Test fun unikUntukIdGandaKosongDanPemisahDalamId() {
        val ids = listOf("", "a", "a", "1:a", "", "1:a")
        val keys = kunciItemDaftar("uji", ids) { it }
        assertEquals(ids.size, keys.toSet().size)
        assertEquals(keys, kunciItemDaftar("uji", ids) { it })
    }

    @Test fun sisipanIdLainTidakMengubahKeyKemunculanYangSama() {
        val lama = kunciItemDaftar("uji", listOf("a", "b", "a")) { it }
        val baru = kunciItemDaftar("uji", listOf("b", "a", "c", "a")) { it }
        assertEquals(listOf(lama[1], lama[0], lama[2]), listOf(baru[0], baru[1], baru[3]))
    }

    @Test fun jenisSaranBerbedaMemilikiIdentitasBerbeda() {
        val artis = BarisSaran.Artis(ArtistSearchResult("sama", ""))
        val album = BarisSaran.Album(AlbumSearchResult("sama", "", ""))
        assertNotEquals(artis.identitasDaftar(), album.identitasDaftar())
    }
}
