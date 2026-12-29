package com.example.whisper.data.model

enum class JenisLagu {
    LAGU, VIDEO, TAK_DIKETAHUI
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val durationMs: Long = 0L,
    val thumbnailUrl: String? = null,
    val contentUri: String? = null,
    val dateAdded: Long = 0L,
    val albumId: Long = 0L,
    val videoId: String? = null,
    val artistBrowseId: String? = null,
    val albumBrowseId: String? = null,
    val jenis: JenisLagu = JenisLagu.TAK_DIKETAHUI,
    val sedangLive: Boolean = false
)

