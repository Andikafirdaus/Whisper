package com.example.still_wave_music_player.data.remote

data class KandidatStreamVideo(
    val url: String,
    val tinggi: Int,
    val itag: Int,
    val mime: String,
    val bitrate: Long,
    val hanyaVideo: Boolean
)

object PemilihStreamVideo {
    fun pilih(kandidat: List<KandidatStreamVideo>, tinggiMaks: Int = 360): KandidatStreamVideo? =
        kandidat.asSequence()
            .filter { !it.hanyaVideo && it.url.isNotBlank() }
            .minWithOrNull(
                compareBy<KandidatStreamVideo> { it.tinggi.coerceAtLeast(0) > tinggiMaks }
                    .thenBy {
                        val tinggi = it.tinggi.coerceAtLeast(0)
                        if (tinggi <= tinggiMaks) -tinggi else tinggi
                    }
                    .thenByDescending { it.mime.contains("mp4", ignoreCase = true) }
                    .thenByDescending { it.bitrate }
            )
}
