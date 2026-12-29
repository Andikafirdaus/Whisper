package com.example.whisper.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerCoverTest {
    @Test
    fun tanpaThumbnailTetapNull() {
        assertNull(urlSampulPemutar(null))
    }

    @Test
    fun ukuranLebarDanTinggiPakaiHelper() {
        assertEquals("https://lh3.googleusercontent.com/contoh=w544-h544-l90-rj",
            urlSampulPemutar("https://lh3.googleusercontent.com/contoh=w60-h60-l90-rj"))
    }

    @Test
    fun ukuranPersegiDanUrlRelatifProtokolPakaiHelper() {
        assertEquals("https://lh3.googleusercontent.com/contoh=w544-h544-l90-rj",
            urlSampulPemutar("//lh3.googleusercontent.com/contoh=s60"))
    }

    @Test
    fun thumbnailVideoYangTidakDidukungTetapUtuh() {
        val url = "https://i.ytimg.com/vi/contoh/default.jpg"
        assertEquals(url, urlSampulPemutar(url))
    }
}
