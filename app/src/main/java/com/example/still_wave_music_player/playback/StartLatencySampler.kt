package com.example.still_wave_music_player.playback

import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.util.Log
import androidx.media3.common.Player
import androidx.media3.exoplayer.analytics.AnalyticsListener

/** Pengukuran sekali pakai untuk play() deck blend; semua panggilan di looper player. */
class StartLatencySampler(
    private val estimator: JedaMulaiEstimator,
    private val audioManager: AudioManager?,
    private val simpan: (List<Long>) -> Unit
) : AnalyticsListener {
    @Volatile
    private var waktuPanggilanMs: Long? = null

    fun catatPanggilanPlay() {
        // Media3 menurunkan playoutStartSystemTimeMs dari waktu dinding, bukan elapsedRealtime.
        waktuPanggilanMs = System.currentTimeMillis()
    }

    fun batalkan() {
        waktuPanggilanMs = null
    }

    override fun onAudioPositionAdvancing(
        eventTime: AnalyticsListener.EventTime,
        playoutStartSystemTimeMs: Long
    ) {
        val panggilan = waktuPanggilanMs ?: return
        batalkan()
        if (System.currentTimeMillis() - panggilan !in 0L..2_000L) return

        val sampel = playoutStartSystemTimeMs - panggilan
        val diterima = estimator.tambah(sampel)
        if (diterima) simpan(estimator.snapshot())
        val status = if (diterima) "" else " ditolak"
        Log.d(
            "MusikPlayer",
            "AUTOMIX C7 jeda sampel=$sampel median=${estimator.median() ?: "-"} " +
                "komp=${estimator.kompensasi()} n=${estimator.jumlah} rute=${ruteOutput()}$status"
        )
    }

    override fun onPlayWhenReadyChanged(
        eventTime: AnalyticsListener.EventTime, playWhenReady: Boolean, reason: Int
    ) {
        if (!playWhenReady) batalkan()
    }

    override fun onPositionDiscontinuity(
        eventTime: AnalyticsListener.EventTime,
        oldPosition: Player.PositionInfo,
        newPosition: Player.PositionInfo,
        reason: Int
    ) {
        if (reason == Player.DISCONTINUITY_REASON_SEEK) batalkan()
    }

    // getDevices() melaporkan keluaran yang tersedia, bukan rute aktual AudioTrack.
    private fun ruteOutput(): String {
        val tipe = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.map { it.type } ?: return "-"
        return when {
            tipe.any { it == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                it == AudioDeviceInfo.TYPE_BLE_HEADSET || it == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
                it == AudioDeviceInfo.TYPE_BLE_BROADCAST || it == AudioDeviceInfo.TYPE_HEARING_AID } -> "bluetooth"
            tipe.any { it == AudioDeviceInfo.TYPE_WIRED_HEADSET || it == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it == AudioDeviceInfo.TYPE_USB_HEADSET || it == AudioDeviceInfo.TYPE_USB_DEVICE ||
                it == AudioDeviceInfo.TYPE_USB_ACCESSORY || it == AudioDeviceInfo.TYPE_LINE_ANALOG ||
                it == AudioDeviceInfo.TYPE_LINE_DIGITAL } -> "kabel"
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER in tipe -> "speaker"
            else -> "lain"
        }
    }
}
