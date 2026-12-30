package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.whisper.data.local.SampulSuasana
import com.example.whisper.data.local.getSongKey
import com.example.whisper.data.model.OnlinePlaylistSearchResult
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.viewmodels.GenreSectionState
import com.example.whisper.viewmodels.SectionStatus

internal val PaddingSampingBeranda = 24.dp

@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier.fillMaxWidth().padding(horizontal = PaddingSampingBeranda)) {
    Text(text, modifier, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.01).em, color = TeksCari, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun SectionHeaderWithRetry(title: String, retry: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = PaddingSampingBeranda),
        verticalAlignment = Alignment.CenterVertically) {
        SectionLabel(title, Modifier.weight(1f))
        Box(Modifier.heightIn(min = 44.dp).clickable(role = Role.Button, onClick = retry)
            .padding(start = 12.dp), contentAlignment = Alignment.CenterEnd) {
            Text("Coba lagi", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TeksCari)
        }
    }
}

@Composable
private fun SkeletonRowItem() {
    Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = PaddingSampingBeranda),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(KartuCari, RoundedCornerShape(10.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth(0.6f).height(12.dp).background(KartuCari, RoundedCornerShape(6.dp)))
            Box(Modifier.fillMaxWidth(0.35f).height(10.dp).background(KartuCari, RoundedCornerShape(6.dp)))
        }
    }
}

@Composable
private fun BagianBeranda(
    title: String,
    status: SectionStatus,
    pesan: String?,
    retry: () -> Unit,
    content: @Composable () -> Unit
) {
    when (status) {
        SectionStatus.KOSONG -> Unit
        SectionStatus.MEMUAT -> Column {
            SectionLabel(title)
            Spacer(Modifier.height(8.dp))
            repeat(3) { SkeletonRowItem() }
        }
        SectionStatus.GALAT -> Column {
            SectionHeaderWithRetry(title, retry)
            Text(pesan?.takeIf { it.isNotBlank() }
                ?: "Tidak bisa memuat bagian ini. Periksa koneksi lalu coba lagi.",
                color = RedupCari, fontSize = 13.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = PaddingSampingBeranda))
        }
        SectionStatus.BERISI -> Column {
            SectionLabel(title)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
internal fun HomeSongListSection(
    title: String,
    status: SectionStatus,
    songs: List<Song>,
    pesan: String?,
    onPlay: (Song, List<Song>) -> Unit,
    onMenu: (Song) -> Unit,
    retry: () -> Unit,
    ranked: Boolean = false
) {
    BagianBeranda(title, status, pesan, retry) {
        songs.take(5).forEachIndexed { index, song ->
            BarisLaguCari(song, { onPlay(song, songs) }, { onMenu(song) },
                peringkat = if (ranked) index + 1 else null, untukBeranda = true)
        }
    }
}

@Composable
internal fun GenrePlaylistSection(state: GenreSectionState, retry: () -> Unit, open: (String) -> Unit) {
    BagianBeranda("Playlist ${state.genre.displayName}", state.status, state.pesan, retry) {
        LazyRow(contentPadding = PaddingValues(horizontal = PaddingSampingBeranda),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.playlists.take(10), key = { "playlist_${it.browseId}" }) { playlist ->
                PlaylistCard(playlist) { open(playlist.browseId) }
            }
        }
    }
}

@Composable
private fun PlaylistCard(playlist: OnlinePlaylistSearchResult, onClick: () -> Unit) {
    Column(Modifier.width(140.dp).clickable(onClick = onClick)) {
        ThumbnailArt(playlist.thumbnailUrl, "Sampul ${playlist.title}", Modifier.size(140.dp),
            RoundedCornerShape(14.dp), fallbackColor = GarisCari)
        Spacer(Modifier.height(8.dp))
        Text(playlist.title, color = TeksCari, fontSize = 14.sp, lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("Playlist", color = RedupCari, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1)
    }
}

private val RotasiBesarSuasana = listOf(16f, 20f, 18f, 22f, 17f, 21f, 19f, 16f)
private val RotasiKecilSuasana = listOf(-8f, -12f, -6f, -10f, -9f, -7f, -11f, -6f)

@Composable
internal fun MoodHeroCard(index: Int, label: String, sampul: SampulSuasana?, onClick: () -> Unit) {
    Box(Modifier.size(150.dp, 96.dp).kartuCari(18).clickable(role = Role.Button, onClick = onClick)) {
        ThumbnailArt(sampul?.besar, "", Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-6).dp)
            .size(56.dp).rotate(RotasiBesarSuasana[index]), RoundedCornerShape(12.dp), AbuSampulMood)
        ThumbnailArt(sampul?.kecil, "", Modifier.align(Alignment.TopEnd).offset(x = (-30).dp, y = 26.dp)
            .size(38.dp).rotate(RotasiKecilSuasana[index]), RoundedCornerShape(10.dp), AbuSampulMood)
        Text(label, Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp),
            fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, color = TeksCari)
    }
}

@Composable
internal fun HomeSongCarouselSection(
    title: String,
    status: SectionStatus,
    songs: List<Song>,
    pesan: String?,
    onPlay: (Song, List<Song>) -> Unit,
    onMenu: (Song) -> Unit,
    retry: () -> Unit
) {
    BagianBeranda(title, status, pesan, retry) {
        LazyRow(contentPadding = PaddingValues(horizontal = PaddingSampingBeranda),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(songs.take(10), key = { "similar_${it.getSongKey()}" }) { song ->
                KartuRiwayatPustaka(song, onLongClick = { onMenu(song) }) { onPlay(song, songs) }
            }
        }
    }
}
