package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.whisper.data.model.TopResult
import com.example.whisper.data.model.TopResultType
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AppIcons

@Composable
internal fun KartuTeratasCari(
    hasil: TopResult,
    onPutar: (Song, List<Song>) -> Unit,
    onArtis: (String) -> Unit,
    onAlbum: (String) -> Unit
) {
    val jenis = when (hasil.type) {
        TopResultType.ARTIS -> "Artis"
        TopResultType.LAGU -> "Lagu"
        TopResultType.ALBUM -> "Album"
    }
    val antrean = when (hasil.type) {
        TopResultType.ARTIS -> hasil.popularSongs
        TopResultType.LAGU -> listOfNotNull(hasil.song)
        TopResultType.ALBUM -> emptyList()
    }
    val buka = {
        when (hasil.type) {
            TopResultType.ARTIS -> onArtis(hasil.id)
            TopResultType.LAGU -> hasil.song?.let { onPutar(it, antrean) } ?: Unit
            TopResultType.ALBUM -> onAlbum(hasil.id)
        }
    }
    val bisaPutar = antrean.isNotEmpty() || hasil.type == TopResultType.ALBUM
    val bisaAcak = antrean.size > 1
    val keterangan = when (hasil.type) {
        TopResultType.ARTIS -> hasil.subtitle
        TopResultType.LAGU -> hasil.song?.artist
        TopResultType.ALBUM -> hasil.album?.artist
    }?.trim()?.replace(" • ", " · ")?.takeUnless { it.isBlank() || it.equals(jenis, true) || it == "Artis tidak diketahui" }
    val detail = when {
        keterangan == null -> jenis
        keterangan.startsWith("$jenis ·", ignoreCase = true) -> keterangan
        else -> "$jenis · $keterangan"
    }
    var gambarSiap by remember(hasil.thumbnailUrl) { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp).height(176.dp)
        .clip(RoundedCornerShape(26.dp)).background(KartuCari).clickable(onClick = buka)) {
        if (!hasil.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(hasil.thumbnailUrl, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop,
                onSuccess = { gambarSiap = true }, onError = { gambarSiap = false })
        }
        if (gambarSiap) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(120.dp).background(
                Brush.verticalGradient(listOf(Color.Transparent, LatarCari.copy(alpha = .94f)))))
        }
        val lencana = RoundedCornerShape(14.dp)
        Text("HASIL TERATAS", Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 14.dp)
            .clip(lencana).background(LatarCari.copy(alpha = .5f))
            .border(1.dp, Color.White.copy(alpha = .14f), lencana).padding(horizontal = 10.dp, vertical = 6.dp),
            color = TeksCari, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .12.em)
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()
            .padding(start = 24.dp, end = if (bisaAcak) 150.dp else if (bisaPutar) 98.dp else 24.dp, bottom = 14.dp)) {
            Text(hasil.title, color = TeksCari, fontSize = 22.sp, lineHeight = 27.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = TeksCover, fontSize = 13.sp, lineHeight = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (bisaPutar) {
            Row(Modifier.align(Alignment.BottomEnd).padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.height(40.dp).clip(CircleShape).background(TeksCari).clickable(role = Role.Button) {
                    antrean.firstOrNull()?.let { onPutar(it, antrean) } ?: buka()
                }.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text("Putar", color = LatarCari, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                if (bisaAcak) {
                    IconButton(onClick = {
                        val acak = antrean.shuffled()
                        onPutar(acak.first(), acak)
                    }, Modifier.size(40.dp).background(LatarCari.copy(alpha = .55f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = .2f), CircleShape)) {
                        Icon(AppIcons.Shuffle, "Acak", Modifier.size(18.dp), tint = TeksCari)
                    }
                }
            }
        }
    }
}
