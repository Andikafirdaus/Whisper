package com.example.whisper.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class KeputusanRetry403Test {
    private val sekarang = 300_000L

    @Test fun percobaanPertama403AmbilUrlBaru() {
        assertEquals(AksiRetry403.RETRY_BIASA, putuskanRetry403(403, 1, null, sekarang))
    }

    @Test fun percobaanPertamaTidakTerhalangCooldown() {
        assertEquals(AksiRetry403.RETRY_BIASA, putuskanRetry403(403, 1, sekarang, sekarang))
    }

    @Test fun percobaanKedua403SegarkanSesi() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(403, 2, null, sekarang))
    }

    @Test fun percobaanKetiga403Menyerah() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(403, 3, null, sekarang))
    }

    @Test fun percobaanKetigaMenyerahWalauCooldownLewat() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(403, 3, sekarang - 60_001, sekarang))
    }

    @Test fun satuMiliDetikSebelumCooldownHabisTidakSegarkan() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(403, 2, sekarang - 59_999, sekarang))
    }

    @Test fun tepatDiBatasCooldownBolehSegarkan() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(403, 2, sekarang - 60_000, sekarang))
    }

    @Test fun setelahCooldownBolehSegarkan() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(403, 2, sekarang - 60_001, sekarang))
    }

    @Test fun percobaanPertama410AmbilUrlBaru() {
        assertEquals(AksiRetry403.RETRY_BIASA, putuskanRetry403(410, 1, null, sekarang))
    }

    @Test fun percobaanKedua410SegarkanSesi() {
        assertEquals(AksiRetry403.SEGARKAN_SESI, putuskanRetry403(410, 2, null, sekarang))
    }

    @Test fun percobaanKetiga410Menyerah() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(410, 3, null, sekarang))
    }

    @Test fun percobaanKedua410MenghormatiCooldown() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(410, 2, sekarang - 1, sekarang))
    }

    @Test fun httpLainTidakMasukJalurIni() {
        for (kode in listOf(400, 401, 404, 416, 429, 500, 503)) {
            for (percobaan in 1..3) assertEquals(null, putuskanRetry403(kode, percobaan, null, sekarang))
        }
    }

    @Test fun percobaanMelebihiBatasTetapMenyerah() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(403, 4, null, sekarang))
    }

    @Test fun percobaanTidakValidTidakMemulaiRetry() {
        assertEquals(AksiRetry403.MENYERAH, putuskanRetry403(403, 0, null, sekarang))
    }
}
