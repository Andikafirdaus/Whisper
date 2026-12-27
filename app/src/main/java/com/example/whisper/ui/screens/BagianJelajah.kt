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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import com.example.whisper.data.local.SampulGenre
import com.example.whisper.data.model.AlbumSearchResult
import androidx.compose.ui.text.style.TextAlign

internal val LatarCari = Color(0xFF0B0B0F)
internal val KartuCari = Color(0xFF1C1C21)
internal val GarisCari = Color(0xFF2C2C32)
internal val TeksCari = Color(0xFFF5F5F7)
internal val RedupCari = Color(0xFFA1A1A9)
internal val TeksCover = Color(0xFFD0D0D6)
internal val AbuSampulCari = Color(0xFF3A3A41)
internal val genreCari = listOf("Pop", "Rock", "Hip hop", "Indie", "Elektronik", "Jazz")
private val rotasiSampulBesar = listOf(18f, 22f, 16f, 24f, 20f, 17f)
private val rotasiSampulKecil = listOf(-10f, -6f, -12f, -4f, -8f, -9f)

internal fun LazyListScope.bagianJelajah(
    rekomendasi: List<Song>,
    riwayat: List<String>,
    sampul: Map<String, SampulGenre>,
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
                KartuGenre(nama, sampul[nama], Modifier.weight(1f)) { onCari(nama) }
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
private fun KartuGenre(nama: String, sampul: SampulGenre?, modifier: Modifier, onCari: () -> Unit) {
    val indeks = genreCari.indexOf(nama)
    val bentukBesar = RoundedCornerShape(12.dp)
    Box(modifier.height(84.dp).kartuCari(20).clickable(role = Role.Button, onClick = onCari)) {
        ThumbnailArt(
            sampul?.besar, "", Modifier.align(Alignment.BottomEnd).offset(x = (-6).dp, y = 12.dp)
                .size(60.dp).rotate(rotasiSampulBesar[indeks]).shadow(4.dp, bentukBesar),
            bentukBesar, GarisCari
        )
        ThumbnailArt(
            sampul?.kecil, "", Modifier.align(Alignment.BottomEnd).offset(x = 30.dp, y = 16.dp)
                .size(46.dp).rotate(rotasiSampulKecil[indeks]).alpha(.75f),
            RoundedCornerShape(10.dp), AbuSampulCari
        )
        Box(Modifier.align(Alignment.TopStart).padding(14.dp)) { LabelCari(nama) }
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
                    ThumbnailArt(item.thumbnailUrl, item.name, Modifier.size(76.dp), CircleShape, KartuCari)
                    Text(item.name, Modifier.fillMaxWidth(), color = TeksCari, fontSize = 13.sp,
                        lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

internal fun LazyListScope.tanggaLaguCari(
    lagu: List<Song>, onPutar: (Song, List<Song>) -> Unit, onMenu: (Song) -> Unit
) {
    val antrean = lagu.take(10)
    if (antrean.isEmpty()) return
    item("judul_tangga") { JudulCari("Tangga lagu populer") }
    items(antrean.size, key = { "tangga_${antrean[it].id}" }) { indeks ->
        val item = antrean[indeks]
        BarisLaguCari(item, { onPutar(item, antrean) }, { onMenu(item) }, peringkat = indeks + 1)
    }
}

internal fun LazyListScope.rilisBaruCari(album: List<AlbumSearchResult>, onAlbum: (String) -> Unit) {
    if (album.isEmpty()) return
    item("judul_rilis") { JudulCari("Baru dirilis") }
    item("rilis_baru") {
        LazyRow(modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(album, key = { it.browseId }) { item ->
                Column(Modifier.width(140.dp).clickable { onAlbum(item.browseId) },
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThumbnailArt(item.thumbnailUrl, item.title, Modifier.size(140.dp), RoundedCornerShape(16.dp), KartuCari)
                    Text(item.title, color = TeksCari, fontSize = 14.sp, lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (item.artist.isNotBlank()) Text(item.artist, color = RedupCari, fontSize = 12.sp,
                        lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
