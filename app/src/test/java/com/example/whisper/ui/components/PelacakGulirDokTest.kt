package com.example.whisper.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PelacakGulirDokTest {
    private val pelacak = PelacakGulirDok()

    @Test fun gulirBawahKecilTetapTerbuka() {
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(31f, false))
    }

    @Test fun gulirBawahMelewatiAmbangMenciut() {
        assertEquals(KeadaanDok.MENCIUT, pelacak.onGulir(33f, false))
    }

    @Test fun gulirBawahBertahapMenciutTepatDiAmbang() {
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(20f, false))
        assertEquals(KeadaanDok.MENCIUT, pelacak.onGulir(12f, false))
    }

    @Test fun gulirAtasMelewatiAmbangMembuka() {
        pelacak.onGulir(32f, false)
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(-17f, false))
    }

    @Test fun gulirAtasKecilTetapMenciut() {
        pelacak.onGulir(32f, false)
        assertEquals(KeadaanDok.MENCIUT, pelacak.onGulir(-15f, false))
    }

    @Test fun palingAtasLangsungMembukaTanpaDelta() {
        pelacak.onGulir(32f, false)
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(0f, true))
    }

    @Test fun gantiArahMembuangAkumulasiSebelumnya() {
        pelacak.onGulir(30f, false)
        pelacak.onGulir(-1f, false)
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(2f, false))
        assertEquals(KeadaanDok.MENCIUT, pelacak.onGulir(30f, false))
    }

    @Test fun palingAtasSaatTerbukaTetapTerbuka() {
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(40f, true))
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(1f, false))
    }

    @Test fun resetMenghapusAkumulasiDanMembukaDok() {
        pelacak.onGulir(31f, false)
        pelacak.reset()
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(1f, false))
        assertEquals(KeadaanDok.MENCIUT, pelacak.onGulir(31f, false))
        pelacak.reset()
        assertEquals(KeadaanDok.TERBUKA, pelacak.onGulir(0f, false))
    }

    @Test fun ambangKhususBerlakuDiKeduaArah() {
        val khusus = PelacakGulirDok(10f, 5f)
        assertEquals(KeadaanDok.TERBUKA, khusus.onGulir(9f, false))
        assertEquals(KeadaanDok.MENCIUT, khusus.onGulir(1f, false))
        assertEquals(KeadaanDok.MENCIUT, khusus.onGulir(-4f, false))
        assertEquals(KeadaanDok.TERBUKA, khusus.onGulir(-1f, false))
    }
}
