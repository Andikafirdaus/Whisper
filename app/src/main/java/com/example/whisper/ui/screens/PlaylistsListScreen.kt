package com.example.whisper.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import com.example.whisper.data.local.Playlist
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.Error
import com.example.whisper.ui.theme.Border
import com.example.whisper.ui.theme.Surface
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.viewmodels.PlaylistViewModel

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
