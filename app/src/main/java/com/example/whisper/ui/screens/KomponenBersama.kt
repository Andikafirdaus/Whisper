package com.example.whisper.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

internal val LatarBersama = Color(0xFF0B0B0F)
internal val KartuBersama = Color(0xFF1C1C21)
internal val GarisBersama = Color(0xFF2C2C32)
internal val TeksBersama = Color(0xFFF5F5F7)
internal val RedupBersama = Color(0xFFA1A1A9)

internal val HijauStatusOnline = Color(0xFF34C759)

@Composable
internal fun KartuBersama(modifier: Modifier = Modifier, padding: PaddingValues = PaddingValues(16.dp), content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.fillMaxWidth().clip(shape).background(KartuBersama).border(1.dp, GarisBersama, shape).padding(padding),
        content = content)
}

@Composable
internal fun JudulBagianBersama(judul: String) {
    Text(judul, Modifier.padding(top = 24.dp, bottom = 12.dp), color = TeksBersama, fontSize = 20.sp,
        lineHeight = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em)
}

@Composable
internal fun LabelBersama(teks: String) {
    Text(teks, color = RedupBersama, fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em)
}

@Composable
internal fun AvatarBersama(nama: String, foto: String? = null, ukuran: Dp = 44.dp, online: Boolean? = null) {
    Box(Modifier.size(ukuran)) {
        Box(Modifier.matchParentSize().clip(CircleShape).background(GarisBersama), contentAlignment = Alignment.Center) {
            Text(nama.trim().take(1).uppercase().ifEmpty { "?" }, color = TeksBersama,
                fontSize = (ukuran.value * 0.36f).sp, fontWeight = FontWeight.Bold)
            if (!foto.isNullOrBlank()) {
                AsyncImage(foto, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            }
        }
        if (online != null) {
            val warna = if (online) HijauStatusOnline else Color(0xFF6B6B73)
            Box(Modifier.align(Alignment.BottomEnd).size(12.dp).background(warna, CircleShape)
                .border(2.dp, KartuBersama, CircleShape))
        }
    }
}

@Composable
internal fun TombolBersama(
    label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    utama: Boolean = false, enabled: Boolean = true, tinggi: Dp = 44.dp,
    paddingHorizontal: Dp = 24.dp
) {
    val bg = when {
        utama && enabled -> TeksBersama
        utama -> GarisBersama
        else -> Color.Transparent
    }
    val fg = if (utama && enabled) LatarBersama else if (utama) RedupBersama else if (enabled) TeksBersama else RedupBersama
    val shape = CircleShape
    Row(
        modifier.heightIn(min = tinggi).clip(shape).background(bg)
            .then(if (utama) Modifier else Modifier.border(1.dp, GarisBersama, shape))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = paddingHorizontal, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
internal fun IkonGrupBersama(ukuran: Dp = 26.dp) {
    val path = remember {
        PathParser().parsePathString(
            "M3.5 19c.6-3 3-4.5 5.5-4.5s4.9 1.5 5.5 4.5M16 6.2a3 3 0 0 1 0 5.6M18.5 14.8c1.4.7 2.3 2 2.6 4.2"
        ).toPath().apply { addOval(Rect(5.8f, 5.8f, 12.2f, 12.2f)) }
    }
    Canvas(Modifier.size(ukuran)) {
        val skala = size.width / 24f
        scale(skala, skala, pivot = Offset.Zero) {
            drawPath(path, TeksBersama, style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun IkonTigaBersama(ukuran: Dp = 22.dp) {
    Canvas(Modifier.size(ukuran)) {
        val skala = size.width / 24f
        listOf(5.5f, 12f, 18.5f).forEach { y ->
            drawCircle(RedupBersama, 1.7f * skala, Offset(12f * skala, y * skala))
        }
    }
}

@Composable
internal fun InfoBersama(judul: String, subjudul: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(judul, color = TeksBersama, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subjudul, color = RedupBersama, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}
