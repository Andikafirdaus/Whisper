package com.example.still_wave_music_player.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TampilanVideoTest {
    @Test
    fun itemVideoDenganTrackMenampilkanVideo() {
        assertTrue(tampilkanVideo(itemVideo = true, punyaTrackVideo = true))
    }

    @Test
    fun itemVideoTanpaTrackMenampilkanSampul() {
        assertFalse(tampilkanVideo(itemVideo = true, punyaTrackVideo = false))
    }

    @Test
    fun itemNonVideoDenganTrackMenampilkanSampul() {
        assertFalse(tampilkanVideo(itemVideo = false, punyaTrackVideo = true))
    }

    @Test
    fun itemNonVideoTanpaTrackMenampilkanSampul() {
        assertFalse(tampilkanVideo(itemVideo = false, punyaTrackVideo = false))
    }

    @Test
    fun ukuranValidMempertahankanRasio() {
        assertEquals(4f / 3f, rasioVideo(640, 480), 0.0001f)
        assertEquals(9f / 16f, rasioVideo(720, 1280), 0.0001f)
    }

    @Test
    fun dimensiNolMemakaiRasioDefault() {
        assertEquals(16f / 9f, rasioVideo(0, 480), 0.0001f)
        assertEquals(16f / 9f, rasioVideo(640, 0), 0.0001f)
    }

    @Test
    fun dimensiNegatifMemakaiRasioDefault() {
        assertEquals(16f / 9f, rasioVideo(-1, 480), 0.0001f)
        assertEquals(16f / 9f, rasioVideo(640, -1), 0.0001f)
    }
}
