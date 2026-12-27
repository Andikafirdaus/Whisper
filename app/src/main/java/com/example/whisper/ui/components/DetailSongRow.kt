package com.example.whisper.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.screens.GarisPustaka
import com.example.whisper.ui.screens.RedupPustaka
import com.example.whisper.ui.screens.TeksPustaka
import com.example.whisper.ui.screens.formatDurasiLagu
import com.example.whisper.ui.theme.DarkAppColors

internal enum class GayaBarisDetail { Artis, Bernomor, Lokal }

@Composable
internal fun BarisLaguDetail(
    lagu: Song,
    gaya: GayaBarisDetail,
    onPutar: () -> Unit,
    nomor: Int? = null,
    sedangDiputar: Boolean = false,
    akhir: @Composable () -> Unit
) {
    val artis = gaya == GayaBarisDetail.Artis
    val lokal = gaya == GayaBarisDetail.Lokal
    Row(
        Modifier.fillMaxWidth().height(if (artis) 56.dp else 52.dp)
            .clickable(onClick = onPutar).padding(horizontal = if (lokal) 8.dp else 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (gaya) {
            GayaBarisDetail.Artis -> ThumbnailArt(lagu.thumbnailUrl, "Sampul lagu",
                Modifier.size(56.dp), RoundedCornerShape(12.dp), GarisPustaka)
            GayaBarisDetail.Bernomor -> Text(nomor?.toString().orEmpty(), Modifier.width(28.dp),
                color = RedupPustaka, fontSize = 15.sp)
            GayaBarisDetail.Lokal -> AlbumArt(lagu, Modifier.size(52.dp), RoundedCornerShape(10.dp),
                52.dp, fallbackColor = GarisPustaka)
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (sedangDiputar) Icon(AppIcons.MusicNote, "Sedang diputar", Modifier.size(14.dp), tint = TeksPustaka)
                Text(lagu.title, color = TeksPustaka, fontSize = if (lokal) 15.sp else 16.sp,
                    fontWeight = when {
                        artis -> FontWeight.Bold
                        lokal -> FontWeight.Medium
                        else -> FontWeight.SemiBold
                    }, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (lagu.artist.isNotBlank()) {
                Text(lagu.artist, color = RedupPustaka,
                    fontSize = if (artis) 14.sp else if (lokal) 12.sp else 13.sp,
                    lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (lokal && lagu.durationMs > 0) {
            Text(formatDurasiLagu(lagu.durationMs), color = DarkAppColors.textMuted, fontSize = 12.sp)
        }
        akhir()
    }
}

@Composable
internal fun OpsiLaguDetail(ukuran: Dp, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
        Icon(IkonDetail.Opsi, "Opsi lagu", Modifier.size(ukuran), tint = RedupPustaka)
    }
}
