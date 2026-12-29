package com.example.whisper.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Ikon mockup khusus layar utama pemutar. */
internal object IkonPemutar {
    val Lirik by lazy {
        vector("Lirik") {
            garis("M5 4.5h14a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-6l-4 3.5V16.5H5a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2z M7.5 9.5h9 M7.5 12.5h5.5", 1.9f)
        }
    }
    val Bareng by lazy {
        vector("Bareng") {
            garis("M5.8 9a3.2 3.2 0 1 0 6.4 0a3.2 3.2 0 1 0-6.4 0z M3.5 19c.6-3 3-4.5 5.5-4.5s4.9 1.5 5.5 4.5 M16 6.2a3 3 0 0 1 0 5.6M18.5 14.8c1.4.7 2.3 2 2.6 4.2", 1.8f)
        }
    }
    val Antrean by lazy {
        vector("Antrean") {
            garis("M4 7h12 M4 12h8 M4 17h6", 1.9f)
            garis("M15 13.2v7l5.5-3.5z", 1.9f, isi = true)
        }
    }
    val Sebelumnya by lazy {
        vector("Sebelumnya") {
            garis("M11.5 6.2L4.5 12l7 5.8z M19.5 6.2L12.5 12l7 5.8z", 2.4f, isi = true)
        }
    }
    val Berikutnya by lazy {
        vector("Berikutnya") {
            garis("M4.5 6.2L11.5 12l-7 5.8z M12.5 6.2L19.5 12l-7 5.8z", 2.4f, isi = true)
        }
    }
    val Jeda by lazy {
        vector("Jeda") {
            garis("M7.9 4.8h1.2a1.7 1.7 0 0 1 1.7 1.7v11a1.7 1.7 0 0 1-1.7 1.7H7.9a1.7 1.7 0 0 1-1.7-1.7v-11a1.7 1.7 0 0 1 1.7-1.7z M14.9 4.8h1.2a1.7 1.7 0 0 1 1.7 1.7v11a1.7 1.7 0 0 1-1.7 1.7h-1.2a1.7 1.7 0 0 1-1.7-1.7v-11a1.7 1.7 0 0 1 1.7-1.7z", isi = true)
        }
    }
    val Putar by lazy {
        vector("Putar") { garis("M9.2 5.6v12.8L19.2 12z", 2.2f, isi = true) }
    }
    val TitikTiga by lazy {
        vector("TitikTiga") {
            for (x in listOf(5.5, 12.0, 18.5)) {
                garis("M$x 10.1a1.9 1.9 0 1 1 0 3.8a1.9 1.9 0 1 1 0-3.8z", isi = true)
            }
        }
    }

    private fun vector(nama: String, gambar: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).apply(gambar).build()

    private fun ImageVector.Builder.garis(data: String, lebar: Float = 0f, isi: Boolean = false) {
        val warna = SolidColor(Color.White)
        addPath(
            pathData = addPathNodes(data),
            fill = if (isi) warna else null,
            stroke = if (lebar > 0f) warna else null,
            strokeLineWidth = lebar,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
}
