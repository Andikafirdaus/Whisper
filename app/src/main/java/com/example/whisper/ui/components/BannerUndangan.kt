package com.example.whisper.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.together.UndanganMasuk
import com.example.whisper.together.kunci
import com.example.whisper.ui.screens.AvatarBersama
import com.example.whisper.ui.screens.GarisBersama
import com.example.whisper.ui.screens.KartuBersama
import com.example.whisper.ui.screens.RedupBersama
import com.example.whisper.ui.screens.TeksBersama
import com.example.whisper.ui.screens.TombolBersama

private const val DurasiBannerMs = 8_000L

@Composable
internal fun BannerUndangan(
    undangan: UndanganMasuk,
    terlihat: Boolean,
    animasi: Boolean,
    aksiAktif: Boolean,
    onHabis: () -> Unit,
    onGabung: () -> Unit,
    onTolak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val identitas = undangan.kunci()
    var sisa by remember(identitas) { mutableFloatStateOf(1f) }
    val habis by rememberUpdatedState(onHabis)
    LaunchedEffect(identitas, terlihat) {
        if (!terlihat) return@LaunchedEffect
        val awal = SystemClock.elapsedRealtime()
        do {
            withFrameNanos { }
            val berlalu = SystemClock.elapsedRealtime() - awal
            sisa = (1f - berlalu.toFloat() / DurasiBannerMs).coerceIn(0f, 1f)
        } while (sisa > 0f)
        habis()
    }

    Box(modifier.fillMaxWidth().statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 8.dp)) {
        AnimatedVisibility(
            visible = terlihat,
            enter = if (animasi) slideInVertically(tween(200)) { -it } else EnterTransition.None,
            exit = if (animasi) slideOutVertically(tween(150)) { -it } else ExitTransition.None
        ) {
            val bentuk = RoundedCornerShape(24.dp)
            Column(Modifier.fillMaxWidth().shadow(6.dp, bentuk).clip(bentuk).background(KartuBersama)
                .border(1.dp, Color(0xFF3A3A41), bentuk)) {
                Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.semantics { contentDescription = "Avatar pengirim undangan" }) {
                            AvatarBersama(undangan.nama, undangan.foto, ukuran = 40.dp)
                        }
                        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        }) {
                            Text("${undangan.nama} mengajakmu mendengarkan bareng", color = TeksBersama,
                                fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("Undangan bersama", color = RedupBersama, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TombolBersama("Gabung", onGabung, Modifier.semantics { contentDescription = "Gabung" },
                            utama = true, enabled = terlihat && aksiAktif, tinggi = 40.dp)
                        TombolBersama("Tolak", onTolak, Modifier.semantics { contentDescription = "Tolak" },
                            enabled = terlihat && aksiAktif, tinggi = 40.dp)
                    }
                }
                Box(Modifier.fillMaxWidth().height(3.dp).background(GarisBersama)) {
                    Box(Modifier.fillMaxWidth(sisa).height(3.dp).background(TeksBersama))
                }
            }
        }
    }
}
