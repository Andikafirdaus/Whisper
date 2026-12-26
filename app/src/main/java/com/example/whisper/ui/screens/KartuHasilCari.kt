package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.ThumbnailArt

@Composable
internal fun HeaderVideoCari(onLihatSemua: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        JudulCari("Video", Modifier.weight(1f))
        TextButton(onClick = onLihatSemua) { Text("Lihat semua", color = RedupCari, fontSize = 13.sp) }
    }
}

@Composable
internal fun KartuVideoCari(video: Song, onPutar: () -> Unit, onMenu: () -> Unit) {
    Column(Modifier.width(188.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(14.dp)).clickable(onClick = onPutar)) {
            ThumbnailArt(video.thumbnailUrl, video.title, Modifier.matchParentSize(), fallbackColor = KartuCari)
            if (video.sedangLive) {
                LencanaVideoCari("LIVE", Modifier.align(Alignment.TopStart).padding(8.dp))
            }
            if (video.durationMs > 0) {
                val detik = video.durationMs / 1000
                val menit = detik / 60
                val detikTampil = (detik % 60).toString().padStart(2, '0')
                val durasi = if (menit < 60) "$menit:$detikTampil"
                else "${menit / 60}:${(menit % 60).toString().padStart(2, '0')}:$detikTampil"
                LencanaVideoCari(durasi, Modifier.align(Alignment.BottomEnd).padding(8.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onPutar)) {
                JudulKartuHasil(video.title)
                Text(video.artist, color = RedupCari, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onMenu) { Icon(AppIcons.MoreVert, "Opsi video", tint = TeksCari) }
        }
    }
}

@Composable
private fun LencanaVideoCari(teks: String, modifier: Modifier) {
    Text(
        teks, modifier.background(LatarCari.copy(alpha = .92f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        color = TeksCari, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
    )
}

@Composable
internal fun KartuAlbumCari(album: AlbumSearchResult, onClick: () -> Unit) {
    Column(
        Modifier.width(140.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ThumbnailArt(album.thumbnailUrl, album.title, Modifier.size(140.dp), RoundedCornerShape(14.dp), KartuCari)
        JudulKartuHasil(album.title)
        val detail = album.year?.takeIf { it.isNotBlank() }?.let { "Album · $it" } ?: "Album"
        Text(detail, color = RedupCari, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun JudulKartuHasil(teks: String) {
    Text(teks, color = TeksCari, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}
