package com.example.whisper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.whisper.data.coverColor
import com.example.whisper.data.model.Song
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextMuted
import com.example.whisper.ui.screens.AbuSampulCari
import com.example.whisper.ui.screens.GarisPustaka
import com.example.whisper.ui.screens.KartuPustaka
import com.example.whisper.ui.screens.LatarPustaka
import com.example.whisper.ui.screens.RedupPustaka
import com.example.whisper.ui.screens.TeksPustaka
import com.example.whisper.ui.theme.DarkAppColors
import java.io.File

@Composable
internal fun PlaylistHeroCover(
    title: String,
    info: String = "",
    metadata: (@Composable () -> Unit)? = null,
    cover: @Composable () -> Unit
) {
    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        cover()
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(200.dp)
                .background(Brush.verticalGradient(listOf(LatarPustaka.copy(alpha = 0f), LatarPustaka)))
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = TeksPustaka, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                lineHeight = 36.sp, textAlign = TextAlign.Center, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            if (metadata != null) {
                metadata()
            } else if (info.isNotBlank()) {
                Text(info, color = RedupPustaka, fontSize = 14.sp, textAlign = TextAlign.Center,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun PlaylistActionButtons(songsEmpty: Boolean, onShuffle: () -> Unit, onPlay: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val redup = DarkAppColors.textMuted
        TombolBulatDetail(IkonDetail.Acak, "Acak", 56.dp, 24.dp, KartuPustaka,
            warnaIkon = if (songsEmpty) redup else TeksPustaka, aktif = !songsEmpty, onClick = onShuffle)
        TombolBulatDetail(IkonDetail.Putar, "Putar", 64.dp, 28.dp,
            if (songsEmpty) AbuSampulCari else TeksPustaka,
            warnaIkon = if (songsEmpty) redup else LatarPustaka, aktif = !songsEmpty, onClick = onPlay)
    }
}

internal data class AksiMenuDetail(
    val label: String,
    val destruktif: Boolean = false,
    val onClick: () -> Unit
)

@Composable
internal fun PlaylistTopBar(
    title: String,
    isCollapsed: Boolean,
    onBack: () -> Unit,
    menuActions: List<AksiMenuDetail> = emptyList(),
    menuLabel: String = "Opsi"
) {
    var showMenu by remember { mutableStateOf(false) }
    val warnaTombol = LatarPustaka.copy(alpha = 0.6f)
    Row(
        Modifier.fillMaxWidth().background(if (isCollapsed) LatarPustaka else Color.Transparent)
            .statusBarsPadding().height(56.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TombolBulatDetail(IkonDetail.Kembali, "Kembali", 40.dp, 22.dp, warnaTombol,
            warnaIkon = Color.White, onClick = onBack)
        Text(if (isCollapsed) title else "", Modifier.weight(1f).padding(horizontal = 12.dp),
            color = TeksPustaka, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (menuActions.isNotEmpty()) {
            Box {
                TombolBulatDetail(IkonDetail.Opsi, menuLabel, 40.dp, 22.dp, warnaTombol,
                    warnaIkon = Color.White, onClick = { showMenu = true })
                val bentuk = RoundedCornerShape(14.dp)
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.width(240.dp).border(1.dp, GarisPustaka, bentuk),
                    shape = bentuk,
                    containerColor = KartuPustaka
                ) {
                    menuActions.forEach { aksi ->
                        DropdownMenuItem(
                            text = { Text(aksi.label, color = if (aksi.destruktif) DarkAppColors.error else TeksPustaka,
                                fontSize = 15.sp) },
                            modifier = Modifier.height(48.dp),
                            onClick = {
                                showMenu = false
                                aksi.onClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

/** Kolase detail menggunakan empat petak tetap; kartu Pustaka mempertahankan susunan lamanya. */
@Composable
fun PlaylistCollageCover(
    coverUri: String?,
    songs: List<Song>,
    modifier: Modifier = Modifier,
    jarak: Dp = 0.dp,
    warnaKosong: Color? = null,
    gayaDetail: Boolean = false
) {
    val bentuk = RoundedCornerShape(0.dp)
    Box(
        modifier.fillMaxSize().background(if (gayaDetail) GarisPustaka else warnaKosong ?: SurfaceHigh),
        contentAlignment = Alignment.Center
    ) {
        when {
            !coverUri.isNullOrBlank() -> AsyncImage(
                model = File(coverUri),
                contentDescription = "Sampul daftar putar",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            songs.isEmpty() -> {
                if (!gayaDetail && warnaKosong == null) {
                    Icon(AppIcons.Library, "Daftar putar kosong", Modifier.size(72.dp), tint = TextMuted)
                }
            }
            !gayaDetail && songs.size == 1 -> {
                val lagu = songs.first()
                AlbumArt(lagu, Modifier.fillMaxSize(), bentuk, 260.dp,
                    fallbackColor = warnaKosong ?: lagu.coverColor)
            }
            else -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(jarak)) {
                repeat(2) { baris ->
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(jarak)) {
                        repeat(2) { kolom ->
                            val petak = baris * 2 + kolom
                            val lagu = if (gayaDetail) songs.getOrNull(petak) else songs[petak % songs.size]
                            val ukuran = Modifier.weight(1f).fillMaxHeight()
                            val abuPetak = if ((baris + kolom) % 2 == 0) GarisPustaka else AbuSampulCari
                            if (lagu == null) {
                                Box(ukuran.background(abuPetak))
                            } else {
                                val fallback = if (gayaDetail) abuPetak else warnaKosong ?: lagu.coverColor
                                AlbumArt(lagu, ukuran, bentuk, 130.dp, fallbackColor = fallback)
                            }
                        }
                    }
                }
            }
        }
    }
}
