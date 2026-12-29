package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.PlaylistActionButtons
import com.example.whisper.ui.components.AksiMenuDetail
import com.example.whisper.ui.components.BarisLaguDetail
import com.example.whisper.ui.components.GayaBarisDetail
import com.example.whisper.ui.components.OpsiLaguDetail
import com.example.whisper.ui.components.PesanDetail
import com.example.whisper.ui.components.PlaylistHeroCover
import com.example.whisper.ui.components.PlaylistTopBar
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.viewmodels.OnlinePlaylistUiState
import com.example.whisper.viewmodels.OnlinePlaylistViewModel

@Composable
fun OnlinePlaylistScreen(
    browseId: String,
    onBack: () -> Unit,
    onPlaySongs: (List<Song>, Int) -> Unit,
    onOpenAddToPlaylist: (Song) -> Unit = {},
    playlistViewModel: OnlinePlaylistViewModel = viewModel()
) {
    val uiState by playlistViewModel.uiState.collectAsStateWithLifecycle()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val listState = rememberLazyListState()
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300
        }
    }

    LaunchedEffect(browseId) {
        playlistViewModel.loadPlaylist(browseId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarPustaka)
    ) {
        when (val state = uiState) {
            is OnlinePlaylistUiState.Memuat -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = TeksPustaka,
                        strokeWidth = 3.dp
                    )
                }

                // Tombol kembali tetap dapat diakses di bagian atas
                PlaylistTopBar(
                    title = "",
                    isCollapsed = false,
                    onBack = onBack
                )
            }

            is OnlinePlaylistUiState.Galat -> {
                PesanDetail(state.pesan, playlistViewModel::cobaLagi,
                    Modifier.fillMaxSize(), judul = "Gagal memuat")

                PlaylistTopBar(
                    title = "",
                    isCollapsed = false,
                    onBack = onBack
                )
            }

            is OnlinePlaylistUiState.Sukses -> {
                val details = state.details
                val songs = details.songs

                // Baris info: "tahun • N lagu" atau "N lagu"
                val infoText = buildString {
                    val parts = mutableListOf<String>()
                    details.year?.let { parts.add(it) }
                    if (songs.isNotEmpty()) parts.add("${songs.size} lagu")
                    append(parts.joinToString(" • "))
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = LocalTinggiDok.current + bottomInset
                    )
                ) {
                    // Item 1: Sampul Penuh Hero bergaya Album
                    item(key = "header_hero") {
                        PlaylistHeroCover(
                            title = details.title,
                            info = infoText,
                            cover = {
                                ThumbnailArt(details.thumbnailUrl, "Sampul daftar putar", Modifier.fillMaxSize(),
                                    RoundedCornerShape(0.dp), GarisPustaka)
                            }
                        )
                    }

                    // Item 2: Baris Tombol Acak & Putar
                    item(key = "header_actions") {
                        PlaylistActionButtons(
                            songsEmpty = songs.isEmpty(),
                            onShuffle = {
                                val shuffled = songs.shuffled()
                                if (shuffled.isNotEmpty()) onPlaySongs(shuffled, 0)
                            },
                            onPlay = {
                                if (songs.isNotEmpty()) onPlaySongs(songs, 0)
                            }
                        )
                    }

                    // Item 3: Daftar Lagu
                    if (songs.isEmpty()) {
                        item(key = "empty_playlist") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tidak ada lagu di daftar putar ini.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        color = RedupPustaka
                                    )
                                )
                            }
                        }
                    } else {
                        itemsIndexed(songs, key = { index, song -> song.id + index }) { index, song ->
                            BarisLaguDetail(song, GayaBarisDetail.Bernomor, nomor = index + 1,
                                onPutar = { onPlaySongs(songs, index) },
                                akhir = { OpsiLaguDetail(20.dp) { onOpenAddToPlaylist(song) } })
                        }
                    }
                }

                // Bilah Atas Melayang (Floating TopBar) di atas LazyColumn
                PlaylistTopBar(
                    title = details.title,
                    isCollapsed = isCollapsed,
                    onBack = onBack,
                    menuActions = listOf(
                        AksiMenuDetail("Segarkan", onClick = playlistViewModel::cobaLagi)
                    )
                )
            }
        }
    }
}
