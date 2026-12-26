package com.example.whisper.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class RiwayatCariTest {
    @Test fun gabungkanDuplikatBedaKapitalisasi() {
        assertEquals(listOf("JAZZ", "Rock"), rapikanRiwayat(listOf("Jazz", "Rock"), "JAZZ"))
    }

    @Test fun abaikanSpasiDiUjung() {
        assertEquals(listOf("Hip hop"), rapikanRiwayat(listOf(" Hip hop "), "  Hip hop "))
    }

    @Test fun janganSimpanKueriKosong() {
        assertEquals(listOf("Pop"), rapikanRiwayat(listOf("Pop", ""), " \t "))
    }

    @Test fun batasiSepuluhKueri() {
        val lama = (1..10).map(Int::toString)
        assertEquals(listOf("Jazz") + lama.take(9), rapikanRiwayat(lama, "Jazz"))
    }

    @Test fun urutkanTerbaruDiAtas() {
        assertEquals(listOf("Indie", "Pop", "Jazz"), rapikanRiwayat(listOf("Pop", "Jazz"), "Indie"))
    }

    @Test fun rapikanDuplikatLamaTanpaMengubahUrutan() {
        assertEquals(listOf("Pop", "Jazz"), rapikanRiwayat(listOf("Pop", "Jazz", " pop "), ""))
    }
}
