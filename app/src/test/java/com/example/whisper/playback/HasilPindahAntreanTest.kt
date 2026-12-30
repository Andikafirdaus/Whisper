package com.example.whisper.playback

import androidx.media3.session.SessionResult
import org.junit.Assert.assertEquals
import org.junit.Test

class HasilPindahAntreanTest {
    @Test fun berhasilMempertahankanKodeSukses() {
        assertEquals(SessionResult.RESULT_SUCCESS, kodeHasilPindahAntrean(HasilPindahAntrean.BERHASIL))
    }

    @Test fun statusTidakValidMempertahankanKodeLama() {
        assertEquals(SessionResult.RESULT_ERROR_INVALID_STATE, kodeHasilPindahAntrean(HasilPindahAntrean.STATUS_TIDAK_VALID))
    }

    @Test fun argumenTidakValidMempertahankanKodeLama() {
        assertEquals(SessionResult.RESULT_ERROR_BAD_VALUE, kodeHasilPindahAntrean(HasilPindahAntrean.ARGUMEN_TIDAK_VALID))
    }

    @Test fun izinDitolakMempertahankanKodeLama() {
        assertEquals(SessionResult.RESULT_ERROR_PERMISSION_DENIED, kodeHasilPindahAntrean(HasilPindahAntrean.IZIN_DITOLAK))
    }
}
