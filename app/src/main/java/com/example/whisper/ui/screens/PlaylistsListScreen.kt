package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.local.Playlist
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.SearchBarField
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.Error
import com.example.whisper.ui.theme.Background
import com.example.whisper.ui.theme.Border
import com.example.whisper.ui.theme.Surface
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.viewmodels.PlaylistViewModel

@Composable
fun PlaylistsListScreen(
    playlistViewModel: PlaylistViewModel,
    onNavigateToPlaylist: (Long) -> Unit,
    onBack: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imePadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val playlists by playlistViewModel.playlists.collectAsState(initial = emptyList())
    val dialogs = remember { DialogDaftarPutarState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = AppIcons.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimary
                )
            }
            Text(
                text = "Daftar putar",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        SearchBarField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            onSearch = { keyboardController?.hide() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            showClearButton = true,
            onClear = { searchQuery = "" }
        )

        IsiDaftarPutar(
            playlists, null, playlistViewModel, dialogs, searchQuery, UrutanDaftarPutar.TERBARU,
            PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = LocalTinggiDok.current + bottomInset + imePadding),
            onNavigateToPlaylist
        )
    }

    DialogDaftarPutar(playlistViewModel, dialogs)
}

internal class DialogDaftarPutarState {
    var buat by mutableStateOf(false)
    var ubahNama by mutableStateOf<Playlist?>(null)
    var hapus by mutableStateOf<Playlist?>(null)
}

@Composable
internal fun DialogDaftarPutar(playlistViewModel: PlaylistViewModel, dialogs: DialogDaftarPutarState) {
    if (dialogs.buat) {
        var nameInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialogs.buat = false },
            containerColor = Surface,
            title = {
                Text(
                    text = "Daftar putar baru",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                )
            },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = {
                        Text("Nama daftar putar", color = TextSecondary)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = Accent
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            playlistViewModel.createPlaylist(nameInput)
                            dialogs.buat = false
                        }
                    }
                ) {
                    Text("Buat", color = Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.buat = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    dialogs.ubahNama?.let { playlist ->
        var nameInput by remember { mutableStateOf(playlist.name) }
        AlertDialog(
            onDismissRequest = { dialogs.ubahNama = null },
            containerColor = Surface,
            title = {
                Text(
                    text = "Ubah nama",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                )
            },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = Accent
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            playlistViewModel.renamePlaylist(playlist, nameInput)
                            dialogs.ubahNama = null
                        }
                    }
                ) {
                    Text("Simpan", color = Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.ubahNama = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    dialogs.hapus?.let { playlist ->
        AlertDialog(
            onDismissRequest = { dialogs.hapus = null },
            containerColor = Surface,
            title = {
                Text(
                    text = "Hapus daftar putar?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                )
            },
            text = {
                Text(
                    text = "\"${playlist.name}\" akan dihapus permanen.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        playlistViewModel.deletePlaylist(playlist)
                        dialogs.hapus = null
                    }
                ) {
                    Text("Hapus", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.hapus = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}
