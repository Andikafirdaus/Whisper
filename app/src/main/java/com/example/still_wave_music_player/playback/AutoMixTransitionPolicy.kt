package com.example.still_wave_music_player.playback

import com.example.still_wave_music_player.data.repository.AutoMixMode
import com.example.still_wave_music_player.utils.DevicePerformanceProfile

/**
 * Kebijakan transisi Auto Mix.
 *
 * Kebijakan ini sengaja terpisah dari player agar tahap dual-deck dapat memakai
 * aturan eligibility yang sama tanpa mengubah MediaSession secara langsung.
 */
object AutoMixTransitionPolicy {
    internal const val DURASI_BLEND_MIN_MS = 1_000L
    private const val SELISIH_TEMPO_SEDANG_MAKS = 0.10
    private const val DURASI_TEMPO_SEDANG_MAKS_MS = 3_000L
    private const val DURASI_TEMPO_BESAR_MAKS_MS = 1_800L

    internal enum class TingkatTempo(val label: String, val batasMs: Long = Long.MAX_VALUE) {
        TANPA_DATA("tanpa data"),
        SAMA("sama"),
        SEDANG("sedang", DURASI_TEMPO_SEDANG_MAKS_MS),
        BESAR("besar", DURASI_TEMPO_BESAR_MAKS_MS)
    }

    internal fun tingkatTempo(selisihRelatif: Double?): TingkatTempo = when {
        selisihRelatif == null || !selisihRelatif.isFinite() || selisihRelatif < 0.0 -> TingkatTempo.TANPA_DATA
        selisihRelatif <= BeatAligner.TEMPO_BEDA_MAKS -> TingkatTempo.SAMA
        selisihRelatif <= SELISIH_TEMPO_SEDANG_MAKS -> TingkatTempo.SEDANG
        else -> TingkatTempo.BESAR
    }

    internal fun durasiBerdasarkanTempo(durasiDasarMs: Long, selisihRelatif: Double?): Long =
        durasiDasarMs.coerceAtMost(tingkatTempo(selisihRelatif).batasMs).coerceAtLeast(DURASI_BLEND_MIN_MS)

    internal fun selisihTempoRelatif(bpmA: Double?, bpmB: Double?, pakaiProfil: Boolean): Double? {
        if (!pakaiProfil || bpmA == null || bpmB == null ||
            !bpmA.isFinite() || !bpmB.isFinite() || bpmA <= 0.0 || bpmB <= 0.0
        ) return null
        return (kotlin.math.abs(bpmA - bpmB) / bpmA).takeIf { it.isFinite() }
    }

    internal fun durasiBlendAkhir(durasiDasarMs: Long, selisihRelatif: Double?, sisaUntukLimitMs: Long): Long =
        durasiBerdasarkanTempo(durasiDasarMs, selisihRelatif)
            .coerceAtMost(sisaUntukLimitMs.coerceAtLeast(DURASI_BLEND_MIN_MS))

    fun analisisDiizinkan(profil: DevicePerformanceProfile, saklarPenuh: Boolean): Boolean =
        saklarPenuh || profil == DevicePerformanceProfile.PENUH

    /**
     * Apakah blend dua pemutar boleh dipakai, berdasarkan mode Auto Mix dan
     * kemampuan perangkat. Syarat lain (online, Listening Together, Repeat One)
     * tetap dicek di pemanggil.
     */
    fun blendAllowed(
        autoMixEnabled: Boolean,
        mode: AutoMixMode,
        basicRequirementsMet: Boolean,
        saklarPenuh: Boolean
    ): Boolean {
        if (!autoMixEnabled) return false
        return when (mode) {
            AutoMixMode.SEDERHANA -> false
            AutoMixMode.SELALU_BLEND -> true
            AutoMixMode.OTOMATIS -> saklarPenuh || basicRequirementsMet
        }
    }

    fun canUseOverlap(
        autoMixEnabled: Boolean,
        mode: AutoMixMode,
        basicRequirementsMet: Boolean,
        currentIsOnline: Boolean,
        nextIsOnline: Boolean,
        listeningTogether: Boolean,
        repeatOne: Boolean,
        saklarPenuh: Boolean
    ): Boolean {
        return blendAllowed(autoMixEnabled, mode, basicRequirementsMet, saklarPenuh) &&
            currentIsOnline &&
            nextIsOnline &&
            !listeningTogether &&
            !repeatOne
    }

    /**
     * TIDAK DIPAKAI LAGI: durasi crossfade pengguna kini diabaikan karena
     * Auto Mix memakai durasi adaptif (8/6/3 detik) dan cadangan memakai
     * konstanta FALLBACK_FADE_MS. Dipertahankan hanya agar pembersihan
     * ditunda ke tahap berikutnya.
     */
    @Deprecated("Pengaturan crossfade pengguna tidak dipakai lagi; pakai durasi adaptif Auto Mix / FALLBACK_FADE_MS")
    fun crossfadeSeconds(
        configuredSeconds: Int,
        autoMixEnabled: Boolean,
        profile: DevicePerformanceProfile
    ): Int {
        if (!autoMixEnabled) return configuredSeconds
        return when (profile) {
            DevicePerformanceProfile.RINGAN -> configuredSeconds.coerceIn(1, 3)
            DevicePerformanceProfile.STANDAR -> configuredSeconds.coerceAtLeast(5)
            DevicePerformanceProfile.PENUH -> configuredSeconds.coerceAtLeast(8)
        }
    }
}
