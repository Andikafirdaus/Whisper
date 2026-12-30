package com.example.whisper.ui.player

import com.example.whisper.data.model.LyricLine
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerPanelTest {
    private val lines = listOf(LyricLine(1000, "A"), LyricLine(2000, "B"), LyricLine(2000, "C"))

    @Test fun beforeFirstCue() {
        assertEquals(-1, activeLyricIndex(lines, 999))
        assertEquals(-1, activeLyricIndex(emptyList(), 5000))
    }

    @Test fun seekAndSimultaneousCues() {
        assertEquals(2, activeLyricIndex(lines, 2000))
        assertEquals(0, activeLyricIndex(lines, 1000))
        assertEquals(0, activeLyricIndex(lines, 1999))
    }

    @Test fun tabsSwitchDirectlyAndToggleBackToArtwork() {
        for (page in PlayerPanel.entries.drop(1)) {
            assertEquals(page, PlayerPanel.Cover.toggle(page))
            assertEquals(PlayerPanel.Cover, page.toggle(page))
        }
        assertEquals(PlayerPanel.Queue, PlayerPanel.Lyrics.toggle(PlayerPanel.Queue))
        assertEquals(PlayerPanel.Together, PlayerPanel.Queue.toggle(PlayerPanel.Together))
    }
}
