package com.example.still_wave_music_player.playback

enum class AksiRetry403 { RETRY_BIASA, SEGARKAN_SESI, MENYERAH }

fun putuskanRetry403(
    percobaanUntukId: Int,
    umurUrlMs: Long,
    terakhirSegarkanMs: Long?,
    sekarangMs: Long
): AksiRetry403 = when {
    percobaanUntukId == 0 -> AksiRetry403.RETRY_BIASA
    percobaanUntukId >= 1 && umurUrlMs <= 120_000 &&
        (terakhirSegarkanMs == null || sekarangMs - terakhirSegarkanMs >= 60_000) ->
        AksiRetry403.SEGARKAN_SESI
    else -> AksiRetry403.MENYERAH
}