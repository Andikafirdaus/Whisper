package com.example.whisper.ui.screens

import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.ArtistSearchResult
import com.example.whisper.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class SaranCampuranCariTest {
    private val artis = ArtistSearchResult("UC1", "Artis")
    private val album = AlbumSearchResult("MPRE1", "Album", artis.name)
    private val lagu = (1..3).map { Song(id = "yt_$it", title = "Lagu $it", artist = artis.name) }
    private val teks = (1..6).map { "Teks $it" }

    @Test fun urutanCampuran() {
        val hasil = susunSaranCampuran("te", teks, artis, lagu, album)
        assertEquals(listOf(BarisSaran.Teks(teks[0]), BarisSaran.Teks(teks[1]), BarisSaran.Artis(artis),
            BarisSaran.Teks(teks[2]), BarisSaran.Lagu(lagu[0]), BarisSaran.Lagu(lagu[1]),
            BarisSaran.Album(album), BarisSaran.Teks(teks[3])), hasil)
    }

    @Test fun batasDelapan() {
        assertEquals(8, susunSaranCampuran("te", teks + listOf("7", "8", "9"), artis, lagu, album).size)
    }

    @Test fun tanpaArtis() {
        val hasil = susunSaranCampuran("te", teks, null, lagu, album)
        assertEquals(BarisSaran.Teks(teks[2]), hasil[2])
        assertEquals(BarisSaran.Lagu(lagu[0]), hasil[3])
    }

    @Test fun tanpaLagu() {
        val hasil = susunSaranCampuran("te", teks, artis, emptyList(), album)
        assertEquals(BarisSaran.Album(album), hasil[4])
    }

    @Test fun tanpaAlbum() {
        val hasil = susunSaranCampuran("te", teks, artis, lagu, null)
        assertEquals(BarisSaran.Teks(teks[3]), hasil[6])
    }

    @Test fun hanyaTeks() {
        assertEquals(teks.map { BarisSaran.Teks(it) }, susunSaranCampuran("te", teks, null, emptyList(), null))
    }

    @Test fun kueriKosong() {
        assertEquals(emptyList<BarisSaran>(), susunSaranCampuran(" ", teks, artis, lagu, album))
    }

    @Test fun awalanCocok() = assertEquals("Ind" to "ie", pecahCocokKetikan("Ind", "Indie"))
    @Test fun bedaHurufBesar() = assertEquals("InD" to "ie", pecahCocokKetikan("iNd", "InDie"))
    @Test fun tanpaAwalanCocok() = assertEquals("" to "Indie", pecahCocokKetikan("di", "Indie"))
    @Test fun kueriLebihPanjang() = assertEquals("" to "Indie", pecahCocokKetikan("Indies", "Indie"))
}
