package com.example.whisper.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.whisper.teman.PermintaanTeman
import com.example.whisper.teman.StatusTeman
import com.example.whisper.teman.Teman
import com.example.whisper.teman.TemanUiState
import com.example.whisper.teman.teksStatusTeman
import com.example.whisper.together.IzinAjak
import com.example.whisper.together.putuskanBolehAjak

internal fun LazyListScope.bagianTeman(
    state: TemanUiState,
    onUbahKode: (String) -> Unit,
    onTambah: () -> Unit,
    onTerima: (String) -> Unit,
    onTolak: (String) -> Unit,
    onHapus: (String) -> Unit,
    sudahDiajak: Set<String>,
    sedangDiajak: String?,
    ajakanSibuk: Boolean,
    onAjak: (String) -> Unit
) {
    item(key = "bagian_teman") {
        val sibuk = state.sedangMenambah || state.uidSedangDiproses != null
        var konfirmasi by remember(state.statusAkun) { mutableStateOf<Teman?>(null) }
        var bukaTambah by remember(state.statusAkun) { mutableStateOf(false) }
        val daftar = remember(state.daftarTeman, state.statusTeman) { urutkanTeman(state.daftarTeman, state.statusTeman) }
        Column {
            BarisJudulTeman {
                onUbahKode("")
                bukaTambah = true
            }

            if (state.permintaanMasuk.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                LabelBersama("PERMINTAAN MASUK")
                Spacer(Modifier.height(12.dp))
                KartuBersama(padding = PaddingValues(0.dp)) {
                    state.permintaanMasuk.forEachIndexed { index, permintaan ->
                        if (index > 0) HorizontalDivider(color = GarisBersama)
                        BarisPermintaan(permintaan, !sibuk, { onTerima(permintaan.uid) }, { onTolak(permintaan.uid) })
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            LabelBersama("DAFTAR TEMAN")
            Spacer(Modifier.height(12.dp))
            KartuBersama(padding = PaddingValues(0.dp)) {
                val info = state.galatDaftar ?: if (daftar.isEmpty()) {
                    if (state.memuatTeman) "Memuat daftar teman..."
                    else "Belum ada teman. Bagikan kode temanmu dari Pengaturan > Akun."
                } else null
                if (info != null) {
                    Text(info, Modifier.padding(16.dp), color = RedupBersama, fontSize = 14.sp, lineHeight = 20.sp)
                }
                daftar.forEachIndexed { index, teman ->
                    if (index > 0 || info != null) HorizontalDivider(color = GarisBersama)
                    key(teman.uid) {
                        val status = state.statusTeman[teman.uid] ?: StatusTeman()
                        val izin = putuskanBolehAjak(status.online, teman.uid in sudahDiajak, ajakanSibuk)
                        BarisTeman(teman, status, izin, sedangDiajak == teman.uid, sibuk,
                            onAjak = { onAjak(teman.uid) }, onHapus = { konfirmasi = teman })
                    }
                }
            }
        }
        if (bukaTambah) {
            DialogTambahTeman(state, sibuk, onUbahKode, onTambah, onTutup = { bukaTambah = false })
        }
        konfirmasi?.let { teman ->
            DialogPengaturan(
                judul = "Hapus teman?", onDismiss = { konfirmasi = null }, labelBatal = "Batal", labelUtama = "Hapus",
                onConfirm = {
                    if (!sibuk) {
                        konfirmasi = null
                        onHapus(teman.uid)
                    }
                }
            ) {
                Text("${teman.nama} akan dihapus dari daftar temanmu. Kamu bisa menambahkannya lagi dengan kode teman.")
            }
        }
    }
}

@Composable
private fun BarisJudulTeman(onTambah: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Teman", color = TeksBersama, fontSize = 20.sp, lineHeight = 26.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em)
        IconButton(onClick = onTambah, modifier = Modifier.size(44.dp)
            .background(KartuBersama, CircleShape).border(1.dp, GarisBersama, CircleShape)
            .semantics { contentDescription = "Tambah teman" }) {
            val path = remember { PathParser().parsePathString("M12 5v14M5 12h14").toPath() }
            Canvas(Modifier.size(22.dp)) {
                val skala = size.width / 24f
                scale(skala, skala, pivot = Offset.Zero) {
                    drawPath(path, Color.White, style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DialogTambahTeman(
    state: TemanUiState, sibuk: Boolean, onUbahKode: (String) -> Unit, onTambah: () -> Unit, onTutup: () -> Unit
) {
    var dikirim by remember { mutableStateOf(false) }
    val tutup = {
        onUbahKode("")
        onTutup()
    }
    LaunchedEffect(dikirim, state.sedangMenambah, state.pesanHasil, state.apakahHasilBerhasil, state.kodeInput) {
        if (dikirim && !state.sedangMenambah && state.pesanHasil != null &&
            state.apakahHasilBerhasil && state.kodeInput.isEmpty()
        ) tutup()
    }

    BasicAlertDialog(onDismissRequest = tutup) {
        val bentuk = RoundedCornerShape(24.dp)
        Column(Modifier.fillMaxWidth().clip(bentuk).background(KartuBersama)
            .border(1.dp, GarisBersama, bentuk).padding(20.dp)) {
            Text("Tambah teman", color = TeksBersama, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Masukkan kode teman dari temanmu.", color = RedupBersama, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            BasicTextField(
                value = state.kodeInput, onValueChange = onUbahKode, enabled = !sibuk, singleLine = true,
                textStyle = TextStyle(color = TeksBersama, fontSize = 15.sp), cursorBrush = SolidColor(TeksBersama),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(CircleShape)
                    .background(LatarBersama).border(1.dp, GarisBersama, CircleShape)
                    .semantics { contentDescription = "Kode teman (8 karakter)" },
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 18.dp),
                        contentAlignment = Alignment.CenterStart) {
                        if (state.kodeInput.isEmpty()) Text("Kode teman (8 karakter)", color = RedupBersama, fontSize = 15.sp)
                        inner()
                    }
                }
            )
            if (dikirim) state.pesanHasil?.let { hasil ->
                Text(hasil, Modifier.padding(top = 8.dp), color = RedupBersama, fontSize = 12.sp, lineHeight = 16.sp)
            }
            Spacer(Modifier.height(18.dp))
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolBersama("Batal", tutup, paddingHorizontal = 16.dp)
                TombolBersama(if (state.sedangMenambah) "Memproses..." else "Tambah", onClick = {
                    dikirim = true
                    onTambah()
                }, utama = true, enabled = !sibuk && bisaTambahTeman(state.kodeInput), paddingHorizontal = 16.dp)
            }
        }
    }
}

@Composable
private fun BarisPermintaan(permintaan: PermintaanTeman, aktif: Boolean, onTerima: () -> Unit, onTolak: () -> Unit) {
    Column(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarBersama(permintaan.nama, permintaan.urlFoto)
            Column(Modifier.weight(1f)) {
                Text(permintaan.nama, color = TeksBersama, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Ingin berteman denganmu", color = RedupBersama, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
            TombolBersama("Terima", onTerima, utama = true, enabled = aktif, tinggi = 40.dp, paddingHorizontal = 16.dp)
            Spacer(Modifier.width(8.dp))
            AksiTeks("Tolak", aktif, RedupBersama, onTolak)
        }
    }
}

@Composable
private fun BarisTeman(
    teman: Teman, status: StatusTeman, izin: IzinAjak, sedangDiajak: Boolean, sibuk: Boolean,
    onAjak: () -> Unit, onHapus: () -> Unit
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        AvatarBersama(teman.nama, teman.urlFoto, online = status.online)
        Spacer(Modifier.width(12.dp))
        InfoBersama(teman.nama, teksStatusTeman(status.online, status.judul, status.artis), Modifier.weight(1f))
        if (izin == IzinAjak.SedangMemproses && sedangDiajak) {
            CircularProgressIndicator(Modifier.padding(horizontal = 12.dp).size(16.dp), color = TeksBersama, strokeWidth = 2.dp)
        } else {
            val terkirim = izin == IzinAjak.SudahDiajak
            val warna = when {
                terkirim -> RedupBersama
                !status.online -> Color(0xFF6B6B73)
                izin == IzinAjak.Boleh -> TeksBersama
                else -> RedupBersama
            }
            AksiTeks(if (terkirim) "Terkirim" else "Ajak", izin == IzinAjak.Boleh, warna, onAjak)
        }
        MenuTeman(sibuk, onHapus)
    }
}

@Composable
private fun AksiTeks(teks: String, aktif: Boolean, warna: Color, onClick: () -> Unit) {
    Box(Modifier.heightIn(min = 44.dp).clip(CircleShape).clickable(enabled = aktif, role = Role.Button, onClick = onClick)
        .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        Text(teks, color = warna, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun MenuTeman(sibuk: Boolean, onHapus: () -> Unit) {
    var buka by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(16.dp)
    Box {
        IconButton(onClick = { buka = true }, enabled = !sibuk,
            modifier = Modifier.size(44.dp).semantics { contentDescription = "Opsi teman" }) { IkonTigaBersama() }
        DropdownMenu(expanded = buka, onDismissRequest = { buka = false },
            modifier = Modifier.width(200.dp), shape = bentuk, containerColor = KartuBersama,
            border = androidx.compose.foundation.BorderStroke(1.dp, GarisBersama)) {
            Box(Modifier.padding(horizontal = 6.dp).fillMaxWidth().heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp)).clickable(enabled = !sibuk, role = Role.Button) {
                    buka = false
                    onHapus()
                }.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                Text("Hapus teman", color = TeksBersama, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
