package com.example.whisper.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class LogikaBerandaTest {
    private val batasJam = mapOf(
        3 to "malam", 4 to "pagi", 10 to "pagi", 11 to "siang",
        14 to "siang", 15 to "sore", 18 to "sore", 19 to "malam"
    )

    @Test fun salamMengikutiBatasJam() {
        batasJam.forEach { (jam, waktu) ->
            assertEquals("Jam $jam", "Selamat $waktu", salamSesuaiJam(jam))
        }
    }

    @Test fun labelHeroMengikutiBatasJam() {
        batasJam.forEach { (jam, waktu) ->
            assertEquals("Jam $jam", "Pilihan $waktu ini", labelHeroSesuaiJam(jam))
        }
    }

    @Test fun namaArtisDibersihkanDariJumlahTontonan() {
        assertEquals("Nama Artis", cleanHeroArtist("Nama Artis, 1,2 jt x ditonton"))
        assertEquals("Nama Artis", cleanHeroArtist("Nama Artis 456 X DITONTON"))
    }

    @Test fun namaArtisBiasaTidakBerubah() {
        assertEquals("Nama Artis", cleanHeroArtist("Nama Artis"))
    }

    @Test fun namaArtisTidakDikosongkanJikaHanyaJumlahTontonan() {
        assertEquals("123 x ditonton", cleanHeroArtist(" 123 x ditonton "))
    }
}
