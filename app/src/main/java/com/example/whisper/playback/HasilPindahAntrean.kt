package com.example.whisper.playback

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult

internal enum class HasilPindahAntrean {
    BERHASIL,
    STATUS_TIDAK_VALID,
    ARGUMEN_TIDAK_VALID,
    IZIN_DITOLAK
}

@OptIn(UnstableApi::class)
internal fun kodeHasilPindahAntrean(hasil: HasilPindahAntrean): @SessionResult.Code Int = when (hasil) {
    HasilPindahAntrean.BERHASIL -> SessionResult.RESULT_SUCCESS
    HasilPindahAntrean.STATUS_TIDAK_VALID -> SessionError.ERROR_INVALID_STATE
    HasilPindahAntrean.ARGUMEN_TIDAK_VALID -> SessionError.ERROR_BAD_VALUE
    HasilPindahAntrean.IZIN_DITOLAK -> SessionError.ERROR_PERMISSION_DENIED
}
