package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary

@Composable
internal fun HeaderHasilCari(judul: String, onLihatSemua: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        JudulCari(judul, Modifier.weight(1f))
        TextButton(onClick = onLihatSemua) {
            Text("Lihat semua", color = RedupCari, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun durasiCari(ms: Long): String? {
    if (ms <= 0) return null
    val detik = ms / 1000
    return "${detik / 60}:${(detik % 60).toString().padStart(2, '0')}"
}

@Composable
internal fun BarisLaguCari(
    lagu: Song, onPutar: () -> Unit, onMenu: () -> Unit,
    peringkat: Int? = null, sedangDiputar: Boolean = false, untukBeranda: Boolean = false
) {
    Row(Modifier.fillMaxWidth().height(64.dp).clickable(onClick = onPutar).padding(start = 24.dp, end = if (untukBeranda) 24.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (peringkat != null) Text(peringkat.toString(), Modifier.width(if (untukBeranda) 26.dp else 22.dp), color = RedupCari,
            textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            lineHeight = if (untukBeranda) 24.sp else TextUnit.Unspecified)
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))) {
            if (untukBeranda) {
                AlbumArt(lagu, Modifier.matchParentSize(), RoundedCornerShape(10.dp), 48.dp, fallbackColor = GarisCari)
            } else {
                ThumbnailArt(lagu.thumbnailUrl, lagu.title, Modifier.matchParentSize(), RoundedCornerShape(10.dp), GarisCari)
            }
            if (sedangDiputar) {
                Box(Modifier.matchParentSize().background(LatarCari.copy(alpha = .55f)), contentAlignment = Alignment.Center) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.Bottom) {
                        for (tinggi in listOf(14, 22, 10)) {
                            Box(Modifier.size(3.dp, tinggi.dp).background(TeksCari, RoundedCornerShape(2.dp)))
                        }
                    }
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(lagu.title, color = TeksCari, fontSize = 15.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val artis = lagu.artist.takeUnless { it.isBlank() || it == "Artis tidak diketahui" }
            val detail = if (untukBeranda) lagu.artist else listOfNotNull(artis, durasiCari(lagu.durationMs).takeIf { peringkat == null }).joinToString(" · ")
            if (detail.isNotEmpty()) Text(detail, color = RedupCari, fontSize = 13.sp, lineHeight = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (untukBeranda) {
            IconButton(onClick = onMenu, modifier = Modifier.size(44.dp)) {
                Icon(AppIcons.MoreVert, "Opsi lagu", Modifier.size(22.dp), tint = RedupCari)
            }
        } else {
            IconButton(onClick = onMenu) { Icon(AppIcons.MoreVert, "Opsi lagu", tint = TeksCari) }
        }
    }
}

@Composable
internal fun KartuVideoCari(video: Song, onPutar: () -> Unit, onMenu: () -> Unit) {
    Column(Modifier.width(216.dp)) {
        Box(Modifier.fillMaxWidth().height(122.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onPutar)) {
            ThumbnailArt(video.thumbnailUrl, video.title, Modifier.matchParentSize(), fallbackColor = KartuCari)
            if (video.sedangLive) {
                LencanaVideoCari("LIVE", Modifier.align(Alignment.TopStart).padding(8.dp), live = true)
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
                if (video.artist.isNotBlank() && video.artist != "Artis tidak diketahui") {
                    Text(video.artist, color = RedupCari, fontSize = 12.sp, lineHeight = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onMenu) { Icon(AppIcons.MoreVert, "Opsi video", tint = TeksCari) }
        }
    }
}

@Composable
private fun LencanaVideoCari(teks: String, modifier: Modifier, live: Boolean = false) {
    Text(
        teks, modifier.background(if (live) TeksCari else LatarCari.copy(alpha = .7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        color = if (live) LatarCari else TeksCari, fontSize = if (live) 10.sp else 11.sp,
        fontWeight = if (live) FontWeight.Bold else FontWeight.SemiBold,
        letterSpacing = if (live) .1.em else 0.em
    )
}

@Composable
internal fun KartuAlbumCari(album: AlbumSearchResult, onClick: () -> Unit) {
    Column(
        Modifier.width(130.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ThumbnailArt(album.thumbnailUrl, album.title, Modifier.size(130.dp), RoundedCornerShape(14.dp), KartuCari)
        JudulKartuHasil(album.title)
        val detail = album.year?.takeIf { it.isNotBlank() }?.let { "Album · $it" } ?: "Album"
        Text(detail, color = RedupCari, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun JudulKartuHasil(teks: String) {
    Text(teks, color = TeksCari, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun TrackRowItem(
    song: Song,
    onClick: () -> Unit = {},
    onMoreClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    wideThumbnail: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(
            song = song,
            modifier = if (wideThumbnail) Modifier.size(width = 96.dp, height = 54.dp) else Modifier.size(52.dp),
            shape = RoundedCornerShape(12.dp),
            sizeDp = 52.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textIndent = TextIndent(firstLine = 2.sp),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall.copy(
                    textIndent = TextIndent(firstLine = 2.sp),
                    fontSize = 12.sp,
                    color = TextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = { onMoreClick?.invoke() }, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = AppIcons.MoreVert,
                contentDescription = "Menu opsi untuk ${song.title}",
                tint = TextSecondary
            )
        }
    }
}
