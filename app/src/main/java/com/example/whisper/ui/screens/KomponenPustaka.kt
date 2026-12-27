package com.example.whisper.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.AppIcons

internal val LatarPustaka = Color(0xFF0B0B0F)
internal val KartuPustaka = Color(0xFF1C1C21)
internal val GarisPustaka = Color(0xFF2C2C32)
internal val TeksPustaka = Color(0xFFF5F5F7)
internal val RedupPustaka = Color(0xFFA1A1A9)

internal enum class IkonPustaka(val svg: String) {
    PLUS("M12 5v14M5 12h14"),
    HATI("M12 20.5s-7.5-4.6-9.2-9.5C1.7 7.8 3.6 4.8 6.9 4.8c1.9 0 3.6 1 5.1 3 1.5-2 3.2-3 5.1-3 3.3 0 5.2 3 4.1 6.2-1.7 4.9-9.2 9.5-9.2 9.5z"),
    HP("M11 18h2"),
    DAFTAR("M4 7h11M4 12h8M4 17h8M18 11v8M14 15h8"),
    RIWAYAT("M12 7.5V12l3 2"),
    CARI("M16 16l4.5 4.5"),
    URUT("M4 7h16M7 12h10M10 17h4"),
    PUTAR("M7 4.5v15l12-7.5z"),
    ACAK("M16 3h5v5M4 20L21 3M21 16v5h-5M15 15l6 6")
}

@Composable
internal fun IkonPustaka(ikon: IkonPustaka, ukuran: Dp, warna: Color = TeksPustaka, isi: Boolean = false) {
    val path = remember(ikon) {
        PathParser().parsePathString(ikon.svg).toPath().apply {
            when (ikon) {
                IkonPustaka.HP -> addRoundRect(RoundRect(Rect(7f, 3f, 17f, 21f), CornerRadius(2f)))
                IkonPustaka.RIWAYAT -> addOval(Rect(3.5f, 3.5f, 20.5f, 20.5f))
                IkonPustaka.CARI -> addOval(Rect(4.5f, 4.5f, 17.5f, 17.5f))
                else -> Unit
            }
        }
    }
    Canvas(Modifier.size(ukuran)) {
        val skala = size.width / 24f
        scale(skala, skala, pivot = Offset.Zero) {
            if (isi) drawPath(path, warna) else drawPath(path, warna,
                style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun HeaderPustaka(onSettings: () -> Unit, onBuat: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Pustaka", Modifier.weight(1f), color = TeksPustaka, fontSize = 30.sp, lineHeight = 36.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
        IconButton(onClick = onSettings, modifier = Modifier.size(44.dp)) {
            Icon(AppIcons.Settings, "Pengaturan", tint = TeksPustaka, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onBuat, modifier = Modifier.size(44.dp).background(KartuPustaka, CircleShape)
            .border(1.dp, GarisPustaka, CircleShape).semantics { contentDescription = "Daftar putar baru" }) {
            IkonPustaka(IkonPustaka.PLUS, 22.dp, Color.White)
        }
    }
}

@Composable
internal fun PintasanPustaka(tab: TabPustaka, modifier: Modifier, onClick: () -> Unit) {
    val ikon = when (tab) {
        TabPustaka.FAVORIT -> IkonPustaka.HATI
        TabPustaka.DI_HP -> IkonPustaka.HP
        TabPustaka.DAFTAR_PUTAR -> IkonPustaka.DAFTAR
        TabPustaka.RIWAYAT -> IkonPustaka.RIWAYAT
    }
    val shape = RoundedCornerShape(20.dp)
    Column(modifier.heightIn(min = 84.dp).clip(shape).background(KartuPustaka).border(1.dp, GarisPustaka, shape)
        .clickable(role = Role.Button, onClick = onClick).padding(14.dp)) {
        IkonPustaka(ikon, 24.dp)
        Spacer(Modifier.height(12.dp))
        Text(if (tab == TabPustaka.FAVORIT) "Disukai" else tab.label, color = TeksPustaka,
            fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
    }
}


@Composable
internal fun JudulBagianPustaka(judul: String, onLihat: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(judul, Modifier.weight(1f), color = TeksPustaka, fontSize = 20.sp, lineHeight = 26.sp,
            fontWeight = FontWeight.Bold)
        Text("Lihat semua", Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onLihat)
            .padding(horizontal = 8.dp, vertical = 12.dp), color = RedupPustaka, fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun KartuRiwayatPustaka(song: Song, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val aksi = if (onLongClick == null) Modifier.clickable(onClick = onClick)
    else Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    Column(Modifier.width(130.dp).clip(RoundedCornerShape(14.dp)).then(aksi)) {
        AlbumArt(song, Modifier.size(130.dp), RoundedCornerShape(14.dp), 130.dp, fallbackColor = GarisPustaka)
        Spacer(Modifier.height(8.dp))
        Text(song.title, color = TeksPustaka, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(song.artist, color = RedupPustaka, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun <T> CariDanUrutPustaka(
    query: String, onQuery: (String) -> Unit, hint: String, pilihan: List<T>, aktif: T,
    label: (T) -> String, onUrut: (T) -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = query, onValueChange = onQuery, singleLine = true,
            modifier = Modifier.weight(1f).height(50.dp).clip(CircleShape).background(KartuPustaka)
                .border(1.5.dp, GarisPustaka, CircleShape).semantics { contentDescription = hint },
            textStyle = TextStyle(color = TeksPustaka, fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            cursorBrush = SolidColor(TeksPustaka),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            decorationBox = { inner ->
                Row(Modifier.fillMaxSize().padding(start = 14.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IkonPustaka(IkonPustaka.CARI, 20.dp, RedupPustaka)
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text(hint, color = RedupPustaka, fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        inner()
                    }
                    if (query.isNotEmpty()) {
                        Text("×", Modifier.clip(CircleShape).clickable(onClickLabel = "Hapus pencarian") { onQuery("") }
                            .padding(horizontal = 8.dp, vertical = 4.dp), color = RedupPustaka, fontSize = 20.sp)
                    }
                }
            }
        )
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(50.dp).border(1.5.dp, GarisPustaka, CircleShape)
                .semantics { contentDescription = "Urutkan" }) {
                IkonPustaka(IkonPustaka.URUT, 22.dp)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = KartuPustaka) {
                pilihan.forEach { opsi ->
                    DropdownMenuItem(
                        text = { Text(label(opsi), color = if (opsi == aktif) TeksPustaka else RedupPustaka) },
                        trailingIcon = { if (opsi == aktif) Text("✓", color = TeksPustaka) },
                        onClick = { onUrut(opsi); menu = false }
                    )
                }
            }
        }
    }
}

@Composable
internal fun SegmenPustaka(aktif: TabPustaka, onTab: (TabPustaka) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(CircleShape).background(KartuPustaka)
        .border(1.dp, GarisPustaka, CircleShape).padding(4.dp).selectableGroup()) {
        TabPustaka.entries.forEach { tab ->
            val selected = tab == aktif
            Box(Modifier.weight(1f).heightIn(min = 36.dp).clip(RoundedCornerShape(18.dp))
                .background(if (selected) TeksPustaka else Color.Transparent)
                .selectable(selected, role = Role.Tab, onClick = { onTab(tab) }), contentAlignment = Alignment.Center) {
                Text(tab.label, color = if (selected) LatarPustaka else RedupPustaka, fontSize = 12.5.sp,
                    lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun TeksKosongPustaka(teks: String) {
    Text(teks, Modifier.fillMaxWidth().padding(vertical = 24.dp), color = RedupPustaka,
        fontSize = 14.sp, textAlign = TextAlign.Center)
}

@Composable
internal fun InfoBarisPustaka(judul: String, detail: String, warnaJudul: Color = TeksPustaka, ukuranDetail: Int = 13) {
    Column {
        Text(judul, color = warnaJudul, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detail, color = RedupPustaka, fontSize = ukuranDetail.sp, lineHeight = (ukuranDetail + 5).sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
