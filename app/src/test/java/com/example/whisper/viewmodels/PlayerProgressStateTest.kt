package com.example.whisper.viewmodels

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerProgressStateTest {
    @Test fun posisiMemperbaruiFraksiTanpaMengubahDurasiTampilan() {
        val state = PlayerProgressState(durationMs = 8_000L).atPosition(2_000L, 4_000L)
        assertEquals(PlayerProgressState(0.5f, 2_000L, 8_000L), state)
    }

    @Test fun durasiTidakDiketahuiTetapMeneruskanPosisiUntukLirik() {
        val state = PlayerProgressState().atPosition(1_200L, -1L)
        assertEquals(PlayerProgressState(positionMs = 1_200L), state)
    }

    @Test fun posisiMelewatiDurasiMembatasiFraksiBukanPosisi() {
        val state = PlayerProgressState(durationMs = 1_000L).atPosition(1_500L, 1_000L)
        assertEquals(PlayerProgressState(1f, 1_500L, 1_000L), state)
    }
}
