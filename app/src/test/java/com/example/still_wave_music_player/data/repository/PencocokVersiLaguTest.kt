package com.example.still_wave_music_player.data.repository

import com.example.still_wave_music_player.data.model.JenisLagu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class PencocokVersiLaguTest {
    @Test fun jenisLaguTidakDipetakan() = assertFalse(jenisPerluDipetakan(JenisLagu.LAGU))
    @Test fun jenisVideoTidakDipetakan() = assertFalse(jenisPerluDipetakan(JenisLagu.VIDEO))
    @Test fun jenisTakDiketahuiDipetakan() = assertTrue(jenisPerluDipetakan(JenisLagu.TAK_DIKETAHUI))

    private val lagu = KandidatVersiLagu("lagu", "Run", "Joji", 210_000L)

    private fun pilih(
        judul: String = "Run",
        artis: String = "Joji",
        durasi: Long = 210_000L,
        kandidat: List<KandidatVersiLagu> = listOf(lagu)
    ) = PencocokVersiLagu.pilih(judul, artis, durasi, kandidat)

    @Test fun judulSamaDanDurasiCocok() = assertEquals(lagu, pilih(durasi = 213_000L))
    @Test fun labelOfficialVideoDibuang() = assertEquals(lagu, pilih(judul = "RUN! (Official Video)"))
    @Test fun liveDalamKurungDitolak() = assertNull(pilih(kandidat = listOf(lagu.copy(judul = "Run (Live)"))))
    @Test fun liveDiizinkanJikaJudulLamaLive() {
        val live = lagu.copy(judul = "Run (Live)")
        assertEquals(live, pilih(judul = "RUN (Live at Wembley)", kandidat = listOf(live)))
    }
    @Test fun durasiLebihDari90DetikDitolak() = assertNull(pilih(durasi = 300_001L))
    @Test fun skorDiBawahEmpatDitolak() = assertNull(pilih(artis = "Artis lain", durasi = 250_000L))
    @Test fun artisKosongMemberiSatuPoin() = assertEquals(lagu, pilih(artis = "", durasi = 250_000L))
    @Test fun memilihSkorTertinggi() {
        val kurangCocok = lagu.copy(videoId = "lain", durasiMs = 218_000L)
        assertEquals(lagu, pilih(kandidat = listOf(kurangCocok, lagu)))
    }
    @Test fun varianLamaTidakMengizinkanVarianLain() =
        assertNull(pilih(judul = "Run (Live)", kandidat = listOf(lagu.copy(judul = "Run [Remix]"))))
    @Test fun durasiKosongTidakMemberiBonus() = assertNull(pilih(artis = "Artis lain", durasi = 0L))
}
