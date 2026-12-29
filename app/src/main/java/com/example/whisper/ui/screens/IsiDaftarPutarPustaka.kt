package com.example.whisper.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.whisper.data.local.Playlist
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.PlaylistCollageCover
import com.example.whisper.viewmodels.PlaylistViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun IsiDaftarPutar(
    playlists: List<Playlist>, jumlahFavorit: Int?, viewModel: PlaylistViewModel, dialogs: DialogDaftarPutarState,
    query: String, order: UrutanDaftarPutar, padding: PaddingValues, onOpen: (Long) -> Unit, onFavorit: () -> Unit = {}
) {
    val filtered = remember(playlists, query) { saringDaftarPutar(playlists, query) }
    val aliranJumlah = remember(filtered, order, viewModel) {
        if (order != UrutanDaftarPutar.JUMLAH_LAGU || filtered.isEmpty()) flowOf(emptyMap()) else {
            combine(filtered.map { viewModel.getSongsForPlaylist(it.id) }) { rows ->
                filtered.indices.associate { i -> filtered[i].id to rows[i].size }
            }
        }
    }
    val jumlah by key(aliranJumlah) { aliranJumlah.collectAsState(initial = emptyMap()) }
    val daftar = remember(filtered, order, jumlah) { urutkanDaftarPutar(filtered, order, jumlah) }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize(), contentPadding = padding,
        verticalArrangement = Arrangement.spacedBy(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (jumlahFavorit != null) {
            item(key = "favorit") {
                KartuDaftarPutar("Disukai", "$jumlahFavorit lagu", onClick = onFavorit) {
                    Box(Modifier.fillMaxSize().background(KartuPustaka).border(1.dp, GarisPustaka, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center) { IkonPustaka(IkonPustaka.HATI, 44.dp, isi = true) }
                }
            }
        }
        items(daftar, key = { it.id }) { playlist ->
            val songs = laguDaftarPutar(playlist, viewModel)
            var menu by remember { mutableStateOf(false) }
            Box {
                KartuDaftarPutar(playlist.name, "${songs.size} lagu", onClick = { onOpen(playlist.id) },
                    onLongClick = { menu = true }) { SampulDaftarPutar(playlist, songs, Modifier.fillMaxSize()) }
                MenuDaftarPutar(menu, { menu = false }, playlist, dialogs)
            }
        }
        item(key = "baru") {
            KartuDaftarPutar("Daftar putar baru", "Buat sendiri", onClick = { dialogs.buat = true }) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 1.5.dp.toPx()
                    drawRoundRect(Color(0xFF3A3A41), topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke), cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
                }
                IkonPustaka(IkonPustaka.PLUS, 36.dp, RedupPustaka)
            }
        }
        if (daftar.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            TeksKosongPustaka(if (query.isBlank()) "Belum ada daftar putar." else "Tidak ada hasil untuk '${query.trim()}'")
        }
    }
}

@Composable
internal fun BarisDaftarPutarPustaka(
    playlist: Playlist, viewModel: PlaylistViewModel, dialogs: DialogDaftarPutarState, onClick: () -> Unit
) {
    val songs = laguDaftarPutar(playlist, viewModel)
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(10.dp))
        .combinedClickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        SampulDaftarPutar(playlist, songs, Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)))
        Column(Modifier.weight(1f)) { InfoBarisPustaka(playlist.name, "${songs.size} lagu") }
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(44.dp)) {
                Icon(AppIcons.MoreVert, "Opsi daftar putar", Modifier.size(22.dp), tint = RedupPustaka)
            }
            MenuDaftarPutar(menu, { menu = false }, playlist, dialogs)
        }
    }
}

@Composable
private fun laguDaftarPutar(playlist: Playlist, viewModel: PlaylistViewModel): List<Song> {
    val flow = remember(playlist.id, viewModel) { viewModel.getSongsForPlaylist(playlist.id) }
    return flow.collectAsState(initial = emptyList()).value
}

@Composable
private fun SampulDaftarPutar(playlist: Playlist, songs: List<Song>, modifier: Modifier) {
    PlaylistCollageCover(playlist.coverUri, songs, modifier, jarak = 2.dp, warnaKosong = GarisPustaka)
}

@Composable
private fun KartuDaftarPutar(
    judul: String, detail: String, onClick: () -> Unit, onLongClick: (() -> Unit)? = null,
    cover: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).combinedClickable(
        role = Role.Button, onClick = onClick, onLongClick = onLongClick,
        onLongClickLabel = if (onLongClick != null) "Opsi daftar putar" else null
    )) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            cover()
        }
        Spacer(Modifier.height(8.dp))
        InfoBarisPustaka(judul, detail, ukuranDetail = 12)
    }
}

@Composable
private fun MenuDaftarPutar(
    expanded: Boolean, onDismiss: () -> Unit, playlist: Playlist, dialogs: DialogDaftarPutarState
) {
    DropdownMenu(expanded, onDismiss, containerColor = KartuPustaka) {
        DropdownMenuItem(text = { Text("Ubah nama", color = TeksPustaka) }, onClick = {
            onDismiss()
            dialogs.ubahNama = playlist
        })
        DropdownMenuItem(text = { Text("Hapus", color = TeksPustaka) }, onClick = {
            onDismiss()
            dialogs.hapus = playlist
        })
    }
}
