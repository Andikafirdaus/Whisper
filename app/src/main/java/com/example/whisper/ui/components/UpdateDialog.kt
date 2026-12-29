package com.example.whisper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.whisper.utils.KeputusanUpdate
import com.example.whisper.viewmodels.JenisGagalUpdate
import com.example.whisper.viewmodels.StatusUpdate
import com.example.whisper.viewmodels.TawaranUpdate
import com.example.whisper.viewmodels.UpdateViewModel

private val KartuUpdate = Color(0xFF1C1C21)
private val GarisUpdate = Color(0xFF2C2C32)
private val TeksUpdate = Color(0xFFF5F5F7)
private val SekunderUpdate = Color(0xFFA1A1A9)
private val LatarUpdate = Color(0xFF0B0B0F)
private val GagalUpdate = Color(0xFFFF6B6B)

@Composable
internal fun UpdateDialog(tawaran: TawaranUpdate, status: StatusUpdate, model: UpdateViewModel) {
    val paksa = tawaran.keputusan == KeputusanUpdate.Paksa
    val bolehTutup = !paksa && status !is StatusUpdate.Mengunduh
    val bentuk = RoundedCornerShape(20.dp)
    Dialog(
        onDismissRequest = { if (bolehTutup) model.nanti() },
        properties = DialogProperties(dismissOnBackPress = bolehTutup, dismissOnClickOutside = bolehTutup,
            usePlatformDefaultWidth = false)
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0.6f) }
        Column(Modifier.padding(horizontal = 16.dp).widthIn(max = 360.dp).fillMaxWidth()
            .background(KartuUpdate, bentuk).border(1.dp, GarisUpdate, bentuk)
            .verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text(if (paksa) "Perbarui Whisper" else "Pembaruan tersedia", color = TeksUpdate,
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val versi = tawaran.data.versionName
            IsiUpdate(if (paksa) "Versi ini sudah tidak didukung. Perbarui ke versi $versi untuk melanjutkan."
                else "Versi $versi sudah tersedia.")
            if (tawaran.data.catatan.isNotBlank()) {
                Text(tawaran.data.catatan, color = SekunderUpdate, fontSize = 14.sp,
                    maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(16.dp))
            when (status) {
                StatusUpdate.Awal -> TombolUpdate("Perbarui", model::perbarui)
                is StatusUpdate.Mengunduh -> {
                    ProgresUpdate(status.persen)
                    if (!paksa) AksiUpdate("Batal", model::batalUnduh)
                }
                StatusUpdate.SiapPasang -> {
                    IsiUpdate("Unduhan selesai.")
                    Spacer(Modifier.height(8.dp))
                    TombolUpdate("Pasang", model::perbarui)
                }
                StatusUpdate.PerluIzin -> {
                    IsiUpdate("Izinkan Whisper memasang aplikasi, lalu kembali dan tekan Perbarui lagi.")
                    Spacer(Modifier.height(8.dp))
                    TombolUpdate("Buka pengaturan", model::bukaPengaturan)
                }
                is StatusUpdate.Gagal -> {
                    val pesan = when (status.jenis) {
                        JenisGagalUpdate.Unduh -> "Gagal mengunduh. Periksa koneksi internet lalu coba lagi."
                        JenisGagalUpdate.Arsip -> "File pembaruan tidak valid. Coba lagi."
                        JenisGagalUpdate.Pasang -> "Tidak bisa membuka pemasangan. Coba lagi."
                    }
                    IsiUpdate(pesan, GagalUpdate)
                    Spacer(Modifier.height(8.dp))
                    TombolUpdate("Coba lagi", model::perbarui)
                    AksiUpdate("Unduh lewat browser", model::bukaBrowser)
                }
            }
            if (bolehTutup) AksiUpdate("Nanti", model::nanti)
        }
    }
}

@Composable
private fun ProgresUpdate(persen: Int?) {
    IsiUpdate("Mengunduh pembaruan…", TeksUpdate)
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val baris = Modifier.weight(1f).height(6.dp)
        if (persen == null) {
            LinearProgressIndicator(modifier = baris, color = TeksUpdate, trackColor = GarisUpdate,
                strokeCap = StrokeCap.Round, gapSize = 0.dp)
        } else {
            LinearProgressIndicator(progress = { persen / 100f }, modifier = baris, color = TeksUpdate,
                trackColor = GarisUpdate, strokeCap = StrokeCap.Round, gapSize = 0.dp, drawStopIndicator = {})
            Text("$persen%", color = SekunderUpdate, fontSize = 12.sp)
        }
    }
}

@Composable
private fun IsiUpdate(teks: String, warna: Color = SekunderUpdate) {
    Text(teks, color = warna, fontSize = 14.sp)
}

@Composable
private fun TombolUpdate(teks: String, aksi: () -> Unit) {
    Button(onClick = aksi, modifier = Modifier.fillMaxWidth().height(44.dp), shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = TeksUpdate, contentColor = LatarUpdate)) { Text(teks) }
}

@Composable
private fun AksiUpdate(teks: String, aksi: () -> Unit) {
    TextButton(onClick = aksi, modifier = Modifier.fillMaxWidth().height(44.dp)) { Text(teks, color = SekunderUpdate) }
}
