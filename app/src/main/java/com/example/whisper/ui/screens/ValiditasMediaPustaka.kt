package com.example.whisper.ui.screens

import com.example.whisper.data.model.Song

internal fun saringMediaPustaka(lagu: List<Song>, validitas: Map<String, Boolean>): List<Song> =
    lagu.filter { song ->
        !song.videoId.isNullOrBlank() || song.contentUri?.let { validitas[it] == true } == true
    }

internal inline fun periksaMediaPustaka(
    lagu: List<Song>,
    cache: MutableMap<String, Boolean>,
    periksa: (String) -> Boolean
) {
    for (song in lagu) {
        if (!song.videoId.isNullOrBlank()) continue
        val uri = song.contentUri ?: continue
        cache.getOrPut(uri) { periksa(uri) }
    }
}
