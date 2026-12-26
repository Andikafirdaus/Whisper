package com.example.whisper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.whisper.akun.StatusAkun
import com.example.whisper.teman.TemanViewModel
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherStatus
import com.example.whisper.together.UndanganMasuk
import com.example.whisper.together.UndanganViewModel
import com.example.whisper.together.kodeAktif
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.theme.Accent

@Composable
internal fun TogetherScreen(
    onOpenSettings: () -> Unit = {},
    temanViewModel: TemanViewModel = viewModel(),
    undanganViewModel: UndanganViewModel = viewModel()
) {
    val context = LocalContext.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val uiState by ListenTogetherManager.uiState.collectAsStateWithLifecycle()
    val temanState by temanViewModel.uiState.collectAsStateWithLifecycle()

    val undangan by undanganViewModel.masuk.collectAsStateWithLifecycle()
    val sudahDiajak by undanganViewModel.sudahDiajak.collectAsStateWithLifecycle()
    val sedangDiajak by undanganViewModel.sedangDiajak.collectAsStateWithLifecycle()
    val sibuk by undanganViewModel.sibuk.collectAsStateWithLifecycle()
    val pesan by undanganViewModel.pesan.collectAsStateWithLifecycle()
    var konfirmasi by remember(temanState.statusAkun) { mutableStateOf<Pair<UndanganMasuk, String>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarBersama)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = LocalTinggiDok.current + bottomInset + WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (temanState.statusAkun !is StatusAkun.Masuk) {
            item {
                KartuUndangan {
                    Text("Masuk dengan Google untuk memakai Bersama", color = TeksBersama)
                    Button(onClick = onOpenSettings) { Text("Pengaturan") }
                }
            }
            return@LazyColumn
        }

        // Header
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Bersama",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = TeksBersama
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dengarkan musik secara sinkron dengan teman.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = SekunderBersama
                    )
                )
            }
        }

        when (uiState.status) {
            TogetherStatus.TidakTerhubung -> {
                item { Text("Ajak teman yang online untuk mendengarkan bareng.", Modifier.padding(horizontal = 16.dp), color = SekunderBersama) }
            }

            TogetherStatus.Menghubungkan -> {
                // Tampilan Loading
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Accent)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Menghubungkan...", color = SekunderBersama)
                        }
                    }
                }
            }

            TogetherStatus.Terhubung -> {
                // Tampilan Terhubung
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(KartuBersama)
                            .border(1.dp, GarisBersama, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Ruang bersama", color = TeksBersama, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (uiState.isPartnerOnline) Accent.copy(alpha = 0.2f) else LatarBersama)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (uiState.isPartnerOnline) Accent else SekunderBersama)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (uiState.isPartnerOnline) "${uiState.partnerName ?: "Teman"} Online" else "Menunggu Teman...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = if (uiState.isPartnerOnline) TeksBersama else SekunderBersama
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { ListenTogetherManager.leaveRoom(context) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GarisBersama),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Keluar Ruang", color = TeksBersama, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        (pesan ?: undangan.pesan)?.let { teks ->
            item { Text(teks, Modifier.padding(horizontal = 16.dp), color = SekunderBersama) }
        }
        val tindakanAktif = !sibuk && uiState.status != TogetherStatus.Menghubungkan
        if (undangan.daftar.isNotEmpty()) {
            item { Text("Undangan", Modifier.padding(horizontal = 16.dp), color = TeksBersama, style = MaterialTheme.typography.titleLarge) }
            for (ajakan in undangan.daftar) {
                item(key = "undangan_${ajakan.uidPengirim}") {
                    KartuUndangan {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AsyncImage(
                                model = ajakan.foto?.takeIf { it.isNotBlank() },
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(GarisBersama),
                                contentScale = ContentScale.Crop
                            )
                            Text("${ajakan.nama} mengajakmu mendengarkan bareng", color = TeksBersama)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = tindakanAktif, onClick = {
                                val kodeKini = ListenTogetherManager.uiState.value.kodeAktif()
                                if (kodeKini != null && kodeKini != ajakan.kodeRuang) konfirmasi = ajakan to kodeKini
                                else undanganViewModel.gabung(ajakan)
                            }) { Text("Gabung") }
                            TextButton(enabled = tindakanAktif, onClick = { undanganViewModel.tolak(ajakan) }) {
                                Text("Tolak", color = SekunderBersama)
                            }
                        }
                    }
                }
            }
        }
        bagianTeman(
            state = temanState,
            onUbahKode = temanViewModel::ubahKodeInput,
            onTambah = temanViewModel::tambahTeman,
            onTerima = temanViewModel::terimaPermintaan,
            onTolak = temanViewModel::tolakPermintaan,
            onHapus = temanViewModel::hapusTeman,
            onOpenSettings = onOpenSettings,
            sudahDiajak = sudahDiajak,
            sedangDiajak = sedangDiajak,
            ajakanSibuk = !tindakanAktif,
            onAjak = { uid -> undanganViewModel.ajak(uid, temanState.statusTeman[uid]?.online == true) }
        )
    }
    konfirmasi?.let { (ajakan, kodeKini) ->
        AlertDialog(
            onDismissRequest = { konfirmasi = null },
            title = { Text("Keluar dari ruang sekarang?") },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasi = null
                    undanganViewModel.gabung(ajakan, kodeKini)
                }) { Text("Keluar & Gabung") }
            },
            dismissButton = { TextButton(onClick = { konfirmasi = null }) { Text("Batal") } },
            containerColor = KartuBersama,
            titleContentColor = TeksBersama
        )
    }
}

private val LatarBersama = Color(0xFF0B0B0F)
private val KartuBersama = Color(0xFF1C1C21)
private val GarisBersama = Color(0xFF2C2C32)
private val TeksBersama = Color(0xFFF5F5F7)
private val SekunderBersama = Color(0xFFA1A1A9)

@Composable
private fun KartuUndangan(konten: @Composable () -> Unit) {
    val bentuk = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(bentuk).background(KartuBersama).border(1.dp, GarisBersama, bentuk).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { konten() }
}
