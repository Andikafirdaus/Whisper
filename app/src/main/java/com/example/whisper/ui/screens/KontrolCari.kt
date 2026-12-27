package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.ui.components.IkonCari

internal enum class TampilanCari { Jelajah, Fokus, Saran, Hasil }

internal fun tentukanTampilanCari(
    fokus: Boolean,
    kueri: String,
    sedangMengetik: Boolean,
    sudahMencari: Boolean
): TampilanCari = when {
    !fokus -> TampilanCari.Jelajah
    kueri.isBlank() -> TampilanCari.Fokus
    sudahMencari -> TampilanCari.Hasil
    sedangMengetik -> TampilanCari.Saran
    else -> TampilanCari.Fokus
}

@Composable
internal fun TombolKolomCari(onClick: () -> Unit) {
    BidangCari(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 16.dp),
        onClick = onClick
    ) {
        PlaceholderCari()
    }
}

@Composable
internal fun KolomCari(
    kueri: String,
    focusRequester: FocusRequester,
    onUbah: (String) -> Unit,
    onCari: () -> Unit,
    onBatal: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = kueri,
            onValueChange = onUbah,
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = TeksCari, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
            ),
            cursorBrush = SolidColor(TeksCari),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onCari() }),
            decorationBox = { input ->
                BidangCari(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (kueri.isEmpty()) PlaceholderCari()
                        input()
                    }
                    if (kueri.isNotEmpty()) {
                        IconButton(onClick = { onUbah("") }, modifier = Modifier.size(40.dp)) {
                            Box(Modifier.size(26.dp).background(AbuSampulCari, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(IkonCari.Tutup, "Kosongkan pencarian", Modifier.size(14.dp), tint = TeksCari)
                            }
                        }
                    }
                }
            }
        )
        TextButton(onClick = onBatal) {
            Text("Batal", color = TeksCari, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun BidangCari(
    modifier: Modifier,
    onClick: (() -> Unit)? = null,
    konten: @Composable RowScope.() -> Unit
) {
    val bentuk = RoundedCornerShape(25.dp)
    Row(
        modifier.height(56.dp).clip(bentuk).background(KartuCari).border(1.5.dp, GarisCari, bentuk)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(IkonCari.Cari, null, Modifier.size(22.dp), tint = RedupCari)
        konten()
    }
}

@Composable
private fun PlaceholderCari() {
    Text("Lagu, artis, album", color = RedupCari, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
}

@Composable
internal fun CariCepat(onCari: (String) -> Unit) {
    JudulCari("Cari cepat")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(listOf("Lagu baru", "Live konser", "Akustik", "Remix")) { nama ->
            Text(
                nama,
                Modifier.kartuCari(50).clickable(role = Role.Button) { onCari(nama) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                color = TeksCari, fontSize = 14.sp
            )
        }
    }
}
