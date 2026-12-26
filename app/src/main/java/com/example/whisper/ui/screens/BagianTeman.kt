package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.whisper.akun.KodeTeman
import com.example.whisper.akun.StatusAkun
import com.example.whisper.teman.StatusTeman
import com.example.whisper.teman.Teman
import com.example.whisper.teman.TemanUiState
import com.example.whisper.teman.teksStatusTeman
import com.example.whisper.together.IzinAjak
import com.example.whisper.together.putuskanBolehAjak
import com.example.whisper.ui.components.AppIcons

private val LatarTeman = Color(0xFF0B0B0F)
private val KartuTeman = Color(0xFF1C1C21)
private val GarisTeman = Color(0xFF2C2C32)
private val TeksTeman = Color(0xFFF5F5F7)
private val TeksSekunderTeman = Color(0xFFA1A1A9)

internal fun LazyListScope.bagianTeman(
    state: TemanUiState,
    onUbahKode: (String) -> Unit,
    onTambah: () -> Unit,
    onTerima: (String) -> Unit,
    onTolak: (String) -> Unit,
    onHapus: (String) -> Unit,
    onOpenSettings: () -> Unit,
    sudahDiajak: Set<String>,
    sedangDiajak: String?,
    ajakanSibuk: Boolean,
    onAjak: (String) -> Unit
) {
    item(key = "bagian_teman") {
        val sibuk = state.sedangMenambah || state.uidSedangDiproses != null
        var konfirmasi by remember(state.statusAkun) { mutableStateOf<Teman?>(null) }
        Column(
            Modifier.fillMaxWidth().background(LatarTeman).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Teman", color = TeksTeman, style = MaterialTheme.typography.titleLarge)
            if (state.statusAkun !is StatusAkun.Masuk) {
                PanelTeman {
                    Text("Masuk dengan Google untuk menambah teman.", color = TeksSekunderTeman)
                    TombolTeman("Pengaturan", onOpenSettings)
                }
            } else {
                PanelTeman {
                    OutlinedTextField(
                        value = state.kodeInput,
                        onValueChange = onUbahKode,
                        label = { Text("Kode teman (8 karakter)", color = TeksSekunderTeman) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !sibuk,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TeksSekunderTeman,
                            unfocusedBorderColor = GarisTeman,
                            focusedTextColor = TeksTeman,
                            unfocusedTextColor = TeksTeman,
                            disabledTextColor = TeksSekunderTeman,
                            cursorColor = TeksTeman
                        )
                    )
                    Button(
                        onClick = onTambah,
                        enabled = !sibuk && state.kodeInput.length == KodeTeman.PANJANG,
                        colors = ButtonDefaults.buttonColors(containerColor = TeksTeman, contentColor = LatarTeman)
                    ) {
                        if (state.sedangMenambah) {
                            CircularProgressIndicator(Modifier.size(16.dp), color = TeksTeman, strokeWidth = 2.dp)
                        } else Text("Tambah")
                    }
                    state.pesanHasil?.let { Text(it, color = TeksSekunderTeman) }
                }
                if (state.permintaanMasuk.isNotEmpty()) {
                    Text("Permintaan (${state.permintaanMasuk.size})", color = TeksTeman)
                }
                for (permintaan in state.permintaanMasuk) {
                    PanelTeman {
                        ProfilTeman(permintaan.nama, permintaan.urlFoto)
                        Row {
                            TombolTeman("Terima", { onTerima(permintaan.uid) }, !sibuk)
                            TombolTeman("Tolak", { onTolak(permintaan.uid) }, !sibuk)
                        }
                    }
                }
                DaftarTeman(state, sibuk, sudahDiajak, sedangDiajak, ajakanSibuk, onAjak) { konfirmasi = it }
            }
        }
        konfirmasi?.let { teman ->
            AlertDialog(
                onDismissRequest = { konfirmasi = null },
                containerColor = KartuTeman,
                title = { Text("Hapus teman?", color = TeksTeman) },
                text = { Text("${teman.nama} akan dihapus dari kedua daftar teman.", color = TeksSekunderTeman) },
                confirmButton = {
                    TombolTeman("Hapus", {
                        konfirmasi = null
                        onHapus(teman.uid)
                    }, !sibuk)
                },
                dismissButton = { TombolTeman("Batal", { konfirmasi = null }) }
            )
        }
    }
}

@Composable
private fun DaftarTeman(
    state: TemanUiState,
    sibuk: Boolean,
    sudahDiajak: Set<String>,
    sedangDiajak: String?,
    ajakanSibuk: Boolean,
    onAjak: (String) -> Unit,
    onKonfirmasi: (Teman) -> Unit
) {
    Text("Teman", color = TeksTeman)
    state.galatDaftar?.let { Text(it, color = TeksSekunderTeman) }
    if (state.daftarTeman.isEmpty() && state.galatDaftar == null) {
        PanelTeman {
            Text(
                if (state.memuatTeman) "Memuat daftar teman…"
                else "Belum ada teman. Bagikan kode temanmu dari Pengaturan > Akun.",
                color = TeksSekunderTeman
            )
        }
    }
    for (teman in state.daftarTeman) {
        PanelTeman {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    ProfilTeman(teman.nama, teman.urlFoto, state.statusTeman[teman.uid] ?: StatusTeman())
                }
                val izin = putuskanBolehAjak(
                    state.statusTeman[teman.uid]?.online == true, teman.uid in sudahDiajak, ajakanSibuk
                )
                if (izin == IzinAjak.SedangMemproses && sedangDiajak == teman.uid) {
                    CircularProgressIndicator(Modifier.size(16.dp), color = TeksTeman, strokeWidth = 2.dp)
                } else {
                    TextButton(onClick = { onAjak(teman.uid) }, enabled = izin == IzinAjak.Boleh) {
                        Text(
                            if (izin == IzinAjak.SudahDiajak) "Terkirim" else "Ajak",
                            color = if (izin == IzinAjak.Boleh) TeksTeman else TeksSekunderTeman,
                            maxLines = 1
                        )
                    }
                }
                MenuTeman(teman.uid, sibuk) { onKonfirmasi(teman) }
            }
        }
    }
}

@Composable
private fun MenuTeman(uid: String, sibuk: Boolean, onHapus: () -> Unit) {
    var buka by remember(uid) { mutableStateOf(false) }
    Box {
        IconButton(onClick = { buka = true }, enabled = !sibuk) {
            Icon(AppIcons.MoreVert, contentDescription = "Opsi teman", tint = TeksTeman)
        }
        DropdownMenu(expanded = buka, onDismissRequest = { buka = false }, containerColor = KartuTeman) {
            DropdownMenuItem(
                text = { Text("Hapus teman", color = TeksTeman) },
                enabled = !sibuk,
                onClick = {
                    buka = false
                    onHapus()
                }
            )
        }
    }
}

@Composable
private fun PanelTeman(konten: @Composable () -> Unit) {
    val bentuk = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(bentuk).background(KartuTeman)
            .border(1.dp, GarisTeman, bentuk).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { konten() }
}

@Composable
private fun ProfilTeman(nama: String, foto: String?, status: StatusTeman? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp)) {
            Box(Modifier.matchParentSize().clip(CircleShape)) {
                Icon(Icons.Filled.AccountCircle, null, Modifier.matchParentSize(), tint = TeksSekunderTeman)
                if (foto != null) {
                    AsyncImage(foto, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                }
            }
            if (status != null) {
                val warna = if (status.online) Color(0xFF34C759) else Color(0xFF6B6B73)
                Box(
                    Modifier.align(Alignment.BottomEnd).size(10.dp)
                        .background(warna, CircleShape).border(1.dp, KartuTeman, CircleShape)
                )
            }
        }
        if (status == null) Text(nama, color = TeksTeman) else {
            Column(Modifier.weight(1f)) {
                Text(nama, color = TeksTeman)
                Text(
                    teksStatusTeman(status.online, status.judul, status.artis),
                    color = TeksSekunderTeman,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TombolTeman(label: String, onClick: () -> Unit, aktif: Boolean = true) {
    TextButton(
        onClick = onClick,
        enabled = aktif,
        colors = ButtonDefaults.textButtonColors(contentColor = TeksTeman, disabledContentColor = TeksSekunderTeman)
    ) { Text(label) }
}
