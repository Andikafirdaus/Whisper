package com.example.whisper.ui.player

import com.example.whisper.data.model.LyricLine

internal enum class PlayerPanel {
    Cover, Lyrics, Together, Queue;

    fun toggle(next: PlayerPanel) = if (next == this) Cover else next
}

// The introduction has no active lyric. For simultaneous lines follow the last cue.
internal fun activeLyricIndex(lines: List<LyricLine>, timeMs: Long): Int =
    lines.indexOfLast { it.timeMs <= timeMs }
