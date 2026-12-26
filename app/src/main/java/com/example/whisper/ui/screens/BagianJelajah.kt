package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.whisper.data.model.SimilarArtist
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.IkonCari
import com.example.whisper.ui.components.ThumbnailArt

internal val LatarCari = Color(0xFF0B0B0F)
internal val KartuCari = Color(0xFF1C1C21)
internal val GarisCari = Color(0xFF2C2C32)
internal val TeksCari = Color(0xFFF5F5F7)
internal val RedupCari = Color(0xFFA1A1A9)
private val TeksCover = Color(0xFFD0D0D6)
private val genreCari = listOf("Pop", "Rock", "Hip hop", "Indie", "Elektronik", "Jazz")

internal fun LazyListScope.bagianJelajah(
    rekomendasi: List<Song>,
    riwayat: List<String>,
    onCari: (String) -> Unit,
    onPutar: (Song, List<Song>) -> Unit
) {
    rekomendasi.firstOrNull()?.let { lagu ->
        item("hero") { HeroCari(lagu) { onPutar(lagu, rekomendasi) } }
    }
    item("judul_suasana") { JudulCari("Suasana") }
    item("suasana") {
        val suasana = listOf(
            "Santai" to IkonCari.Santai, "Semangat" to IkonCari.Semangat,
            "Fokus" to IkonCari.Fokus, "Sedih" to IkonCari.Sedih
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(suasana) { (nama, ikon) ->
                Column(
                    Modifier.size(112.dp, 92.dp).kartuCari(20).clickable(role = Role.Button) {
                        onCari("lagu ${nama.lowercase()}")
                    }.padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(ikon, null, Modifier.size(24.dp), tint = TeksCari)
                    LabelCari(nama)
                }
            }
        }
    }
    item("judul_genre") { JudulCari("Genre") }
    items(genreCari.chunked(2)) { baris ->
        Row(
            Modifier.padding(start = 24.dp, end = 24.dp, bottom = if (baris.last() == genreCari.last()) 0.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            baris.forEach { nama ->
                Box(
                    Modifier.weight(1f).height(84.dp).kartuCari(20)
                        .clickable(role = Role.Button) { onCari(nama) }.padding(14.dp),
                    contentAlignment = Alignment.BottomStart
                ) { LabelCari(nama) }
            }
        }
    }
    if (riwayat.isNotEmpty()) {
        item("judul_riwayat") { JudulCari("Terakhir dicari") }
        items(riwayat, key = { "jelajah_$it" }) { kueri ->
            BarisRiwayatCari(kueri, onClick = { onCari(kueri) })
        }
    }
}

@Composable
internal fun JudulCari(judul: String, modifier: Modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp)) {
    Text(judul, modifier, color = TeksCari, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun LabelCari(nama: String) {
    Text(nama, color = TeksCari, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

internal fun Modifier.kartuCari(sudut: Int): Modifier {
    val bentuk = RoundedCornerShape(sudut.dp)
    return clip(bentuk).background(KartuCari).border(1.dp, GarisCari, bentuk)
}

internal fun LazyListScope.artisUntukmu(artis: List<SimilarArtist>, onBukaArtis: (String) -> Unit) {
    if (artis.isEmpty()) return
    item("judul_artis_untukmu") { JudulCari("Artis untukmu") }
    item("artis_untukmu") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(artis, key = { it.browseId }) { item ->
                Column(
                    Modifier.width(88.dp).clickable { onBukaArtis(item.browseId) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThumbnailArt(item.thumbnailUrl, item.name, Modifier.size(72.dp), CircleShape, KartuCari)
                    Text(item.name, color = TeksCari, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun HeroCari(lagu: Song, onPutar: () -> Unit) {
    var coverSiap by remember(lagu.thumbnailUrl) { mutableStateOf(false) }
    Box(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 22.dp)
            .height(210.dp).clip(RoundedCornerShape(26.dp)).background(KartuCari)
    ) {
        if (!lagu.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = lagu.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { coverSiap = true },
                onError = { coverSiap = false }
            )
        }
        if (coverSiap) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(130.dp).background(
                    Brush.verticalGradient(listOf(LatarCari.copy(alpha = 0f), LatarCari.copy(alpha = .92f)))
                )
            )
        }
        val chip = RoundedCornerShape(14.dp)
        Text(
            "UNTUKMU HARI INI", color = TeksCari, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp)
                .clip(chip).background(LatarCari.copy(alpha = .5f))
                .border(1.dp, Color.White.copy(alpha = .14f), chip)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                Text("Untuk kamu", color = TeksCari, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
                Text("Berdasarkan riwayat putar dan favorit", color = TeksCover, fontSize = 13.sp, lineHeight = 18.sp)
            }
            IconButton(onPutar, Modifier.size(52.dp).background(TeksCari, CircleShape)) {
                Icon(IkonCari.Putar, "Putar rekomendasi", tint = LatarCari)
            }
        }
    }
}

@Composable
internal fun BarisRiwayatCari(kueri: String, onClick: () -> Unit, onHapus: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 44.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(IkonCari.Jam, null, Modifier.size(20.dp), tint = RedupCari)
        Text(kueri, Modifier.weight(1f), color = TeksCari, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (onHapus != null) {
            IconButton(onClick = onHapus) {
                Icon(IkonCari.Tutup, "Hapus $kueri dari riwayat", Modifier.size(18.dp), tint = RedupCari)
            }
        }
    }
}
