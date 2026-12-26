package com.example.whisper.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.ArtistSearchResult
import com.example.whisper.data.model.MoodData
import com.example.whisper.data.model.Song
import com.example.whisper.data.model.TopResult
import com.example.whisper.data.model.TopResultType
import com.example.whisper.data.remote.ArtistArtworkApi
import com.example.whisper.data.remote.YouTubeMusicApi
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.IkonCari
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.ui.theme.*
import com.example.whisper.viewmodels.OnlineSearchCategory
import com.example.whisper.viewmodels.OnlineSearchUiState
import com.example.whisper.viewmodels.OnlineSearchViewModel

@Composable
fun SearchScreen(
    initialMood: String? = null,
    onMoodConsumed: () -> Unit = {},
    onPlaySong: (Song, List<Song>) -> Unit = { _, _ -> },
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onOpenAddToPlaylist: (Song) -> Unit = {},
    onMoodSelected: (String) -> Unit = {},
    onlineSearchViewModel: OnlineSearchViewModel = viewModel(),
    rekomendasi: List<Song> = emptyList()
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeInset = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    var aktif by rememberSaveable { mutableStateOf(false) }
    var sudahMencari by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    var showMoodBrowse by rememberSaveable { mutableStateOf(false) }
    val tampilan = tentukanTampilanCari(aktif, searchQuery, aktif && !sudahMencari, sudahMencari)
    val searchHistory by onlineSearchViewModel.searchHistory.collectAsStateWithLifecycle()
    val suggestions by onlineSearchViewModel.suggestions.collectAsStateWithLifecycle()
    val isSuggestionsLoading by onlineSearchViewModel.isSuggestionsLoading.collectAsStateWithLifecycle()
    val onlineState by onlineSearchViewModel.uiState.collectAsStateWithLifecycle()
    val selectedCategory by onlineSearchViewModel.selectedCategory.collectAsStateWithLifecycle()
    val rekomendasiSiapPutar = remember(rekomendasi) {
        rekomendasi.filter { !it.videoId.isNullOrBlank() || !it.contentUri.isNullOrBlank() }
    }
    val benihArtis = rekomendasiSiapPutar.firstNotNullOfOrNull { it.artistBrowseId?.takeIf { id -> id.startsWith("UC") } }
    val artis by produceState(emptyList(), benihArtis) {
        value = emptyList()
        if (benihArtis != null) {
            value = YouTubeMusicApi.browseArtist(benihArtis).getOrNull()?.similarArtists.orEmpty()
        }
    }

    fun ketik(kueri: String) {
        searchQuery = kueri
        sudahMencari = false
        onlineSearchViewModel.onTypingChanged(kueri)
    }

    fun cari(kueri: String) {
        if (kueri.isBlank()) return
        searchQuery = kueri.trim()
        sudahMencari = true
        aktif = true
        focusManager.clearFocus()
        keyboard?.hide()
        onlineSearchViewModel.executeSearch(searchQuery)
    }

    fun batal() {
        aktif = false
        sudahMencari = false
        searchQuery = ""
        focusManager.clearFocus()
        keyboard?.hide()
        onlineSearchViewModel.clearSearchResults()
    }

    BackHandler(enabled = aktif, onBack = ::batal)
    LaunchedEffect(initialMood) {
        if (!initialMood.isNullOrBlank()) {
            cari(initialMood)
            onMoodConsumed()
        }
    }
    LaunchedEffect(aktif) {
        if (aktif && !sudahMencari) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }
    LaunchedEffect(tampilan, selectedCategory) {
        listState.scrollToItem(0)
    }

    // Dialog konfirmasi hapus semua riwayat
    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = {
                Text(
                    text = "Hapus Riwayat Pencarian",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus semua riwayat pencarian?",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onlineSearchViewModel.clearAllHistory()
                        showClearAllConfirm = false
                    }
                ) {
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Error
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearAllConfirm = false }
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = TextSecondary
                        )
                    )
                }
            },
            containerColor = KartuCari,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(Modifier.fillMaxSize().background(LatarCari).statusBarsPadding()) {
        if (aktif) {
            KolomCari(searchQuery, focusRequester, ::ketik, { cari(searchQuery) }, ::batal)
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LocalTinggiDok.current + maxOf(bottomInset, imeInset))
        ) {
            when (tampilan) {
                TampilanCari.Jelajah -> {
                    item("kolom_cari") { TombolKolomCari { aktif = true } }
                    bagianJelajah(rekomendasiSiapPutar, searchHistory, ::cari, onPlaySong)
                    artisUntukmu(artis, onNavigateToArtist)
                    item("jelajah_playlist_suasana") {
                        TextButton(onClick = { showMoodBrowse = true }, modifier = Modifier.padding(start = 16.dp, top = 12.dp)) {
                            Text("Jelajah playlist suasana", color = RedupCari)
                        }
                    }
                }
                TampilanCari.Fokus -> {
                    if (searchHistory.isNotEmpty()) {
                        item("judul_riwayat_fokus") {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Terakhir dicari", Modifier.weight(1f), color = TeksCari, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { showClearAllConfirm = true }) {
                                    Text("Hapus semua", color = RedupCari, fontSize = 13.sp)
                                }
                            }
                        }
                        items(searchHistory, key = { "riwayat_$it" }) { kueri ->
                            BarisRiwayatCari(kueri, { cari(kueri) }, { onlineSearchViewModel.deleteHistory(kueri) })
                        }
                    }
                    item("cari_cepat") { CariCepat(::cari) }
                }
                TampilanCari.Saran -> {
                    items(suggestions.distinct(), key = { "saran_$it" }) { saran ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 48.dp)
                                .clickable { cari(saran) },
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(IkonCari.Cari, null, Modifier.size(18.dp), tint = RedupCari)
                            Text(saran, Modifier.weight(1f), color = TeksCari, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            IconButton(onClick = { ketik(saran) }) {
                                Icon(AppIcons.NorthWest, "Masukkan saran ke kolom pencarian", Modifier.size(18.dp), tint = RedupCari)
                            }
                        }
                    }
                    if (!isSuggestionsLoading && suggestions.isEmpty() && searchHistory.isNotEmpty()) {
                        val cocok = searchHistory.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
                        item("judul_riwayat_saran") { JudulCari("Terakhir dicari") }
                        items(cocok.ifEmpty { searchHistory }, key = { "riwayat_saran_$it" }) { kueri ->
                            BarisRiwayatCari(kueri, { cari(kueri) }, { onlineSearchViewModel.deleteHistory(kueri) })
                        }
                    }
                    if (isSuggestionsLoading) {
                        item("memuat_saran") {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(24.dp), color = RedupCari, strokeWidth = 2.dp)
                            }
                        }
                    }
                }
                TampilanCari.Hasil -> {
                    item("kategori_hasil") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(OnlineSearchCategory.entries) { kategori ->
                                SearchCategoryChip(kategori.label, kategori == selectedCategory) {
                                    onlineSearchViewModel.setCategory(kategori)
                                }
                            }
                        }
                    }
                    when (val state = onlineState) {
                        is OnlineSearchUiState.Kosong -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 96.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Ketik judul lagu, artis, atau album",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = TextMuted
                                        )
                                    )
                                }
                            }
                        }
                        is OnlineSearchUiState.Memuat -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 96.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = Accent,
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }
                        }
                        is OnlineSearchUiState.TidakAda -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 96.dp, start = 16.dp, end = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Tidak ada hasil untuk \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = TextMuted
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        is OnlineSearchUiState.Galat -> {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 80.dp, start = 16.dp, end = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = state.pesan,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = TextSecondary
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SurfaceHigh)
                                            .clickable { onlineSearchViewModel.cobaLagi() }
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Coba lagi",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Accent
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        is OnlineSearchUiState.BerisiSemua -> {
                            val hasil = state.hasil

                            hasil.topResult?.let { top ->
                                item(key = "semua_top_result_${top.type}_${top.id}") {
                                    TopResultCard(
                                        topResult = top,
                                        onPlaySong = onPlaySong,
                                        onNavigateToArtist = onNavigateToArtist,
                                        onNavigateToAlbum = onNavigateToAlbum,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }

                                if (top.type == TopResultType.ARTIS && top.popularSongs.isNotEmpty()) {
                                    item(key = "semua_header_lagu_populer") {
                                        Text(
                                            text = "Lagu populer",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            ),
                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
                                        )
                                    }

                                    val popularList = top.popularSongs.take(4)
                                    items(popularList, key = { "populer_${it.id}" }) { popSong ->
                                        TrackRowItem(
                                            song = popSong,
                                            // Lagu populer: lagu diketuk dulu, lalu radio lagu serupa (SINGLE_ONLINE).
                                            onClick = { onPlaySong(popSong, emptyList()) },
                                            onMoreClick = { onOpenAddToPlaylist(popSong) },
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }

                            if (hasil.songs.isNotEmpty()) {
                                item(key = "semua_header_lagu") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Lagu",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        )
                                        Text(
                                            text = "Lihat semua",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Accent
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onlineSearchViewModel.setCategory(OnlineSearchCategory.LAGU) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                items(hasil.songs.take(4), key = { "semua_song_${it.id}" }) { song ->
                                    TrackRowItem(
                                        song = song,
                                        onClick = { onPlaySong(song, emptyList()) },
                                        onMoreClick = { onOpenAddToPlaylist(song) },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }

                            if (hasil.artists.isNotEmpty()) {
                                item(key = "semua_header_artis") {
                                    Text(
                                        text = "Artis",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        ),
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)
                                    )
                                }

                                item(key = "semua_row_artis") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        items(hasil.artists, key = { "semua_art_${it.browseId}" }) { artist ->
                                            ArtistCircularItem(
                                                artist = artist,
                                                onClick = { onNavigateToArtist(artist.browseId) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (hasil.videos.isNotEmpty()) {
                                item("semua_header_video") {
                                    HeaderVideoCari { onlineSearchViewModel.setCategory(OnlineSearchCategory.VIDEO) }
                                }
                                item("semua_row_video") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 24.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(hasil.videos, key = { it.id }) { video ->
                                            KartuVideoCari(video, { onPlaySong(video, emptyList()) }, { onOpenAddToPlaylist(video) })
                                        }
                                    }
                                }
                            }

                            if (hasil.albums.isNotEmpty()) {
                                item(key = "semua_header_album") { JudulCari("Album") }

                                item(key = "semua_row_album") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        items(hasil.albums, key = { "semua_alb_${it.browseId}" }) { album ->
                                            KartuAlbumCari(
                                                album = album,
                                                onClick = { onNavigateToAlbum(album.browseId) }
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "semua_bottom_spacer") {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                        is OnlineSearchUiState.Berisi -> {
                            items(state.daftar, key = { it.id }) { song ->
                                TrackRowItem(
                                    song = song,
                                    // Tab Lagu: lagu diketuk dulu, lalu radio lagu serupa (SINGLE_ONLINE).
                                    // Daftar hasil pencarian TIDAK dijadikan antrean.
                                    onClick = { onPlaySong(song, emptyList()) },
                                    onMoreClick = { onOpenAddToPlaylist(song) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                        is OnlineSearchUiState.BerisiVideo -> {
                            items(state.daftar, key = { it.id }) { video ->
                                TrackRowItem(
                                    song = video,
                                    onClick = { onPlaySong(video, emptyList()) },
                                    onMoreClick = { onOpenAddToPlaylist(video) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    wideThumbnail = true
                                )
                            }
                        }
                        is OnlineSearchUiState.BerisiArtis -> {
                            items(state.daftar, key = { it.browseId }) { artist ->
                                ArtistRowItem(
                                    artist = artist,
                                    onClick = { onNavigateToArtist(artist.browseId) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                        is OnlineSearchUiState.BerisiAlbum -> {
                            items(state.daftar, key = { it.browseId }) { album ->
                                AlbumRowItem(
                                    album = album,
                                    onClick = { onNavigateToAlbum(album.browseId) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showMoodBrowse) {
        AlertDialog(
            onDismissRequest = { showMoodBrowse = false },
            title = { Text("Jelajah playlist suasana", color = TeksCari) },
            text = {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(MoodData.moods, key = { it.id }) { mood ->
                        TextButton(onClick = {
                            showMoodBrowse = false
                            onMoodSelected(mood.title)
                        }, modifier = Modifier.fillMaxWidth()) { Text(mood.title, color = TeksCari) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMoodBrowse = false }) { Text("Tutup", color = TeksCari) } },
            containerColor = KartuCari
        )
    }
}

@Composable
private fun ArtistRowItem(artist: ArtistSearchResult, onClick: () -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(artist.browseId) {
        ArtistArtworkApi.prefetch(artist.name)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ThumbnailArt(
            thumbnailUrl = artist.thumbnailUrl,
            contentDescription = "Foto ${artist.name}",
            modifier = Modifier.size(52.dp),
            shape = CircleShape
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Artis",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = TextSecondary
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AlbumRowItem(album: AlbumSearchResult, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ThumbnailArt(
            thumbnailUrl = album.thumbnailUrl,
            contentDescription = "Sampul ${album.title}",
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(8.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = album.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            val subtitle = if (!album.year.isNullOrBlank()) "${album.artist} • ${album.year}" else album.artist
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = TextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SearchCategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val targetBgColor = if (isSelected) TeksCari else KartuCari
    val targetTextColor = if (isSelected) LatarCari else RedupCari
    val bgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = spring(
            dampingRatio = Motion.Standard.dampingRatio,
            stiffness = Motion.Standard.stiffness
        ),
        label = "cat_chip_bg_$label"
    )
    val textColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = spring(
            dampingRatio = Motion.Standard.dampingRatio,
            stiffness = Motion.Standard.stiffness
        ),
        label = "cat_chip_text_$label"
    )

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, GarisCari, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor
            )
        )
    }
}

@Composable
private fun TopResultCard(
    topResult: TopResult,
    onPlaySong: (Song, List<Song>) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onNavigateToAlbum: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPlaySong by rememberUpdatedState(onPlaySong)
    val currentNavigateToArtist by rememberUpdatedState(onNavigateToArtist)
    val currentNavigateToAlbum by rememberUpdatedState(onNavigateToAlbum)
    val currentTopResult by rememberUpdatedState(topResult)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Hasil teratas",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceHigh)
                .border(width = 1.dp, color = Border, shape = RoundedCornerShape(16.dp))
                .clickable {
                    when (currentTopResult.type) {
                        TopResultType.LAGU -> currentTopResult.song?.let { currentPlaySong(it, listOf(it)) }
                        TopResultType.ARTIS -> currentNavigateToArtist(currentTopResult.id)
                        TopResultType.ALBUM -> currentNavigateToAlbum(currentTopResult.id)
                    }
                }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                val isArtist = topResult.type == TopResultType.ARTIS
                ThumbnailArt(
                    thumbnailUrl = topResult.thumbnailUrl,
                    contentDescription = topResult.title,
                    modifier = Modifier.size(76.dp),
                    shape = if (isArtist) CircleShape else RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = topResult.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val subtitleText = topResult.subtitle ?: when (topResult.type) {
                        TopResultType.LAGU -> "Lagu"
                        TopResultType.ARTIS -> "Artis"
                        TopResultType.ALBUM -> "Album"
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            color = TextSecondary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtistCircularItem(artist: ArtistSearchResult, onClick: () -> Unit) {
    LaunchedEffect(artist.browseId) {
        ArtistArtworkApi.prefetch(artist.name)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp)
    ) {
        ThumbnailArt(
            thumbnailUrl = artist.thumbnailUrl,
            contentDescription = artist.name,
            modifier = Modifier.size(72.dp),
            shape = CircleShape
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Artis",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = TextSecondary
            ),
            maxLines = 1
        )
    }
}
