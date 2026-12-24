package com.example.still_wave_music_player.playback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BolehBlendUntukJenisTest {

    @Test fun keduanyaBukanVideoBoleh() {
        assertTrue(bolehBlendUntukJenis(sekarangVideo = false, berikutnyaVideo = false))
    }

    @Test fun sekarangVideoDitolak() {
        assertFalse(bolehBlendUntukJenis(sekarangVideo = true, berikutnyaVideo = false))
        assertFalse(bolehBlendUntukJenis(sekarangVideo = true, berikutnyaVideo = true))
    }

    @Test fun berikutnyaVideoDitolak() {
        assertFalse(bolehBlendUntukJenis(sekarangVideo = false, berikutnyaVideo = true))
    }

    @Test fun keduanyaVideoDitolak() {
        assertFalse(bolehBlendUntukJenis(sekarangVideo = true, berikutnyaVideo = true))
    }
}
