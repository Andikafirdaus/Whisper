package com.example.whisper.akun

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class KodeTemanTest {
    @Test fun panjangKodeDelapan() {
        assertEquals(8, KodeTeman.buat(Random(1)).length)
    }

    @Test fun hanyaKarakterAlfabetYangDiizinkan() {
        val random = Random(2)
        repeat(100) {
            assertTrue(KodeTeman.buat(random).all { it in "ABCDEFGHJKMNPQRSTUVWXYZ23456789" })
        }
    }

    @Test fun tidakMengandungKarakterAmbigu() {
        val random = Random(3)
        repeat(100) {
            assertFalse(KodeTeman.buat(random).any { it in "0O1IL" })
        }
    }

    @Test fun deterministikDenganBenihSama() {
        assertEquals(KodeTeman.buat(Random(42)), KodeTeman.buat(Random(42)))
    }

    @Test fun normalisasiMembuangSpasiDanStrip() {
        assertEquals("ABCD12", KodeTeman.normalisasi("ab-cd 12"))
    }

    @Test fun normalisasiInputKosong() {
        assertEquals("", KodeTeman.normalisasi(""))
    }
}
