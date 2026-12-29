package com.example.whisper.together

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaUndanganTest {
    @Test fun temanOnlineBolehDiajak() {
        assertEquals(IzinAjak.Boleh, putuskanBolehAjak(true, false, false))
    }

    @Test fun temanOfflineTidakBolehDiajak() {
        assertEquals(IzinAjak.TemanOffline, putuskanBolehAjak(false, false, false))
    }

    @Test fun sudahDiajak() {
        assertEquals(IzinAjak.SudahDiajak, putuskanBolehAjak(true, true, false))
    }

    @Test fun sedangMemproses() {
        assertEquals(IzinAjak.SedangMemproses, putuskanBolehAjak(true, false, true))
    }

    @Test fun sudahDiajakMengalahkanOfflineDanProses() {
        assertEquals(IzinAjak.SudahDiajak, putuskanBolehAjak(false, true, true))
    }

    @Test fun prosesMengalahkanOffline() {
        assertEquals(IzinAjak.SedangMemproses, putuskanBolehAjak(false, false, true))
    }

    @Test fun tepatBatas() {
        assertTrue(undanganKedaluwarsa(1, 3_600_001))
    }

    @Test fun lewatBatas() {
        assertTrue(undanganKedaluwarsa(1, 3_600_002))
    }

    @Test fun belumLewat() {
        assertFalse(undanganKedaluwarsa(1, 3_600_000))
    }

    @Test fun waktuDiMasaDepan() {
        assertFalse(undanganKedaluwarsa(2, 1))
    }
}
