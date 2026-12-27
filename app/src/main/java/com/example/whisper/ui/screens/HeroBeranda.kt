package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.IkonCari

internal data class HeroPage(val label: String, val song: Song)

internal val TeksSampulHero = Color(0xFFD0D0D6)
private val TitikHeroNonaktif = Color(0xFF6B6B73)

@Composable
internal fun HeaderBeranda(jam: Int, onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(salamSesuaiJam(jam), color = RedupCari, fontSize = 14.sp, lineHeight = 20.sp)
            Text("Beranda", color = TeksCari, fontSize = 30.sp, lineHeight = 36.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
        }
        IconButton(onClick = onSettings, modifier = Modifier.size(44.dp)
            .background(KartuCari, CircleShape).border(1.dp, GarisCari, CircleShape)) {
            Icon(IkonCari.Pengaturan, "Pengaturan", Modifier.size(22.dp), tint = Color.White)
        }
    }
}

@Composable
internal fun HeroPager(pages: List<HeroPage>, onPlay: (Song, List<Song>) -> Unit) {
    val pager = rememberPagerState(pageCount = { pages.size })
    HorizontalPager(
        state = pager,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(380.dp)
    ) { index ->
        HeroPageContent(pages[index], pages.size, pager.currentPage) {
            onPlay(pages[index].song, pages.map { it.song })
        }
    }
}

@Composable
private fun PageIndicator(count: Int, current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            val aktif = index == current
            Box(Modifier.size(if (aktif) 18.dp else 6.dp, 6.dp)
                .background(if (aktif) TeksCari else TitikHeroNonaktif, RoundedCornerShape(3.dp)))
        }
    }
}

@Composable
private fun TombolHero(teks: String, tinggi: Dp, onClick: () -> Unit, tampilkanIkonPutar: Boolean = false) {
    Row(
        Modifier.height(tinggi).clip(CircleShape).background(TeksCari)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (tampilkanIkonPutar) Icon(IkonCari.Putar, null, Modifier.size(16.dp), tint = LatarCari)
        Text(teks, color = LatarCari, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun HeroKosong(onOpenSearch: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).kartuCari(28).padding(24.dp)) {
        Text("Mau dengar apa?", color = TeksCari, fontSize = 26.sp, lineHeight = 32.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Cari lagu atau pilih suasana di bawah untuk mulai. Rekomendasi muncul setelah kamu memutar beberapa lagu.",
            color = RedupCari, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(16.dp))
        TombolHero("Cari lagu", 48.dp, onOpenSearch)
    }
}

@Composable
internal fun HeroMemuat() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(300.dp).kartuCari(28))
}

@Composable
private fun HeroPageContent(page: HeroPage, count: Int, current: Int, onPlay: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Box(Modifier.fillMaxSize().clip(shape).border(1.dp, GarisCari, shape)) {
        AlbumArt(
            song = page.song,
            modifier = Modifier.matchParentSize(),
            shape = shape,
            sizeDp = 1200.dp,
            customSizePx = 1200,
            fallbackColor = GarisCari
        ) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(240.dp).background(
                Brush.verticalGradient(listOf(Color.Transparent, LatarCari.copy(alpha = 0.92f)))
            ))
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(20.dp)) {
            Text(page.label.uppercase(), color = TeksSampulHero, fontSize = 12.sp, lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Text(page.song.title, color = TeksCari, fontSize = 26.sp, lineHeight = 32.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(cleanHeroArtist(page.song.artist), color = TeksSampulHero, fontSize = 14.sp,
                lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TombolHero("Putar", 44.dp, onPlay, tampilkanIkonPutar = true)
                Spacer(Modifier.weight(1f))
                if (count > 1) PageIndicator(count, current)
            }
        }
    }
}
