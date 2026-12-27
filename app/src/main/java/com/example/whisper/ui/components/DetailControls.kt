package com.example.whisper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.ui.screens.LatarPustaka
import com.example.whisper.ui.screens.RedupPustaka
import com.example.whisper.ui.screens.TeksPustaka

internal object IkonDetail {
    val Kembali by lazy { garis("Kembali", "M15 5l-7 7 7 7") }
    val Berikut by lazy { garis("Berikut", "M9 5l7 7-7 7") }
    val Acak by lazy { garis("Acak", "M16 3h5v5 M4 20L21 3 M21 16v5h-5 M15 15l6 6") }
    val Putar by lazy { ikon("Putar", "M7 4.5v15l12-7.5z", isi = true) }
    val Tambah by lazy { garis("Tambah", "M12 5v14M5 12h14") }
    val Centang by lazy { garis("Centang", "M5 12.5l4.5 4.5L19 7") }
    val Opsi by lazy {
        ikon("Opsi", listOf(5.5f, 12f, 18.5f).joinToString(" ") { y ->
            "M10.3 $y a1.7 1.7 0 1 0 3.4 0 a1.7 1.7 0 1 0 -3.4 0z"
        }, isi = true)
    }
    val Radio by lazy {
        garis("Radio", "M7.8 7.8a6 6 0 0 0 0 8.4 M16.2 7.8a6 6 0 0 1 0 8.4 " +
            "M4.9 4.9a10 10 0 0 0 0 14.2 M19.1 4.9a10 10 0 0 1 0 14.2 " +
            "M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z")
    }

    private fun garis(nama: String, jalur: String) = ikon(nama, jalur, isi = false)

    private fun ikon(nama: String, jalur: String, isi: Boolean): ImageVector {
        val putih = SolidColor(Color.White)
        return ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f)
            .addPath(
                pathData = PathParser().parsePathString(jalur).toNodes(),
                fill = if (isi) putih else null,
                stroke = if (isi) null else putih,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ).build()
    }
}

@Composable
internal fun TombolBulatDetail(
    ikon: ImageVector,
    label: String,
    ukuran: Dp,
    ukuranIkon: Dp,
    latar: Color,
    warnaIkon: Color = TeksPustaka,
    aktif: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(ukuran).clip(CircleShape).background(latar)
            .clickable(enabled = aktif, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, label, Modifier.size(ukuranIkon), tint = warnaIkon)
    }
}

@Composable
internal fun TombolKapsulDetail(label: String, onClick: () -> Unit) {
    Box(
        Modifier.height(44.dp).clip(CircleShape).background(TeksPustaka)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = LatarPustaka, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun PesanDetail(
    pesan: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    judul: String? = null,
    ukuranJudul: Int = 22
) {
    Column(
        modifier.padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        if (judul != null) {
            Text(judul, color = TeksPustaka, fontSize = ukuranJudul.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        Text(pesan, color = RedupPustaka, fontSize = 15.sp, textAlign = TextAlign.Center)
        TombolKapsulDetail("Coba lagi", onRetry)
    }
}
