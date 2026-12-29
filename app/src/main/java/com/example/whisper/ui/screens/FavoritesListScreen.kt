package com.example.whisper.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.whisper.data.model.Song
import com.example.whisper.viewmodels.PlayerViewModel

@Composable
internal fun IsiFavorit(
    songs: List<Song>, playerViewModel: PlayerViewModel, query: String, order: UrutanLagu,
    currentSongId: String?, padding: PaddingValues,
    onPlaySong: (Song, List<Song>) -> Unit, onOptions: (Song) -> Unit
) {
    IsiDaftarLaguPustaka(songs, query, order, currentSongId, padding, "Belum ada favorit",
        onPlaySong, onOptions, onRemove = { playerViewModel.toggleFavorite(it) })
}
