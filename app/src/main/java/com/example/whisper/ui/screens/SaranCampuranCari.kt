package com.example.whisper.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.local.getSongKey
import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.ArtistSearchResult
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.IkonCari
import com.example.whisper.ui.components.ThumbnailArt

internal sealed interface BarisSaran {
    val nama: String

    data class Teks(override val nama: String) : BarisSaran
    data class Artis(val artis: ArtistSearchResult) : BarisSaran { override val nama get() = artis.name }
    data class Lagu(val lagu: Song) : BarisSaran { override val nama get() = lagu.title }
    data class Album(val album: AlbumSearchResult) : BarisSaran { override val nama get() = album.title }
}

internal fun BarisSaran.identitasDaftar(): String = when (this) {
    is BarisSaran.Teks -> "teks:$nama"
    is BarisSaran.Artis -> "artis:${artis.browseId}"
    is BarisSaran.Lagu -> "lagu:${lagu.getSongKey()}"
    is BarisSaran.Album -> "album:${album.browseId}"
}

internal fun susunSaranCampuran(
    kueri: String, teks: List<String>, artis: ArtistSearchResult?, lagu: List<Song>,
    album: AlbumSearchResult?, maks: Int = 8
): List<BarisSaran> {
    if (kueri.isBlank() || maks <= 0) return emptyList()
    val saran = teks.map(String::trim).filter(String::isNotBlank).distinct()
    return buildList {
        addAll(saran.take(2).map(BarisSaran::Teks))
        artis?.takeIf { it.name.isNotBlank() }?.let { add(BarisSaran.Artis(it)) }
        saran.getOrNull(2)?.let { add(BarisSaran.Teks(it)) }
        addAll(lagu.filter { it.title.isNotBlank() && it.title != "Tanpa Judul" }.take(2).map(BarisSaran::Lagu))
        album?.takeIf { it.title.isNotBlank() }?.let { add(BarisSaran.Album(it)) }
        addAll(saran.drop(3).map(BarisSaran::Teks))
    }.take(maks)
}

internal fun pecahCocokKetikan(kueri: String, nama: String): Pair<String, String> =
    if (nama.startsWith(kueri, ignoreCase = true)) nama.take(kueri.length) to nama.drop(kueri.length)
    else "" to nama

@Composable
internal fun ItemSaranCari(baris: BarisSaran, kueri: String, onKetuk: () -> Unit, onIsi: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = onKetuk)
        .padding(start = 24.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            when (baris) {
                is BarisSaran.Teks -> Icon(IkonCari.Cari, null, Modifier.size(20.dp), tint = RedupCari)
                is BarisSaran.Artis -> ThumbnailArt(baris.artis.thumbnailUrl, "", Modifier.matchParentSize(), CircleShape, GarisCari)
                is BarisSaran.Lagu -> ThumbnailArt(baris.lagu.thumbnailUrl, "", Modifier.matchParentSize(), RoundedCornerShape(10.dp), GarisCari)
                is BarisSaran.Album -> ThumbnailArt(baris.album.thumbnailUrl, "", Modifier.matchParentSize(), RoundedCornerShape(10.dp), GarisCari)
            }
        }
        Column(Modifier.weight(1f)) {
            val (cocok, sisa) = pecahCocokKetikan(kueri.trim(), baris.nama)
            Text(buildAnnotatedString {
                if (cocok.isNotEmpty()) withStyle(SpanStyle(color = RedupCari, fontWeight = FontWeight.Medium)) { append(cocok) }
                withStyle(SpanStyle(color = TeksCari, fontWeight = if (cocok.isEmpty()) FontWeight.SemiBold else FontWeight.Bold)) { append(sisa) }
            }, fontSize = 15.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val keterangan = when (baris) {
                is BarisSaran.Teks -> null
                is BarisSaran.Artis -> "Artis"
                is BarisSaran.Lagu -> detailSaran("Lagu", baris.lagu.artist)
                is BarisSaran.Album -> detailSaran("Album", baris.album.artist)
            }
            if (keterangan != null) Text(keterangan, color = RedupCari, fontSize = 12.sp, lineHeight = 16.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onIsi) {
            Icon(AppIcons.NorthWest, "Masukkan saran ke kolom pencarian", Modifier.size(18.dp), tint = RedupCari)
        }
    }
}

private fun detailSaran(jenis: String, artis: String): String =
    if (artis.isBlank() || artis == "Artis tidak diketahui") jenis else "$jenis · $artis"
