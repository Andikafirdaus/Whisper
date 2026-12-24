package com.example.still_wave_music_player.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PenandaYtmTest {
    @Test fun bangunTanpaPenanda() {
        assertEquals("ytm://abc123", PenandaYtm.bangunUri("abc123", asli = false, video = false))
    }

    @Test fun bangunHanyaAsli() {
        assertEquals("ytm://abc123?asli=1", PenandaYtm.bangunUri("abc123", asli = true, video = false))
    }

    @Test fun bangunHanyaVideo() {
        assertEquals("ytm://abc123?video=1", PenandaYtm.bangunUri("abc123", asli = false, video = true))
    }

    @Test fun bangunGabungan() {
        assertEquals("ytm://abc123?asli=1&video=1", PenandaYtm.bangunUri("abc123", asli = true, video = true))
    }

    @Test fun pakaiAsliMembaca() {
        assertTrue(PenandaYtm.pakaiAsli("ytm://abc123?asli=1"))
        assertTrue(PenandaYtm.pakaiAsli("ytm://abc123?asli=1&video=1"))
        assertTrue(PenandaYtm.pakaiAsli("ytm://abc123?video=1&asli=1")) // urutan dibalik
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123"))
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123?video=1"))
        assertFalse(PenandaYtm.pakaiAsli(null))
        assertFalse(PenandaYtm.pakaiAsli(""))
        assertFalse(PenandaYtm.pakaiAsli("http://abc123?asli=1"))
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123?asli=0"))
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123?asli=2"))
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123?asli")) // rusak: tanpa '='
        assertFalse(PenandaYtm.pakaiAsli("ytm://abc123?"))
    }

    @Test fun adalahVideoMembaca() {
        assertTrue(PenandaYtm.adalahVideo("ytm://abc123?video=1"))
        assertTrue(PenandaYtm.adalahVideo("ytm://abc123?asli=1&video=1"))
        assertTrue(PenandaYtm.adalahVideo("ytm://abc123?video=1&asli=1")) // urutan dibalik
        assertTrue(PenandaYtm.adalahVideo("ytm://abc123?video=%31")) // percent-encoded 1
        assertFalse(PenandaYtm.adalahVideo("ytm://abc123"))
        assertFalse(PenandaYtm.adalahVideo("ytm://abc123?asli=1"))
        assertFalse(PenandaYtm.adalahVideo(null))
        assertFalse(PenandaYtm.adalahVideo(""))
        assertFalse(PenandaYtm.adalahVideo("http://abc123?video=1"))
        assertFalse(PenandaYtm.adalahVideo("ytm://abc123?video=0"))
        assertFalse(PenandaYtm.adalahVideo("ytm://abc123?video=11"))
        assertFalse(PenandaYtm.adalahVideo("ytm://abc123?video")) // rusak
    }

    @Test fun parameterDibacaUrutanDibalik() {
        val s = "ytm://abc123?video=1&asli=1"
        assertTrue(PenandaYtm.pakaiAsli(s))
        assertTrue(PenandaYtm.adalahVideo(s))
    }

    @Test fun idKosongBangunTanpaPenanda() {
        assertEquals("ytm://", PenandaYtm.bangunUri("", asli = false, video = false))
        // authority kosong, query ada -> punyaPenanda tetap bisa membaca
        assertFalse(PenandaYtm.pakaiAsli("ytm://"))
    }
}
