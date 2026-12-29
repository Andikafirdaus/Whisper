package com.example.whisper.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.local.Playlist
import com.example.whisper.data.local.getSongKey
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.theme.DarkAppColors
import com.example.whisper.ui.components.AksiMenuDetail
import com.example.whisper.ui.components.BarisLaguDetail
import com.example.whisper.ui.components.GayaBarisDetail
import com.example.whisper.ui.components.IkonDetail
import com.example.whisper.ui.components.OpsiLaguDetail
import com.example.whisper.ui.components.TombolKapsulDetail
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.PlaylistActionButtons
import com.example.whisper.ui.components.PlaylistCollageCover
import com.example.whisper.ui.components.PlaylistHeroCover
import com.example.whisper.ui.components.PlaylistTopBar
import com.example.whisper.viewmodels.PlayerViewModel
import com.example.whisper.viewmodels.PlaylistViewModel
import com.example.whisper.viewmodels.RekomendasiPlaylistStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun PlaylistScreen(
    playlistId: Long,
    playlistViewModel: PlaylistViewModel,
    onBack: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onOpenAddToPlaylist: (Song) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Kunci lagu yang sedang diputar dibaca SEKALI di sini; derivedStateOf membuat layar
    // hanya disusun ulang saat lagunya ganti, bukan di setiap tik progres.
    val playerViewModel: PlayerViewModel = viewModel()
    val playerState by playerViewModel.uiState.collectAsState()
    val currentSongKey by remember {
        derivedStateOf { playerState.currentSong?.getSongKey() }
    }

    var playlist by remember { mutableStateOf<Playlist?>(null) }
    val rawSongs by playlistViewModel.getSongsForPlaylist(playlistId).collectAsState(initial = emptyList())

    // Filter lagu lokal yang filenya masih tersedia di perangkat
    val songs = remember(rawSongs, context) {
        filterAvailableSongs(context, rawSongs)
    }

    // Kunci lagu yang sudah ada di playlist untuk rekomendasi
    val existingSongKeys = remember(songs) {
        songs.map { it.getSongKey() }.toSet()
    }

    // State bagian rekomendasi dari ViewModel
    val rekomendasiState by playlistViewModel.rekomendasiState.collectAsState()

    // Ambil data playlist
    LaunchedEffect(playlistId) {
        playlist = playlistViewModel.getPlaylistById(playlistId)
    }

    // Muat rekomendasi pertama kali saat playlist sudah ada isinya
    LaunchedEffect(playlistId, songs.isNotEmpty()) {
        if (songs.isNotEmpty()) {
            playlistViewModel.muatRekomendasi(playlistId)
        }
    }

    // Pemilih gambar sampul dari galeri
    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val path = salinGambarKeInternal(context, uri, playlistId)
            if (path != null) {
                playlistViewModel.simpanSampul(playlistId, path)
                playlist = playlist?.copy(coverUri = path)
            }
        }
    }

    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    val adaSampulCustom = !playlist?.coverUri.isNullOrBlank()

    val listState = rememberLazyListState()

    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300
        }
    }

    val infoText = ringkasanDaftarPutar(songs.size, songs.sumOf { it.durationMs })

    val playlistTitle = playlist?.name ?: "Daftar Putar"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarPustaka)
    ) {
        // ── Konten Daftar Lagu dengan Header Bergaya Album ──────────────────
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = LocalTinggiDok.current + bottomInset
            )
        ) {
            // ── Item 1: Sampul Full-Width Bergaya Album ──
            item(key = "header_hero") {
                PlaylistHeroCover(
                    title = playlistTitle,
                    info = infoText,
                    cover = {
                        PlaylistCollageCover(
                            coverUri = playlist?.coverUri,
                            songs = songs,
                            modifier = Modifier.fillMaxSize(),
                            gayaDetail = true
                        )
                    }
                )
            }

            // ── Item 2: Baris Tombol Acak & Putar Bergaya Album ──
            item(key = "header_actions") {
                PlaylistActionButtons(
                    songsEmpty = songs.isEmpty(),
                    onShuffle = {
                        val shuffled = songs.shuffled()
                        shuffled.firstOrNull()?.let { onPlaySong(it, shuffled) }
                    },
                    onPlay = {
                        songs.firstOrNull()?.let { onPlaySong(it, songs) }
                    }
                )
            }

            // ── Item 3: Daftar Lagu ──
            if (songs.isEmpty()) {
                item(key = "empty_playlist") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Daftar putar ini masih kosong",
                            fontSize = 14.sp,
                            color = RedupPustaka
                        )
                    }
                }
            } else {
                itemsIndexed(songs, key = { index, song ->
                    (song.id.ifBlank { song.videoId ?: "$index" }) + "_$index"
                }) { _, song ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        PlaylistSongRow(
                            song = song,
                            isCurrentlyPlaying = currentSongKey != null &&
                                    currentSongKey == song.getSongKey(),
                            onClick = { onPlaySong(song, songs) },
                            onRemove = {
                                playlistViewModel.removeSongFromPlaylist(playlistId, song)
                            },
                            onOpenAddToPlaylist = { onOpenAddToPlaylist(song) }
                        )
                    }
                }
            }

            // ── Bagian: Rekomendasi untuk daftar putar ini ────────────────
            if (songs.isNotEmpty() && rekomendasiState != null) {
                val rekState = rekomendasiState!!
                when (rekState.status) {
                    RekomendasiPlaylistStatus.BERISI -> {
                        if (rekState.songs.isNotEmpty()) {
                            item(key = "rekom_header") {
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    RekomendasiHeader(
                                        isLoading = false,
                                        pesan = null,
                                        onRefresh = {
                                            playlistViewModel.segarkanRekomendasi(playlistId)
                                        }
                                    )
                                }
                            }
                            items(
                                items = rekState.songs,
                                key = { "rekom_${it.getSongKey()}" }
                            ) { song ->
                                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                    RekomendasiSongRow(
                                        song = song,
                                        isAdded = song.getSongKey() in existingSongKeys,
                                        onClick = { onPlaySong(song, rekState.songs) },
                                        onAdd = {
                                            playlistViewModel.tambahDariRekomendasi(playlistId, song)
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                    RekomendasiPlaylistStatus.MEMUAT -> {
                        item(key = "rekom_header") {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                RekomendasiHeader(
                                    isLoading = true,
                                    pesan = null,
                                    onRefresh = {}
                                )
                            }
                        }
                    }
                    RekomendasiPlaylistStatus.GALAT -> {
                        item(key = "rekom_header") {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                RekomendasiHeader(
                                    isLoading = false,
                                    pesan = rekState.pesan ?: "Rekomendasi tidak tersedia",
                                    onRefresh = {
                                        playlistViewModel.segarkanRekomendasi(playlistId)
                                    }
                                )
                            }
                        }
                    }
                    RekomendasiPlaylistStatus.KOSONG -> {
                        // Bagian disembunyikan bila tidak ada rekomendasi.
                    }
                }
            }
        }

        // ── Top Bar Melayang Bergaya Album (Back & More) ────────────────────
        PlaylistTopBar(
            title = playlistTitle,
            isCollapsed = isCollapsed,
            onBack = onBack,
            menuActions = buildList {
                add(AksiMenuDetail("Ganti sampul") { coverPicker.launch("image/*") })
                if (adaSampulCustom) {
                    add(AksiMenuDetail("Hapus sampul") {
                        playlistViewModel.hapusSampul(playlistId)
                        playlist = playlist?.copy(coverUri = null)
                    })
                }
                add(AksiMenuDetail("Ganti nama") {
                    newName = playlist?.name.orEmpty()
                    showRenameDialog = true
                })
                add(AksiMenuDetail("Hapus daftar putar", destruktif = true) { showDeleteDialog = true })
            }
        )
    }

    if (showRenameDialog && playlist != null) {
        DialogDaftarPutar("Ganti nama daftar putar", "Simpan",
            onDismiss = { showRenameDialog = false },
            onConfirm = {
                val trimmed = newName.trim()
                if (trimmed.isNotEmpty()) {
                    playlist?.let {
                        playlistViewModel.renamePlaylist(it, trimmed)
                        playlist = it.copy(name = trimmed)
                    }
                    showRenameDialog = false
                }
            }) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 21.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TeksPustaka,
                    unfocusedTextColor = TeksPustaka,
                    focusedContainerColor = LatarPustaka,
                    unfocusedContainerColor = LatarPustaka,
                    focusedBorderColor = GarisPustaka,
                    unfocusedBorderColor = GarisPustaka,
                    cursorColor = TeksPustaka
                )
            )
        }
    }

    if (showDeleteDialog && playlist != null) {
        DialogDaftarPutar("Hapus daftar putar?", "Hapus",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                playlist?.let { playlistViewModel.deletePlaylist(it) }
                showDeleteDialog = false
                onBack()
            }) {
            Text("Daftar putar \"${playlist?.name}\" akan dihapus secara permanen.",
                color = RedupPustaka, fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}

@Composable
private fun DialogDaftarPutar(
    judul: String,
    konfirmasi: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isi: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val bentuk = RoundedCornerShape(24.dp)
        Column(
            Modifier.fillMaxWidth().background(KartuPustaka, bentuk).border(1.dp, GarisPustaka, bentuk)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(judul, color = TeksPustaka, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            isi()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) {
                    Text("Batal", color = RedupPustaka, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                TombolKapsulDetail(konfirmasi, onConfirm)
            }
        }
    }
}

@Composable
private fun PlaylistSongRow(
    song: Song,
    isCurrentlyPlaying: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onOpenAddToPlaylist: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    BarisLaguDetail(song, GayaBarisDetail.Lokal, onPutar = onClick, sedangDiputar = isCurrentlyPlaying) {
        Box {
            OpsiLaguDetail(18.dp) { showMenu = true }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                containerColor = KartuPustaka
            ) {
                DropdownMenuItem(
                    text = { Text("Tambah ke daftar putar lain", color = TeksPustaka) },
                    onClick = {
                        showMenu = false
                        onOpenAddToPlaylist()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus dari daftar putar ini", color = DarkAppColors.error) },
                    onClick = {
                        showMenu = false
                        onRemove()
                    }
                )
            }
        }
    }
}

@Composable
private fun RekomendasiHeader(
    isLoading: Boolean,
    pesan: String?,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Rekomendasi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TeksPustaka,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = TeksPustaka,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Muat rekomendasi lain",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TeksPustaka,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onRefresh() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        if (!pesan.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pesan,
                fontSize = 12.sp,
                color = RedupPustaka,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RekomendasiSongRow(
    song: Song,
    isAdded: Boolean,
    onClick: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KartuPustaka)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(
            song = song,
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(8.dp),
            sizeDp = 46.dp,
            fallbackColor = GarisPustaka
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TeksPustaka,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                fontSize = 12.sp,
                color = RedupPustaka,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isAdded) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IkonDetail.Centang,
                    contentDescription = "Sudah ditambahkan ke daftar putar",
                    tint = HijauStatusOnline,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            IconButton(onClick = onAdd, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = IkonDetail.Tambah,
                    contentDescription = "Tambahkan ke daftar putar",
                    tint = TeksPustaka,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun filterAvailableSongs(context: Context, songs: List<Song>): List<Song> {
    return songs.filter { song ->
        if (!song.videoId.isNullOrBlank()) return@filter true
        val uriStr = song.contentUri ?: return@filter false
        try {
            val uri = Uri.parse(uriStr)
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
        } catch (e: Exception) {
            false
        }
    }
}

private suspend fun salinGambarKeInternal(
    context: Context,
    uri: Uri,
    playlistId: Long
): String? = withContext(Dispatchers.IO) {
    try {
        val dir = File(context.filesDir, "covers")
        if (!dir.exists()) dir.mkdirs()

        val target = File(dir, "playlist_${playlistId}_${System.currentTimeMillis()}.jpg")

        val original = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return@withContext null

        val maxDim = 800
        val scale = minOf(
            maxDim.toFloat() / original.width,
            maxDim.toFloat() / original.height,
            1f
        )
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            ).also { original.recycle() }
        } else {
            original
        }

        FileOutputStream(target).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        finalBitmap.recycle()

        target.absolutePath
    } catch (e: Exception) {
        null
    }
}
