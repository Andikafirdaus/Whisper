package com.example.whisper.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.StatusAkun
import com.example.whisper.data.repository.SettingsRepository
import com.example.whisper.ui.theme.Error
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
internal fun BagianAkun() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { AkunRepository.getInstance(context) }
    val status by repo.status.collectAsStateWithLifecycle()
    val pengaturan = remember(context) { SettingsRepository.getInstance(context) }
    val tampilkanLagu by pengaturan.tampilkanLagu.collectAsStateWithLifecycle()

    SettingsSectionHeader("Akun")
    SettingsCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (val akun = status) {
                is StatusAkun.Masuk -> {
                    ProfilAkun(akun, repo::signOut)
                    SettingsSwitchRow(
                        title = "Tampilkan lagu yang kudengar",
                        subtitle = "Teman hanya melihat Online/Offline jika dimatikan.",
                        checked = tampilkanLagu,
                        onCheckedChange = pengaturan::setTampilkanLagu
                    )
                }
                else -> {
                    val galat = akun as? StatusAkun.Galat
                    Button(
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {
                        if (akun == StatusAkun.Memproses) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp).size(16.dp),
                                color = TextSecondary,
                                strokeWidth = 2.dp
                            )
                            Text("Memproses…")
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
private fun ProfilAkun(akun: StatusAkun.Masuk, onKeluar: () -> Unit) {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (akun.urlFoto != null) {
            AsyncImage(
                model = akun.urlFoto,
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(CircleShape)
            )
        } else {
            Icon(Icons.Filled.AccountCircle, null, Modifier.size(48.dp), tint = TextSecondary)
        }
        Column {
            Text(akun.nama, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
            Text("Kode teman: ${akun.kodeTeman}", color = TextSecondary)
        }
    }
    Row {
        TextButton(onClick = {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard.setPrimaryClip(ClipData.newPlainText("Kode teman", akun.kodeTeman))
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(context, "Kode teman disalin", Toast.LENGTH_SHORT).show()
            }
        }) { Text("Salin", color = TextPrimary) }
        TombolKeluar(onKeluar)
    }
}

@Composable
private fun TombolKeluar(onKeluar: () -> Unit) {
    TextButton(onClick = onKeluar) { Text("Keluar", color = TextPrimary) }
}

private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
