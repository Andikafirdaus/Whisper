package com.example.whisper.viewmodels

internal data class PlayerProgressState(
    val fraction: Float = 0f,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
) {
    fun atPosition(positionMs: Long, durationForFractionMs: Long): PlayerProgressState = copy(
        fraction = if (durationForFractionMs > 0L) {
            (positionMs.toFloat() / durationForFractionMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        },
        positionMs = positionMs
    )
}
