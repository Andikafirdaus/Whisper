package com.example.whisper.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.viewmodels.LibraryUiState
import com.example.whisper.viewmodels.PlayerViewModel
import com.example.whisper.viewmodels.PlaylistViewModel

@Composable
fun LibraryScreen(
    libraryState: LibraryUiState,
    playerViewModel: PlayerViewModel,
    playlistViewModel: PlaylistViewModel,
    requiredPermission: String,
    onPermissionGranted: () -> Unit,
    currentSongId: String?,
    onPlaySong: (Song, List<Song>) -> Unit,
    onOpenAddToPlaylist: (Song) -> Unit,
    onNavigateToPlaylist: (Long) -> Unit,
    onOpenSettings: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf<TabPustaka?>(null) }
    val queries = TabPustaka.entries.map { bagian -> key(bagian) { rememberSaveable { mutableStateOf("") } } }
    val songOrders = TabPustaka.entries.map { bagian ->
        key(bagian) { rememberSaveable { mutableStateOf(UrutanLagu.TERBARU) } }
    }
    var playlistOrder by rememberSaveable { mutableStateOf(UrutanDaftarPutar.TERBARU) }
    val fokus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val bukaTab: (TabPustaka?) -> Unit = {
        fokus.clearFocus()
        keyboard?.hide()
        tab = it
    }
    BackHandler(enabled = tab != null) { bukaTab(null) }
    val bawah = LocalTinggiDok.current + 24.dp + maxOf(
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    )
    val dialogs = remember { DialogDaftarPutarState() }
    val playlists by playlistViewModel.playlists.collectAsState(initial = emptyList())
    val rawFavorites by playerViewModel.getFavorites().collectAsState(initial = emptyList())
    val rawHistory by playerViewModel.historyRepository.getRecent(100).collectAsState(initial = emptyList())

    val context = LocalContext.current
    val favorites = remember(rawFavorites, context) {
        rawFavorites.filter { song ->
            if (!song.videoId.isNullOrBlank()) return@filter true
            val uriStr = song.contentUri ?: return@filter false
            try {
                val uri = android.net.Uri.parse(uriStr)
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
            } catch (e: Exception) {
                false
            }
        }
    }
    val history = remember(rawHistory, context) {
        rawHistory.filter { song ->
            if (!song.videoId.isNullOrBlank()) return@filter true
            val uriStr = song.contentUri ?: return@filter false
            try {
                val uri = android.net.Uri.parse(uriStr)
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
            } catch (e: Exception) {
                false
            }
        }
    }
    val localSongs = if (libraryState is LibraryUiState.Berisi) {
        remember(libraryState.daftar, context) {
            libraryState.daftar.filter { song ->
                if (!song.videoId.isNullOrBlank()) return@filter true
                val uriStr = song.contentUri ?: return@filter false
                try {
                    val uri = android.net.Uri.parse(uriStr)
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
                } catch (e: Exception) {
                    false
                }
            }
        }
    } else {
        emptyList()
    }

    Column(Modifier.fillMaxSize().background(LatarPustaka).statusBarsPadding().padding(top = 8.dp)) {
        val aktif = tab
        if (aktif == null) {
            LazyColumn(contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = bawah)) {
                item {
                    HeaderPustaka(onOpenSettings, onBuat = { dialogs.buat = true })
                    Spacer(Modifier.height(14.dp))
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(TabPustaka.FAVORIT, TabPustaka.DI_HP, TabPustaka.DAFTAR_PUTAR, TabPustaka.RIWAYAT)
                            .chunked(2).forEach { baris ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    baris.forEach { tujuan ->
                                        PintasanPustaka(tujuan, Modifier.weight(1f)) { bukaTab(tujuan) }
                                    }
                                }
                            }
                    }
                }
                if (history.isNotEmpty()) {
                    item {
                        JudulBagianPustaka("Terakhir diputar") { bukaTab(TabPustaka.RIWAYAT) }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(history.take(10)) { song -> KartuRiwayatPustaka(song) { onPlaySong(song, history) } }
                        }
                    }
                }
                if (playlists.isNotEmpty()) {
                    item { JudulBagianPustaka("Daftar putar") { bukaTab(TabPustaka.DAFTAR_PUTAR) } }
                    items(playlists.take(3), key = { it.id }) { playlist ->
                        BarisDaftarPutarPustaka(playlist, playlistViewModel, dialogs) { onNavigateToPlaylist(playlist.id) }
                    }
                }
            }
        } else {
            HeaderPustaka(onOpenSettings, onBuat = { dialogs.buat = true }, Modifier.padding(horizontal = 24.dp))
            val query = queries[aktif.ordinal]
            val order = songOrders[aktif.ordinal]
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(14.dp))
                if (aktif == TabPustaka.DAFTAR_PUTAR) {
                    CariDanUrutPustaka(query.value, { query.value = it }, "Cari daftar putar",
                        UrutanDaftarPutar.entries, playlistOrder, { it.label }, { playlistOrder = it })
                } else {
                    CariDanUrutPustaka(query.value, { query.value = it }, "Cari di pustaka",
                        UrutanLagu.entries, order.value, { it.label }, { order.value = it })
                }
                Spacer(Modifier.height(14.dp))
                SegmenPustaka(aktif) { bukaTab(it) }
            }
            val padding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = bawah)
            key(aktif) {
                when (aktif) {
                    TabPustaka.DI_HP -> IsiLaguDiHP(libraryState, localSongs, requiredPermission, onPermissionGranted,
                        query.value, order.value, currentSongId, padding, onPlaySong, onOpenAddToPlaylist)
                    TabPustaka.FAVORIT -> IsiFavorit(favorites, playerViewModel, query.value, order.value,
                        currentSongId, padding, onPlaySong, onOpenAddToPlaylist)
                    TabPustaka.RIWAYAT -> IsiRiwayat(history, query.value, order.value, currentSongId, padding,
                        onPlaySong, onOpenAddToPlaylist)
                    TabPustaka.DAFTAR_PUTAR -> IsiDaftarPutar(playlists, favorites.size, playlistViewModel, dialogs,
                        query.value, playlistOrder, padding, onNavigateToPlaylist, { bukaTab(TabPustaka.FAVORIT) })
                }
            }
        }
    }
    DialogDaftarPutar(playlistViewModel, dialogs)
}
