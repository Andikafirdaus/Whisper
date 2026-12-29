package com.example.whisper.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LibraryStateView
import com.example.whisper.viewmodels.LibraryUiState

@Composable
internal fun IsiLaguDiHP(
    state: LibraryUiState, songs: List<Song>, requiredPermission: String, onPermissionGranted: () -> Unit,
    query: String, order: UrutanLagu, currentSongId: String?, padding: PaddingValues,
    onPlaySong: (Song, List<Song>) -> Unit, onOptions: (Song) -> Unit
) {
    if (state is LibraryUiState.Berisi) {
        IsiDaftarLaguPustaka(songs, query, order, currentSongId, padding,
            "Tidak ada lagu di penyimpanan perangkat", onPlaySong, onOptions)
    } else {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            LibraryStateView(state = state, requiredPermission = requiredPermission, onPermissionGranted = onPermissionGranted)
        }
    }
}
