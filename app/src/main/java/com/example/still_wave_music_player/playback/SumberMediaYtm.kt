package com.example.still_wave_music_player.playback

import androidx.media3.common.MediaItem
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import com.example.still_wave_music_player.data.remote.Jalur
import com.example.still_wave_music_player.data.remote.tentukanJalur

internal class SumberMediaYtm(
    private val bawaan: MediaSource.Factory,
    dataSourceFactoryVideo: DataSource.Factory,
    dataSourceFactoryAudio: DataSource.Factory,
    private val videoGagalIds: Set<String>
) : MediaSource.Factory by bawaan {
    private val factoryVideo = ProgressiveMediaSource.Factory(dataSourceFactoryVideo)
    private val factoryAudio = ProgressiveMediaSource.Factory(dataSourceFactoryAudio)

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val uri = mediaItem.requestMetadata.mediaUri ?: mediaItem.localConfiguration?.uri
        val videoId = uri?.host?.takeIf { it.isNotBlank() }
            ?: uri?.path?.trimStart('/').orEmpty()
        return when (tentukanJalur(PenandaYtm.adalahVideo(uri?.toString()), videoId in videoGagalIds)) {
            Jalur.GABUNG -> MergingMediaSource(
                factoryVideo.createMediaSource(mediaItem),
                factoryAudio.createMediaSource(mediaItem)
            )
            Jalur.BIASA -> bawaan.createMediaSource(mediaItem)
        }
    }

    override fun setDrmSessionManagerProvider(provider: DrmSessionManagerProvider): MediaSource.Factory {
        bawaan.setDrmSessionManagerProvider(provider)
        factoryVideo.setDrmSessionManagerProvider(provider)
        factoryAudio.setDrmSessionManagerProvider(provider)
        return this
    }

    override fun setLoadErrorHandlingPolicy(policy: LoadErrorHandlingPolicy): MediaSource.Factory {
        bawaan.setLoadErrorHandlingPolicy(policy)
        factoryVideo.setLoadErrorHandlingPolicy(policy)
        factoryAudio.setLoadErrorHandlingPolicy(policy)
        return this
    }
}
