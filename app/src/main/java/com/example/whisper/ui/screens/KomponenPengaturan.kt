package com.example.whisper.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

internal val LatarPengaturan = Color(0xFF0B0B0F)
internal val KartuPengaturan = Color(0xFF1C1C21)
internal val GarisPengaturan = Color(0xFF2C2C32)
internal val TeksPengaturan = Color(0xFFF5F5F7)
internal val RedupPengaturan = Color(0xFFA1A1A9)

internal val HalamanPengaturan.judul: String
    get() = when (this) {
        HalamanPengaturan.MENU -> "Pengaturan"
        HalamanPengaturan.AKUN -> "Akun"
        HalamanPengaturan.PEMUTARAN -> "Pemutaran"
        HalamanPengaturan.AUDIO -> "Audio"
        HalamanPengaturan.TAMPILAN -> "Tampilan"
        HalamanPengaturan.PENYIMPANAN -> "Penyimpanan"
        HalamanPengaturan.TENTANG -> "Tentang"
    }

internal enum class IkonPengaturan(val path: String, val oval: Rect? = null) {
    KEMBALI("M15 5l-7 7 7 7"),
    LANJUT("M9 5l7 7-7 7"),
    AKUN("M4 20c1-4 4-6 8-6s7 2 8 6", Rect(8f, 4f, 16f, 12f)),
    PEMUTARAN("M7 4.5v15l12-7.5z"),
    AUDIO("M6 20v-8M12 20V4M18 20v-5"),
    TAMPILAN("M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6L7 7M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4", Rect(8f, 8f, 16f, 16f)),
    PENYIMPANAN("M5 6v6c0 1.7 3.1 3 7 3s7-1.3 7-3V6M5 12v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6", Rect(5f, 3f, 19f, 9f)),
    TENTANG("M12 11v6M12 7.5v.5", Rect(3f, 3f, 21f, 21f))
}

@Composable
private fun IkonPengaturan(ikon: IkonPengaturan, ukuran: Dp, warna: Color) {
    val path = remember(ikon) { PathParser().parsePathString(ikon.path).toPath() }
    Canvas(Modifier.size(ukuran)) {
        val skala = size.width / 24f
        scale(skala, skala, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            ikon.oval?.let {
                drawOval(warna, Offset(it.left, it.top), Size(it.width, it.height), style = stroke)
            }
            drawPath(path, warna, style = stroke)
        }
    }
}

@Composable
internal fun HeaderPengaturan(judul: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier.semantics { contentDescription = "Kembali" }
            ) {
                IkonPengaturan(IkonPengaturan.KEMBALI, 26.dp, TeksPengaturan)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(judul, color = TeksPengaturan, fontSize = 28.sp, lineHeight = 34.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
    }
}

@Composable
internal fun MenuPengaturan(onOpen: (HalamanPengaturan) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        daftarMenuPengaturan().forEach { grup ->
            KartuPengaturan {
                grup.forEachIndexed { index, halaman ->
                    if (index != 0) PemisahPengaturan()
                    BarisMenuPengaturan(halaman) { onOpen(halaman) }
                }
            }
        }
    }
}


@Composable
private fun BarisMenuPengaturan(halaman: HalamanPengaturan, onClick: () -> Unit) {
    val (subjudul, ikon) = when (halaman) {
        HalamanPengaturan.MENU -> return
        HalamanPengaturan.AKUN -> "Profil, kode teman, privasi" to IkonPengaturan.AKUN
        HalamanPengaturan.PEMUTARAN -> "Auto Mix, timer tidur, headset" to IkonPengaturan.PEMUTARAN
        HalamanPengaturan.AUDIO -> "Equalizer" to IkonPengaturan.AUDIO
        HalamanPengaturan.TAMPILAN -> "Lirik dan animasi" to IkonPengaturan.TAMPILAN
        HalamanPengaturan.PENYIMPANAN -> "Cache, riwayat, log" to IkonPengaturan.PENYIMPANAN
        HalamanPengaturan.TENTANG -> "Versi, credit, pembaruan" to IkonPengaturan.TENTANG
    }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 72.dp).padding(start = 14.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).background(GarisPengaturan, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center) {
            IkonPengaturan(ikon, 22.dp, Color.White)
        }
        Column(Modifier.weight(1f)) {
            Text(halaman.judul, color = TeksPengaturan, fontSize = 16.sp, lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold)
            Text(subjudul, color = RedupPengaturan, fontSize = 13.sp, lineHeight = 18.sp)
        }
        IkonPengaturan(IkonPengaturan.LANJUT, 20.dp, RedupPengaturan)
    }
}

@Composable
internal fun KartuPengaturan(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(KartuPengaturan)
        .border(1.dp, GarisPengaturan, shape)) { content() }
}

@Composable
internal fun PemisahPengaturan() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(GarisPengaturan))
}

@Composable
internal fun LabelPengaturan(judul: String) {
    Text(judul, modifier = Modifier.padding(top = 28.dp, bottom = 10.dp),
        color = RedupPengaturan, fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em)
}

@Composable
internal fun JudulBarisPengaturan(judul: String, warna: Color = TeksPengaturan) {
    Text(judul, color = warna, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun SubjudulPengaturan(teks: String) {
    Text(teks, color = RedupPengaturan, fontSize = 12.sp, lineHeight = 16.sp)
}

@Composable
internal fun BarisPengaturan(
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null
) {
    IsiBarisPengaturan(title, subtitle,
        modifier = if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)) {
        if (value != null) {
            Text(value, color = RedupPengaturan, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.End)
        }
        if (onClick != null) IkonPengaturan(IkonPengaturan.LANJUT, 20.dp, RedupPengaturan)
    }
}

@Composable
private fun IsiBarisPengaturan(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    titleColor: Color = TeksPengaturan,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            JudulBarisPengaturan(title, titleColor)
            if (subtitle != null) SubjudulPengaturan(subtitle)
        }
        trailing()
    }
}

@Composable
internal fun SaklarPengaturan(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    enabled: Boolean = true
) {
    IsiBarisPengaturan(title, subtitle, titleColor = if (enabled) TeksPengaturan else RedupPengaturan) {
        Box(
            Modifier.size(52.dp, 44.dp).clip(CircleShape).toggleable(
                value = checked, enabled = enabled && onCheckedChange != null, role = Role.Switch,
                onValueChange = { onCheckedChange?.invoke(it) }
            ).semantics { contentDescription = title },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(48.dp, 28.dp).background(
                    if (checked) TeksPengaturan else GarisPengaturan, CircleShape
                ).padding(horizontal = 4.dp),
                contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(Modifier.size(20.dp).background(if (checked) LatarPengaturan else RedupPengaturan, CircleShape))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T> PilihanPengaturan(
    pilihan: List<Pair<T, String>>,
    terpilih: T,
    onPilih: (T) -> Unit
) {
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pilihan.forEach { (nilai, label) ->
            val aktif = nilai == terpilih
            val shape = RoundedCornerShape(18.dp)
            Box(
                Modifier.heightIn(min = 36.dp).clip(shape)
                    .background(if (aktif) TeksPengaturan else LatarPengaturan)
                    .then(if (aktif) Modifier else Modifier.border(1.dp, GarisPengaturan, shape))
                    .selectable(selected = aktif, role = Role.RadioButton, onClick = { onPilih(nilai) })
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (aktif) LatarPengaturan else RedupPengaturan,
                    fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun TombolPengaturan(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    utama: Boolean = false,
    tinggi: Dp = 44.dp,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier.heightIn(min = tinggi).clip(shape)
            .background(if (utama && enabled) TeksPengaturan else Color.Transparent)
            .then(if (utama && enabled) Modifier else Modifier.border(1.dp, GarisPengaturan, shape))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val warna = when {
            !enabled -> RedupPengaturan
            utama -> LatarPengaturan
            else -> TeksPengaturan
        }
        CompositionLocalProvider(LocalContentColor provides warna) {
            ProvideTextStyle(TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun DialogPengaturan(
    judul: String,
    onDismiss: () -> Unit,
    labelBatal: String,
    labelUtama: String,
    onConfirm: () -> Unit,
    tampilkanAksi: Boolean = true,
    isi: @Composable () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(24.dp)
        Column(
            Modifier.fillMaxWidth().clip(shape).background(KartuPengaturan)
                .border(1.dp, GarisPengaturan, shape).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(judul, color = TeksPengaturan, fontSize = 18.sp, lineHeight = 24.sp,
                fontWeight = FontWeight.Bold)
            CompositionLocalProvider(LocalContentColor provides RedupPengaturan) {
                ProvideTextStyle(TextStyle(fontSize = 14.sp, lineHeight = 20.sp), content = isi)
            }
            if (tampilkanAksi) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TombolPengaturan(onClick = onDismiss) { Text(labelBatal) }
                    TombolPengaturan(onClick = onConfirm, utama = true) { Text(labelUtama) }
                }
            }
        }
    }
}

