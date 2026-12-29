package com.example.whisper.playback

enum class AksiRetry403 { RETRY_BIASA, SEGARKAN_SESI, MENYERAH }

internal fun httpPerluPemulihan(kodeHttp: Int): Boolean = kodeHttp == 403 || kodeHttp == 410

fun putuskanRetry403(
    kodeHttp: Int,
    nomorPercobaan: Int,
    terakhirSegarkanMs: Long?,
    sekarangMs: Long
): AksiRetry403? = when {
    !httpPerluPemulihan(kodeHttp) -> null
    nomorPercobaan == 1 -> AksiRetry403.RETRY_BIASA
    nomorPercobaan == 2 &&
        (terakhirSegarkanMs == null || sekarangMs - terakhirSegarkanMs >= 60_000) ->
        AksiRetry403.SEGARKAN_SESI
    else -> AksiRetry403.MENYERAH
}