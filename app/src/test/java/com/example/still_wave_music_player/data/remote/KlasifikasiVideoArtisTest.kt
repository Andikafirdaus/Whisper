package com.example.still_wave_music_player.data.remote

import com.example.still_wave_music_player.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KlasifikasiVideoArtisTest {
    @Test fun judulBiasaAdalahKlip() =
        assertEquals(KelompokVideoArtis.KLIP, klasifikasiVideoArtis("Lagu Baru (Official Video)"))

    @Test fun liveAtAdalahLive() =
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("Lagu Baru (Live at Wembley)"))

    @Test fun konserAdalahLive() =
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("Konser Jakarta"))

    @Test fun concertDanInConcertAdalahLive() {
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("Concert"))
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("Band in concert"))
    }

    @Test fun tourAdalahLive() =
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("World Tour 2024"))

    @Test fun aliveBukanLive() =
        assertEquals(KelompokVideoArtis.KLIP, klasifikasiVideoArtis("Stay Alive"))

    @Test fun deliverBukanLive() =
        assertEquals(KelompokVideoArtis.KLIP, klasifikasiVideoArtis("Deliver the News"))

    @Test fun penandaTidakPekaKapital() =
        assertEquals(KelompokVideoArtis.LIVE, klasifikasiVideoArtis("Lagu Baru [LiVe]"))

    @Test fun namaArtisCocokDiJudul() =
        assertTrue(cocokDenganArtis("Band Biru", "Band Biru — Lagu Baru", null))

    @Test fun namaArtisCocokDiPengunggah() =
        assertTrue(cocokDenganArtis("Band Biru", "Lagu Baru", "Band Biru Official"))

    @Test fun namaArtisDenganTandaBacaDanKapitalTetapCocok() =
        assertTrue(cocokDenganArtis("  BANDA, NEIRA!! ", "Banda-Neira — Lagu Baru", null))

    @Test fun namaArtisLainTidakCocok() =
        assertFalse(cocokDenganArtis("Adele", "Lagu Baru", "Adelaide Official"))

    @Test fun namaArtisKosongTidakCocok() =
        assertFalse(cocokDenganArtis(" ... ", "Lagu Baru", null))

    @Test fun idVideoGandaMempertahankanItemPertamaDanUrutan() {
        val pertama = Song(id = "a", videoId = "v2", title = "Pertama", artist = "Artis")
        val kedua = pertama.copy(id = "b", videoId = "v1", title = "Kedua")
        val duplikat = pertama.copy(id = "c", title = "Duplikat")
        assertEquals(listOf(pertama, kedua), gabungTanpaDuplikat(listOf(pertama, kedua, duplikat)))
    }
}
