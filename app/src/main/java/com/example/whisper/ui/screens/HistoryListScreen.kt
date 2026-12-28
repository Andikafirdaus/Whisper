package com.example.whisper.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.whisper.data.model.Song

@Composable
internal fun IsiRiwayat(
    songs: List<Song>, query: String, order: UrutanLagu, currentSongId: String?, padding: PaddingValues,
    onPlaySong: (Song, List<Song>) -> Unit, onOptions: (Song) -> Unit
) {
    IsiDaftarLaguPustaka(songs, query, order, currentSongId, padding, "Belum ada riwayat pemutaran", onPlaySong, onOptions)
}
