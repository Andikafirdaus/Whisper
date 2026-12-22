package com.example.still_wave_music_player.playback

import com.example.still_wave_music_player.data.repository.AutoMixMode
import com.example.still_wave_music_player.utils.DevicePerformanceProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutoMixTransitionPolicyTest {
    @Test
    fun tempoDifferenceMustExceedFivePercentToCapDuration() {
        assertEquals(8_000L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(8_000L, 0.05))
        assertEquals(3_000L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(8_000L, Math.nextUp(0.05)))
    }

    @Test
    fun tempoDifferenceMustExceedTenPercentForShorterCap() {
        assertEquals(3_000L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(8_000L, 0.10))
        assertEquals(1_800L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(8_000L, Math.nextUp(0.10)))
    }

    @Test
    fun missingTempoDifferencePreservesBaseDuration() {
        assertEquals(6_000L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(6_000L, null))
    }

    @Test
    fun existingShorterDurationIsNotExtendedToCap() {
        assertEquals(2_500L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(2_500L, 0.08))
        assertEquals(1_500L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(1_500L, 0.12))
    }

    @Test
    fun durationHasOneSecondFloor() {
        for (selisih in listOf(null, 0.05, 0.08, 0.12)) {
            assertEquals(1_000L, AutoMixTransitionPolicy.durasiBerdasarkanTempo(700L, selisih))
        }
    }

    @Test
    fun relativeDifferenceUsesOutgoingBpmAndRequiresProfileAndBothBpms() {
        assertEquals(0.20, AutoMixTransitionPolicy.selisihTempoRelatif(100.0, 120.0, true)!!, 1e-12)
        assertEquals(20.0 / 120.0, AutoMixTransitionPolicy.selisihTempoRelatif(120.0, 100.0, true)!!, 1e-12)
        assertNull(AutoMixTransitionPolicy.selisihTempoRelatif(100.0, 120.0, false))
        assertNull(AutoMixTransitionPolicy.selisihTempoRelatif(null, 120.0, true))
        assertNull(AutoMixTransitionPolicy.selisihTempoRelatif(100.0, null, true))
        assertNull(AutoMixTransitionPolicy.selisihTempoRelatif(0.0, 120.0, true))
    }

    @Test
    fun finalDurationUsesTempoCapAndRemainingTimeWithSameFloor() {
        assertEquals(1_800L, AutoMixTransitionPolicy.durasiBlendAkhir(8_000L, 0.12, 2_800L))
        assertEquals(1_400L, AutoMixTransitionPolicy.durasiBlendAkhir(8_000L, 0.12, 1_400L))
        assertEquals(1_000L, AutoMixTransitionPolicy.durasiBlendAkhir(8_000L, 0.12, 700L))
        assertEquals(4_000L, AutoMixTransitionPolicy.durasiBlendAkhir(8_000L, null, 4_000L))
    }

    @Test
    fun analisisDiloloskanOlehSaklarPenuhAtauProfilPenuh() {
        for (profil in DevicePerformanceProfile.values()) {
            assertEquals(
                "analisis untuk $profil harus diizinkan oleh saklar penuh",
                true,
                AutoMixTransitionPolicy.analisisDiizinkan(profil, saklarPenuh = true)
            )
            assertEquals(
                "analisis untuk $profil harus sama dengan (profil == PENUH) bila saklar off",
                profil == DevicePerformanceProfile.PENUH,
                AutoMixTransitionPolicy.analisisDiizinkan(profil, saklarPenuh = false)
            )
        }
    }

    @Test
    fun blendAllowedMencakupSemuaKombinasiModePerangkatDanSaklar() {
        val opsi = listOf(false, true)
        for (aktif in opsi) for (saklar in opsi) for (basic in opsi) {
            val expectedByMode = mapOf(
                AutoMixMode.OTOMATIS to (aktif && (basic || saklar)),
                AutoMixMode.SELALU_BLEND to aktif,
                AutoMixMode.SEDERHANA to false
            )
            for ((mode, expected) in expectedByMode) {
                assertEquals(
                    "mode=$mode aktif=$aktif basic=$basic saklar=$saklar",
                    expected,
                    AutoMixTransitionPolicy.blendAllowed(aktif, mode, basic, saklar)
                )
            }
        }
    }
}
