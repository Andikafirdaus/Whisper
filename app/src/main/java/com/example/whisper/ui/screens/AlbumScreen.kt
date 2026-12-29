package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.AksiMenuDetail
import com.example.whisper.ui.components.BarisLaguDetail
import com.example.whisper.ui.components.GayaBarisDetail
import com.example.whisper.ui.components.OpsiLaguDetail
import com.example.whisper.ui.components.PesanDetail
import com.example.whisper.ui.components.PlaylistActionButtons
import com.example.whisper.ui.components.PlaylistHeroCover
import com.example.whisper.ui.components.PlaylistTopBar
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.viewmodels.AlbumUiState
import com.example.whisper.viewmodels.AlbumViewModel

@Composable
fun AlbumScreen(
    browseId: String,
    onBack: () -> Unit,
    onPlaySongs: (List<Song>, Int) -> Unit,
    onNavigateToArtist: (String) -> Unit = {},
    onOpenAddToPlaylist: (Song) -> Unit = {},
    albumViewModel: AlbumViewModel = viewModel()
) {
    val uiState by albumViewModel.uiState.collectAsStateWithLifecycle()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()

    LaunchedEffect(browseId) {
        albumViewModel.loadAlbum(browseId)
    }

    // Animasi deteksi scroll untuk TopBar
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarPustaka)
    ) {
        when (val state = uiState) {
            is AlbumUiState.Memuat -> {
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
            }

            is AlbumUiState.Galat -> {
                PesanDetail(state.pesan, albumViewModel::cobaLagi, Modifier.fillMaxSize())
            }

            is AlbumUiState.Sukses -> {
                val album = state.album

                // BUG FIX 1: Jika API gagal kasih nama artis, ambil dari lagu pertama
                val displayArtist = if (album.artist == "Artis tidak diketahui" || album.artist.isBlank()) {
                    album.songs.firstOrNull()?.artist ?: album.artist
                } else {
                    album.artist
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = LocalTinggiDok.current + bottomInset
                    )
                ) {
                    item(key = "header_hero") {
                        PlaylistHeroCover(
                            title = album.title,
                            metadata = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(displayArtist, Modifier.weight(1f, fill = false)
                                        .clickable(enabled = album.artistBrowseId != null) {
                                            album.artistBrowseId?.let(onNavigateToArtist)
                                        }, color = TeksPustaka, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val tahun = album.year?.takeIf { it.isNotBlank() }
                                    Text(if (tahun == null) " • Album" else " • Album • $tahun",
                                        color = RedupPustaka, fontSize = 14.sp)
                                }
                            }
                        ) {
                            ThumbnailArt(album.thumbnailUrl, "Sampul album", Modifier.fillMaxSize(),
                                RoundedCornerShape(0.dp), GarisPustaka)
                        }
                    }
                    item(key = "header_actions") {
                        PlaylistActionButtons(album.songs.isEmpty(),
                            onShuffle = { onPlaySongs(album.songs.shuffled(), 0) },
                            onPlay = { onPlaySongs(album.songs, 0) })
                    }

                    if (album.songs.isEmpty()) {
                        item {
                            PesanDetail("Daftar lagu tidak tersedia", albumViewModel::cobaLagi,
                                Modifier.fillMaxWidth())
                        }
                    } else {
                        itemsIndexed(album.songs, key = { index, song -> song.id + index }) { index, song ->
                            BarisLaguDetail(song, GayaBarisDetail.Bernomor, nomor = index + 1,
                                onPutar = { onPlaySongs(album.songs, index) },
                                akhir = { OpsiLaguDetail(20.dp) { onOpenAddToPlaylist(song) } })
                        }
                    }
                }
            }
        }

        PlaylistTopBar(
            title = (uiState as? AlbumUiState.Sukses)?.album?.title.orEmpty(),
            isCollapsed = isCollapsed,
            onBack = onBack,
            menuActions = listOf(AksiMenuDetail("Segarkan", onClick = albumViewModel::cobaLagi)),
            menuLabel = "Opsi album"
        )
    }
}
