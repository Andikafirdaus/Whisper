package com.example.whisper.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ikon khusus mockup Cari dan Jelajah. */
internal object IkonCari {
    val Cari by lazy { vector("Cari", lingkaran(11f, 11f, 6.5f) + " M16 16l4.5 4.5") }
    val Jam by lazy { vector("Jam", lingkaran(12f, 12f, 8.5f) + " M12 7.5V12l3 2") }
    val Tutup by lazy { vector("Tutup", "M6 6l12 12M18 6L6 18") }
    val Tren by lazy { vector("Tren", "M3 17l6-6 4 4 8-8 M15 7h6v6") }
    val Santai by lazy { vector("Santai", "M3 12c3-4.5 6-4.5 9 0s6 4.5 9 0") }
    val Semangat by lazy { vector("Semangat", "M13 3L5 14h6l-1 7 8-11h-6z") }
    val Fokus by lazy { vector("Fokus", lingkaran(12f, 12f, 8f) + " " + lingkaran(12f, 12f, 3f)) }
    val Sedih by lazy { vector("Sedih", "M12 3.5c3.5 4.2 6 7.2 6 10.3a6 6 0 0 1-12 0c0-3.1 2.5-6.1 6-10.3z") }
    val Putar by lazy { vector("Putar", "M7 4.5v15l12-7.5z", isi = true) }
    val Pengaturan by lazy {
        vector("Pengaturan", "M10 3h4l.5 2.6 1.8 1L19 5.7l2 3.5-2 1.7v2.2l2 1.7-2 3.5-2.7-.9-1.8 1-.5 2.6h-4l-.5-2.6-1.8-1-2.7.9-2-3.5 2-1.7v-2.2L3 9.2l2-3.5 2.7.9 1.8-1z " + lingkaran(12f, 12f, 3f))
    }

    private fun lingkaran(x: Float, y: Float, r: Float): String =
        "M${x - r} $y a$r $r 0 1 0 ${2 * r} 0 a$r $r 0 1 0 ${-2 * r} 0z"

    private fun vector(nama: String, data: String, isi: Boolean = false): ImageVector {
        val warna = SolidColor(Color.White)
        return ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).addPath(
            pathData = addPathNodes(data),
            fill = if (isi) warna else null,
            stroke = if (isi) null else warna,
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
    }
}
