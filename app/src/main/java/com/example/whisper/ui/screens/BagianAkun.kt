package com.example.whisper.ui.screens

import android.app.Activity
import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.StatusAkun
import com.example.whisper.data.repository.SettingsRepository
import com.example.whisper.together.TogetherPreferences
import com.example.whisper.ui.theme.Error
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun BagianAkun(scope: CoroutineScope) {
    val context = LocalContext.current
    val repo = remember(context) { AkunRepository.getInstance(context) }
    val status by repo.status.collectAsStateWithLifecycle()
    val pengaturan = remember(context) { SettingsRepository.getInstance(context) }
    val tampilkanLagu by pengaturan.tampilkanLagu.collectAsStateWithLifecycle()

    when (val akun = status) {
        is StatusAkun.Masuk -> {
            KartuPengaturan {
                ProfilAkun(akun)
                PemisahPengaturan()
                KodeTemanAkun(akun)
                PemisahPengaturan()
                SaklarPengaturan(
                    title = "Tampilkan lagu yang kudengar",
                    subtitle = "Teman bisa melihat lagu yang sedang kamu putar",
                    checked = tampilkanLagu,
                    onCheckedChange = pengaturan::setTampilkanLagu
                )
                PemisahPengaturan()
                BarisNamaPanggilan()
            }
            Spacer(Modifier.height(16.dp))
            TombolKeluar(repo::signOut)
        }
        else -> {
            val galat = akun as? StatusAkun.Galat
            KartuPengaturan {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JudulBarisPengaturan("Masuk dengan Google")
                    TombolPengaturan(
                        onClick = {
                            val activity = context.cariActivity()
                            if (activity != null) {
                                scope.launch { repo.signIn(activity) }
                            } else {
                                Toast.makeText(context, "Login Google tidak dapat dibuka.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = akun != StatusAkun.Memproses,
                        modifier = Modifier.fillMaxWidth(),
                        utama = true,
                        tinggi = 48.dp
                    ) {
                        if (akun == StatusAkun.Memproses) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp).size(16.dp),
                                color = RedupPengaturan,
                                strokeWidth = 2.dp
                            )
                            Text("Memproses...")
                        } else {
                            Text(if (galat?.sudahAutentikasi == true) "Coba muat profil" else "Masuk dengan Google")
                        }
                    }
                    if (galat != null) {
                        Text(galat.pesan, color = Error, style = MaterialTheme.typography.bodySmall)
                        if (galat.sudahAutentikasi) TombolKeluar(repo::signOut)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilAkun(akun: StatusAkun.Masuk) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(GarisPengaturan), contentAlignment = Alignment.Center) {
            Text(akun.nama.trim().take(1).uppercase(), color = TeksPengaturan, fontSize = 20.sp,
                fontWeight = FontWeight.Bold)
            if (akun.urlFoto != null) {
                AsyncImage(
                    model = akun.urlFoto,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
        Text(akun.nama, color = TeksPengaturan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun KodeTemanAkun(akun: StatusAkun.Masuk) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text("KODE TEMAN", color = RedupPengaturan, fontSize = 12.sp, lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 0.12.em)
            Text(akun.kodeTeman, color = TeksPengaturan, fontSize = 20.sp, lineHeight = 26.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 0.14.em)
        }
        TombolPengaturan(tinggi = 40.dp, onClick = {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard.setPrimaryClip(ClipData.newPlainText("Kode teman", akun.kodeTeman))
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(context, "Kode teman disalin", Toast.LENGTH_SHORT).show()
            }
        }) { Text("Salin") }
    }
}

@Composable
private fun BarisNamaPanggilan() {
    val context = LocalContext.current
    val prefs = remember(context) { TogetherPreferences(context) }
    var draf by remember { mutableStateOf<String?>(null) }
    BarisPengaturan("Nama panggilan", "Nama yang tampil ke teman saat bersama") {
        draf = prefs.nickname
    }
    draf?.let { nama ->
        DialogPengaturan(
            judul = "Nama panggilan",
            onDismiss = { draf = null },
            labelBatal = "Batal",
            labelUtama = "Simpan",
            onConfirm = {
                prefs.nickname = nama
                draf = null
            }
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { draf = it },
                singleLine = true,
                placeholder = { Text("Nama panggilan", color = RedupPengaturan) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TeksPengaturan,
                    unfocusedBorderColor = GarisPengaturan,
                    focusedTextColor = TeksPengaturan,
                    unfocusedTextColor = TeksPengaturan,
                    cursorColor = TeksPengaturan
                )
            )
        }
    }
}

@Composable
private fun TombolKeluar(onKeluar: () -> Unit) {
    TombolPengaturan(onClick = onKeluar, modifier = Modifier.fillMaxWidth(), tinggi = 48.dp) {
        Text("Keluar")
    }
}

internal tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
