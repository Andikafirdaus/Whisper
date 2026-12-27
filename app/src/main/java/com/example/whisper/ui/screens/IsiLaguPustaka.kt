package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.theme.Accent
import com.example.whisper.viewmodels.PlayerViewModel

@Composable
internal fun IsiDaftarLaguPustaka(
    songs: List<Song>, query: String, order: UrutanLagu, currentSongId: String?,
    padding: PaddingValues, emptyText: String, onPlaySong: (Song, List<Song>) -> Unit,
    onOptions: (Song) -> Unit, onRemove: ((Song) -> Unit)? = null
) {
    val displayedSongs = remember(songs, query, order) { urutkanLagu(saringLagu(songs, query), order) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
        if (displayedSongs.isEmpty()) {
            item {
                TeksKosongPustaka(if (songs.isEmpty()) emptyText else "Tidak ada hasil untuk '${query.trim()}'")
            }
        } else {
            item {
                RingkasanLaguPustaka(
                    displayedSongs.size, displayedSongs.sumOf { it.durationMs.coerceAtLeast(0) },
                    onPutar = { displayedSongs.firstOrNull()?.let { first -> onPlaySong(first, displayedSongs) } },
                    onAcak = {
                        val shuffled = displayedSongs.shuffled()
                        shuffled.firstOrNull()?.let { first -> onPlaySong(first, shuffled) }
                    }
                )
            }
            items(displayedSongs) { song ->
                BarisLaguPustaka(song, song.id == currentSongId, onClick = { onPlaySong(song, displayedSongs) },
                    onOptions = { onOptions(song) }, onRemove = onRemove?.let { hapus: (Song) -> Unit -> { hapus(song) } })
            }
        }
    }
}

@Composable
private fun BarisLaguPustaka(
    song: Song, aktif: Boolean, onClick: () -> Unit, onOptions: () -> Unit, onRemove: (() -> Unit)?
) {
    val detail = if (song.durationMs > 0) "${song.artist} Ã‚· ${formatDurasiLagu(song.durationMs)}" else song.artist
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(10.dp))
        .then(if (aktif) Modifier.background(KartuPustaka) else Modifier)
        .clickable(role = Role.Button, onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        AlbumArt(song, Modifier.size(48.dp), RoundedCornerShape(10.dp), 48.dp, fallbackColor = GarisPustaka)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            InfoBarisPustaka(song.title, detail, if (aktif) Accent else TeksPustaka)
        }
        IconButton(onClick = onOptions, modifier = Modifier.size(44.dp)) {
            Icon(AppIcons.MoreVert, "Menu opsi lagu", Modifier.size(22.dp), tint = RedupPustaka)
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove, modifier = Modifier.size(44.dp)) {
                Icon(AppIcons.FavoriteFilled, "Hapus dari favorit", Modifier.size(20.dp),
                    tint = Accent)
            }
        }
    }
}

@Composable
private fun RingkasanLaguPustaka(jumlah: Int, total: Long, onPutar: () -> Unit, onAcak: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("$jumlah lagu", color = TeksPustaka, fontSize = 15.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold)
            if (total > 0) Text(formatDurasiTotal(total), color = RedupPustaka, fontSize = 13.sp, lineHeight = 16.sp)
        }
        TombolPutarPustaka("Putar", IkonPustaka.PUTAR, true, onPutar)
        TombolPutarPustaka("Acak", IkonPustaka.ACAK, false, onAcak)
    }
}

@Composable
private fun TombolPutarPustaka(label: String, ikon: IkonPustaka, utama: Boolean, onClick: () -> Unit) {
    val warna = if (utama) LatarPustaka else TeksPustaka
    Row(Modifier.heightIn(min = 42.dp).clip(CircleShape)
        .then(if (utama) Modifier.background(TeksPustaka) else Modifier.border(1.5.dp, GarisPustaka, CircleShape))
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        IkonPustaka(ikon, if (utama) 14.dp else 16.dp, warna, isi = utama)
        Text(label, color = warna, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
