package com.example.whisper.ui.screens

import com.example.whisper.data.local.Playlist
import com.example.whisper.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class LogikaPustakaTest {
    private val lagu = listOf(Song("1", "zebra", "alpha"), Song("2", "Biru", "Zeta"), Song("3", "awan", "Alpha"))
    private val daftar = listOf(
        Playlist(id = 1, name = "zebra", createdAt = 10),
        Playlist(id = 2, name = "Biru", createdAt = 30),
        Playlist(id = 3, name = "awan", createdAt = 20)
    )

    @Test fun urutanLaguTerbaruTetapSepertiMasukan() {
        assertEquals(lagu, urutkanLagu(lagu, UrutanLagu.TERBARU))
    }

    @Test fun urutanLaguJudulDanArtisAbaikanKapital() {
        assertEquals(listOf("3", "2", "1"), urutkanLagu(lagu, UrutanLagu.A_Z).map { it.id })
        assertEquals(listOf("3", "1", "2"), urutkanLagu(lagu, UrutanLagu.ARTIS).map { it.id })
    }

    @Test fun urutanDaftarPutarBerdasarkanTanggalNamaAtauJumlah() {
        assertEquals(listOf(2L, 3L, 1L), urutkanDaftarPutar(daftar, UrutanDaftarPutar.TERBARU).map { it.id })
        assertEquals(listOf(3L, 2L, 1L), urutkanDaftarPutar(daftar, UrutanDaftarPutar.A_Z).map { it.id })
        assertEquals(listOf(1L, 3L, 2L), urutkanDaftarPutar(daftar, UrutanDaftarPutar.JUMLAH_LAGU,
            mapOf(1L to 6, 3L to 2)).map { it.id })
    }

    @Test fun saringLaguMencocokkanSebagianJudulAtauArtis() {
        assertEquals(listOf(lagu[1]), saringLagu(lagu, "  iRu  "))
        assertEquals(listOf(lagu[0], lagu[2]), saringLagu(lagu, "  pHa "))
        assertEquals(lagu, saringLagu(lagu, " \t "))
        assertEquals(emptyList<Song>(), saringLagu(lagu, "tidak ada"))
    }

    @Test fun saringDaftarPutarMencocokkanNamaDenganSpasiTepi() {
        assertEquals(listOf(daftar[2]), saringDaftarPutar(daftar, "  WaN  "))
        assertEquals(daftar, saringDaftarPutar(daftar, ""))
        assertEquals(emptyList<Playlist>(), saringDaftarPutar(daftar, "tidak ada"))
    }

    @Test fun daftarKosongTetapKosong() {
        UrutanLagu.entries.forEach { assertEquals(emptyList<Song>(), urutkanLagu(emptyList(), it)) }
        UrutanDaftarPutar.entries.forEach { assertEquals(emptyList<Playlist>(), urutkanDaftarPutar(emptyList(), it)) }
        assertEquals(emptyList<Song>(), saringLagu(emptyList(), "x"))
        assertEquals(emptyList<Playlist>(), saringDaftarPutar(emptyList(), "x"))
    }

    @Test fun formatDurasiTotalMenggunakanJamDanMenit() {
        assertEquals("14 jam 20 menit", formatDurasiTotal(51_600_000))
        assertEquals("45 menit", formatDurasiTotal(2_700_000))
        assertEquals("0 menit", formatDurasiTotal(0))
    }

    @Test fun formatDurasiLaguSelaluMengisiDuaDigitDetik() {
        assertEquals("3:42", formatDurasiLagu(222_000))
        assertEquals("1:05", formatDurasiLagu(65_999))
        assertEquals("0:00", formatDurasiLagu(0))
    }
}
