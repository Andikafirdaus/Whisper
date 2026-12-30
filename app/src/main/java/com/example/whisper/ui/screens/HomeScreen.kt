package com.example.whisper.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.local.MoodCoverCache
import com.example.whisper.data.local.SampulSuasana
import com.example.whisper.data.local.getSongKey
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.viewmodels.HomeViewModel
import com.example.whisper.viewmodels.SectionStatus
import java.util.Calendar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreen(
    sampulSuasana: Map<String, SampulSuasana>,
    recentlyPlayed: List<Song> = emptyList(),
    onPlaySong: (Song, List<Song>) -> Unit = { _, _ -> },
    onOpenAddToPlaylist: (Song) -> Unit = {},
    onSelectMood: (String) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onNavigateToPlaylist: (String) -> Unit = {},
    onOpenSearch: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imePadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    val recent = remember(recentlyPlayed) {
        recentlyPlayed.distinctBy { it.getSongKey() }.take(10)
    }
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            homeViewModel.clearToast()
        }
    }

    val hero = remember(recent, state.forYouSongs, state.forYouStatus) {
        buildHeroPages(recent, state.forYouSongs, state.forYouStatus)
    }
    val jam = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val moods = MoodCoverCache.moods

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { homeViewModel.refreshAll() },
        modifier = Modifier
            .fillMaxSize()
            .background(LatarCari)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = LocalTinggiDok.current + bottomInset + imePadding
            ),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item(key = "beranda_hero") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    HeaderBeranda(jam, onOpenSettings)
                    when {
                        hero.isNotEmpty() -> HeroPager(hero, onPlaySong)
                        state.forYouStatus == SectionStatus.MEMUAT && state.forYouSongs.isEmpty() -> HeroMemuat()
                        else -> HeroKosong(onOpenSearch)
                    }
                }
            }

            if (recent.isNotEmpty()) {
                item(key = "beranda_recent") {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionLabel("Baru diputar")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = PaddingSampingBeranda),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(recent, key = { "recent_${it.getSongKey()}" }) { song ->
                                KartuRiwayatPustaka(
                                    song = song,
                                    onClick = { onPlaySong(song, recent) },
                                    onLongClick = { onOpenAddToPlaylist(song) }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "beranda_mood") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel("Suasana")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = PaddingSampingBeranda),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(moods, key = { it.id }) { mood ->
                            MoodHeroCard(moods.indexOf(mood), mood.title, sampulSuasana[mood.id]) {
                                onSelectMood(mood.title)
                            }
                        }
                    }
                }
            }

            if (state.forYouStatus != SectionStatus.KOSONG) {
                item(key = "beranda_foryou") {
                    HomeSongListSection(
                        title = "Untuk kamu",
                        status = state.forYouStatus,
                        songs = state.forYouSongs,
                        pesan = state.forYouPesan,
                        onPlay = onPlaySong,
                        onMenu = onOpenAddToPlaylist,
                        retry = homeViewModel::retryForYou
                    )
                }
            }

            val similarTitle = state.similarTitle
            if (state.similarStatus != SectionStatus.KOSONG && !similarTitle.isNullOrBlank()) {
                item(key = "beranda_similar") {
                    HomeSongCarouselSection(
                        title = "Mirip dengan $similarTitle",
                        status = state.similarStatus,
                        songs = state.similarSongs,
                        pesan = state.similarPesan,
                        onPlay = onPlaySong,
                        onMenu = onOpenAddToPlaylist,
                        retry = homeViewModel::retrySimilar
                    )
                }
            }

            if (state.trendingStatus != SectionStatus.KOSONG) {
                item(key = "beranda_trending") {
                    HomeSongListSection(
                        title = "Sedang populer",
                        status = state.trendingStatus,
                        songs = state.trendingSongs,
                        pesan = state.trendingPesan,
                        onPlay = onPlaySong,
                        onMenu = onOpenAddToPlaylist,
                        retry = homeViewModel::retryTrending,
                        ranked = true
                    )
                }
            }

            items(
                items = state.genreSections
                    .filter { it.status != SectionStatus.KOSONG }
                    .take(2),
                key = { "genre_section_${it.genre.params}" }
            ) { genre ->
                GenrePlaylistSection(
                    state = genre,
                    retry = { homeViewModel.retryGenre(genre.genre.params) },
                    open = onNavigateToPlaylist
                )
            }
        }
    }
}

private fun waktuBeranda(jam: Int): String = when (jam) {
    in 4..10 -> "pagi"
    in 11..14 -> "siang"
    in 15..18 -> "sore"
    else -> "malam"
}

internal fun salamSesuaiJam(jam: Int): String = "Selamat ${waktuBeranda(jam)}"

internal fun labelHeroSesuaiJam(jam: Int): String = "Pilihan ${waktuBeranda(jam)} ini"

internal fun cleanHeroArtist(artist: String): String {
    return artist
        .replace(Regex("\\s*,?\\s*\\d+(?:[.,]\\d+)?\\s*(?:jt|rb|m|k)?\\s*x\\s*ditonton.*$", RegexOption.IGNORE_CASE), "")
        .trim()
        .ifBlank { artist.trim() }
}

private fun buildHeroPages(
    recent: List<Song>,
    recommendations: List<Song>,
    status: SectionStatus
): List<HeroPage> {
    val timeLabel = labelHeroSesuaiJam(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    return buildList {
        recent.firstOrNull()?.let { add(HeroPage("Lanjutkan", it)) }
        if (status == SectionStatus.BERISI) {
            recommendations.take(3).forEach { add(HeroPage(timeLabel, it)) }
        }
    }
}
