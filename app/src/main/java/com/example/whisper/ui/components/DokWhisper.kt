package com.example.whisper.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.whisper.ui.navigation.Screen
import com.example.whisper.ui.screens.AbuSampulCari
import com.example.whisper.viewmodels.PlayerProgressState
import kotlinx.coroutines.flow.StateFlow
import com.example.whisper.ui.theme.Motion
import com.example.whisper.ui.theme.DarkAppColors

// Ruang untuk dok dalam keadaan terbuka termasuk jarak bawah, tanpa inset sistem.
internal val LocalTinggiDok = compositionLocalOf { 0.dp }
internal val JarakBawahDok = 20.dp
private val LatarDok = Color(0xFF1C1C21)
private val GarisDok = Color(0xFF2C2C32)
private val TeksDok = DarkAppColors.textPrimary
private val TeksRedupDok = Color(0xFFA1A1A9)
internal val TinggiMinimumBarisPemutarDok = 44.dp
private val PaddingAtasPemutarDok = 12.dp
private val PaddingBawahPemutarDok = 10.dp
private val TinggiProgresDok = 2.dp
private val TinggiTabDok = 50.dp
private val PaddingAtasTabDok = 8.dp
private val PaddingBawahTabDok = 10.dp
private val PaddingBawahTanpaTab = 8.dp

internal fun tinggiDokTerbuka(tinggiBarisPemutar: Dp, adaLagu: Boolean, adaTab: Boolean): Dp {
    val tinggiPemutar = if (adaLagu) {
        tinggiBarisPemutar + PaddingAtasPemutarDok + PaddingBawahPemutarDok + TinggiProgresDok
    } else 0.dp
    val tinggiNavigasi = when {
        adaTab -> TinggiTabDok + PaddingAtasTabDok + PaddingBawahTabDok
        adaLagu -> PaddingBawahTanpaTab
        else -> 0.dp
    }
    return tinggiPemutar + tinggiNavigasi
}

private fun ikonDok(nama: String, data: String, isi: Boolean = false): ImageVector {
    val tinta = SolidColor(Color.White)
    return ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).addPath(
        pathData = addPathNodes(data),
        fill = if (isi) tinta else null,
        stroke = if (isi) null else tinta,
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val BerandaDok = ikonDok("BerandaDok", "M4 11l8-7 8 7v9a1 1 0 0 1-1 1h-4v-6H9v6H5a1 1 0 0 1-1-1z")
private val PustakaDok = ikonDok("PustakaDok", "M5 4v16M10 4v16M15 5l4 15")
private val CariDok = ikonDok("CariDok", "M4.5 11a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0-13 0M16 16l4.5 4.5")
private val BarengDok = ikonDok(
    "BarengDok", "M5.8 9a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0-6.4 0" +
        "M3.5 19c.6-3 3-4.5 5.5-4.5s4.9 1.5 5.5 4.5M16 6.2a3 3 0 0 1 0 5.6M18.5 14.8c1.4.7 2.3 2 2.6 4.2"
)
private val PutarDok = ikonDok("PutarDok", "M7 4.5v15l12-7.5z", isi = true)
private val TabDok = listOf(
    Screen.Beranda to BerandaDok, Screen.Pustaka to PustakaDok,
    Screen.Cari to CariDok, Screen.Together to BarengDok
)

@Composable
private fun ProgresDok(playbackProgress: StateFlow<PlayerProgressState>) {
    val progress by playbackProgress.collectAsStateWithLifecycle()
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(TinggiProgresDok).background(GarisDok)) {
        Box(Modifier.fillMaxWidth(progress.fraction.coerceIn(0f, 1f)).height(TinggiProgresDok).background(TeksDok))
    }
}

@Composable
internal fun DokWhisper(
    keadaan: KeadaanDok,
    tampilkanNavigasi: Boolean,
    currentRoute: String,
    song: Song?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    playbackProgress: StateFlow<PlayerProgressState>,
    shouldAnimate: Boolean,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onExpandDock: () -> Unit,
    onPlayerRowHeightChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    adaUndangan: Boolean = false
) {
    val menciut = song != null && tampilkanNavigasi && keadaan == KeadaanDok.MENCIUT
    val bentuk = RoundedCornerShape(28.dp)
    val penciutan by animateFloatAsState(
        targetValue = if (menciut) 1f else 0f,
        animationSpec = if (shouldAnimate) Motion.Gentle else snap(),
        label = "Penciutan dok"
    )
    val klikKartu = if (menciut) {
        Modifier.clickable(role = Role.Button, onClickLabel = "Tampilkan tab", onClick = onExpandDock)
    } else Modifier
    Column(modifier.fillMaxWidth().clip(bentuk).background(LatarDok).border(1.dp, GarisDok, bentuk)
        .then(klikKartu)) {
        if (song != null) {
            if (penciutan > 0f) {
                Box(Modifier.fillMaxWidth().height(12.dp * penciutan), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.size(36.dp, 4.dp * penciutan).background(AbuSampulCari, RoundedCornerShape(2.dp)))
                }
            }
            BarisPemutarDok(
                song, isPlaying, isBuffering, onOpenPlayer, onTogglePlayPause, onNext,
                paddingAtas = PaddingAtasPemutarDok - 4.dp * penciutan,
                onHeightChanged = onPlayerRowHeightChanged,
                modifier = Modifier.fillMaxWidth()
            )
            ProgresDok(playbackProgress)
            if (tampilkanNavigasi) {
                Spacer(Modifier.height(12.dp * penciutan))
            } else {
                Spacer(Modifier.height(PaddingBawahTanpaTab))
            }
        }
        if (tampilkanNavigasi) {
            val peredam = Motion.Gentle.dampingRatio
            val kekakuan = Motion.Gentle.stiffness
            AnimatedVisibility(
                visible = !menciut,
                enter = if (shouldAnimate) {
                    fadeIn(Motion.Gentle) + slideInVertically(spring(peredam, kekakuan)) { it } +
                        expandVertically(spring(peredam, kekakuan), expandFrom = Alignment.Top)
                } else fadeIn(snap()),
                exit = if (shouldAnimate) {
                    fadeOut(Motion.Gentle) + slideOutVertically(spring(peredam, kekakuan)) { it } +
                        shrinkVertically(spring(peredam, kekakuan), shrinkTowards = Alignment.Top)
                } else fadeOut(snap())
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp,
                    top = PaddingAtasTabDok, bottom = PaddingBawahTabDok)) {
                    TabDok.forEach { (tab, icon) ->
                        TabNavigasiDok(tab, icon, currentRoute, onNavigate, Modifier.weight(1f), adaUndangan,
                            aktifDitekan = !menciut)
                    }
                }
            }
        }
    }
}

@Composable
private fun TabNavigasiDok(
    tab: Screen,
    icon: ImageVector,
    currentRoute: String,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier,
    adaUndangan: Boolean,
    aktifDitekan: Boolean
) {
    val aktif = tab.route == currentRoute
    val tampilkanTitik = tab == Screen.Together && adaUndangan
    val label = if (tampilkanTitik) "Bersama, ada undangan" else if (tab == Screen.Together) "Bareng" else tab.title
    Box(
        modifier.height(TinggiTabDok)
            .clickable(enabled = aktifDitekan, role = Role.Tab) { onNavigate(tab) }
            .semantics { selected = aktif },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                Icon(icon, label, Modifier.size(22.dp), tint = if (aktif) TeksDok else TeksRedupDok)
                if (tampilkanTitik) {
                    Box(Modifier.align(Alignment.TopCenter).offset(x = 6.dp, y = (-3).dp).size(10.dp)
                        .background(Color(0xFFF5F5F7), CircleShape).border(2.dp, LatarDok, CircleShape))
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(Modifier.size(4.dp).background(if (aktif) TeksDok else Color.Transparent, CircleShape))
        }
    }
}

@Composable
private fun BarisPemutarDok(
    song: Song,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    paddingAtas: Dp,
    onHeightChanged: (Int) -> Unit,
    modifier: Modifier
) {
    val bukaPemutar by rememberUpdatedState(onOpenPlayer)
    Row(
        modifier.clickable(role = Role.Button, onClickLabel = "Buka pemutar penuh", onClick = onOpenPlayer)
            .pointerInput(Unit) {
                var jarak = 0f
                var sudahBuka = false
                detectVerticalDragGestures(onDragStart = { jarak = 0f; sudahBuka = false }) { change, delta ->
                    change.consume()
                    jarak += delta
                    if (!sudahBuka && jarak < -40.dp.toPx()) {
                        sudahBuka = true
                        bukaPemutar()
                    }
                }
            }
            .padding(start = 16.dp, end = 16.dp, top = paddingAtas, bottom = PaddingBawahPemutarDok)
            .onSizeChanged { onHeightChanged(it.height) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(song, Modifier.size(TinggiMinimumBarisPemutarDok), RoundedCornerShape(10.dp), TinggiMinimumBarisPemutarDok)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = TeksDok, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artist, color = TeksRedupDok, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        KontrolPemutarDok(isPlaying, isBuffering, onTogglePlayPause, onNext)
    }
}

@Composable
private fun KontrolPemutarDok(
    isPlaying: Boolean,
    isBuffering: Boolean,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit
) {
    val warnaIkon = Color(0xFF0B0B0F)
    Box(
        Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onTogglePlayPause)
            .semantics { contentDescription = if (isPlaying) "Jeda musik" else "Putar musik" },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(36.dp).background(TeksDok, CircleShape), contentAlignment = Alignment.Center) {
            if (isBuffering) {
                CircularProgressIndicator(Modifier.size(18.dp), color = warnaIkon, strokeWidth = 2.dp)
            } else {
                Icon(if (isPlaying) AppIcons.Pause else PutarDok, null, Modifier.size(22.dp), tint = warnaIkon)
            }
        }
    }
    Box(
        Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onNext),
        contentAlignment = Alignment.Center
    ) {
        Icon(AppIcons.SkipNext, "Lagu berikutnya", Modifier.size(22.dp), tint = TeksDok)
    }
}
