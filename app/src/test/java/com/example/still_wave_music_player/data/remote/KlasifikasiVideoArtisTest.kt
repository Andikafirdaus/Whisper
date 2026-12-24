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

    @Test fun videoLirik7cloudsRockDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Bring Me The Horizon - DARKISDE", "7clouds Rock", null))

    @Test fun klipResmiHouseOfWolvesDiterima() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "The House of Wolves", "Bring Me The Horizon", null))

    @Test fun liveResmiDoomedDiterima() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "Doomed (Live at the Royal Albert Hall)", "Bring Me The Horizon", null))

    @Test fun unggahanLucasSouzaDenganJudulLiveYangSamaDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Doomed (Live at the Royal Albert Hall)", "Lucas Souza", null))

    @Test fun penandaJudulMengalahkanJenisOmv() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Drown (Official-Lyric Video)", "Sony Music", "MUSIC_VIDEO_TYPE_OMV"))

    @Test fun beberapaAkhiranKanalBolehDibuang() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "Drown", "Bring Me The Horizon Official Music Channel", null))

    @Test fun kanalVevoTanpaSpasiDiterima() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "The House of Wolves", "BringMeTheHorizonVEVO", null))

    @Test fun officialLyricVideoDariArtisDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Drown (Official Lyric Video)", "Bring Me The Horizon", null))

    @Test fun officialAudioDariArtisDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Drown (Official Audio)", "Bring Me The Horizon", null))

    @Test fun jenisOmvDariLabelDiterima() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "The House of Wolves", "Sony Music", "MUSIC_VIDEO_TYPE_OMV"))

    @Test fun jenisAtvDariArtisDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "The House of Wolves", "Bring Me The Horizon", "MUSIC_VIDEO_TYPE_ATV"))

    @Test fun jenisUgcDariPengunggahLainDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "Doomed (Live)", "Lucas Souza", "MUSIC_VIDEO_TYPE_UGC"))

    @Test fun jenisUgcDariArtisDiterima() =
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "Doomed (Live)", "Bring Me The Horizon", "MUSIC_VIDEO_TYPE_UGC"))

    @Test fun kataAliveDanDeliverBukanPenandaTidakResmi() {
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "Stay Alive", "Bring Me The Horizon", null))
        assertTrue(adalahVideoResmi("Bring Me The Horizon", "Deliver the News", "Bring Me The Horizon", null))
    }

    @Test fun kanalFansDitolak() =
        assertFalse(adalahVideoResmi("Bring Me The Horizon", "The House of Wolves", "Bring Me The Horizon Fans", null))

    @Test fun namaArtisKosongPadaVideoResmiDitolak() =
        assertFalse(adalahVideoResmi(" ... ", "The House of Wolves", "Bring Me The Horizon", "MUSIC_VIDEO_TYPE_OMV"))
}
