package com.example.whisper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.whisper.akun.StatusAkun
import com.example.whisper.teman.StatusTeman
import com.example.whisper.teman.TemanViewModel
import com.example.whisper.teman.teksStatusTeman
import com.example.whisper.together.IzinAjak
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherStatus
import com.example.whisper.together.UndanganViewModel
import com.example.whisper.together.putuskanBolehAjak
import com.example.whisper.ui.screens.urutkanTeman
import kotlinx.coroutines.launch

private val LatarPanel = Color(0xFF0B0B0F)
private val KartuPanel = Color(0xFF1C1C21)
private val GarisPanel = Color(0xFF2C2C32)
private val TeksPanel = Color(0xFFF5F5F7)
private val SekunderPanel = Color(0xFFA1A1A9)
private val RedupPanel = Color(0xFF6B6B73)
private val OnlinePanel = Color(0xFF34C759)
private val GalatPanel = Color(0xFFFF6B6B)

@Composable
internal fun TogetherContent(
    temanViewModel: TemanViewModel,
    undanganViewModel: UndanganViewModel,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val ruang by ListenTogetherManager.uiState.collectAsStateWithLifecycle()
    val state by temanViewModel.uiState.collectAsStateWithLifecycle()
    val akun by undanganViewModel.statusAkun.collectAsStateWithLifecycle()
    val diajak by undanganViewModel.sudahDiajak.collectAsStateWithLifecycle()
    val sedangDiajak by undanganViewModel.sedangDiajak.collectAsStateWithLifecycle()
    val sibuk by undanganViewModel.sibuk.collectAsStateWithLifecycle()
    val pesan by undanganViewModel.pesan.collectAsStateWithLifecycle()
    val masuk = akun as? StatusAkun.Masuk
    val aktif = ruang.status == TogetherStatus.Terhubung
    val menghubungkan = ruang.status == TogetherStatus.Menghubungkan
    val daftar = remember(state.daftarTeman, state.statusTeman, aktif) {
        urutkanTeman(state.daftarTeman, state.statusTeman).filter { aktif || state.statusTeman[it.uid]?.online == true }
    }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        Modifier.fillMaxSize(), state = list,
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    akun == StatusAkun.Memproses -> KartuBareng { Text("Memeriksa akun…", color = SekunderPanel) }
                    masuk == null -> KartuBareng {
                        Text("Masuk dengan Google untuk memakai Bareng", color = TeksPanel, textAlign = TextAlign.Center)
                        TombolBareng("Pengaturan", utama = true, onClick = onOpenSettings)
                    }
                    aktif -> KartuBareng {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(OnlinePanel, CircleShape))
                            Text("SESI AKTIF", color = TeksPanel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                            AvatarPanel(masuk.urlFoto, border = KartuPanel)
                            if (ruang.partnerName != null || ruang.isPartnerOnline) AvatarPanel(null, border = KartuPanel)
                        }
                        JudulBareng("Kamu dan Teman")
                        Text(if (ruang.isPartnerOnline) "Lagu jalan bersamaan di dua HP" else "Menunggu teman bergabung",
                            color = SekunderPanel, textAlign = TextAlign.Center, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TombolBareng("Undang teman", utama = true, modifier = Modifier.weight(1f)) {
                                scope.launch { list.scrollToItem(1) }
                            }
                            TombolBareng("Keluar", aktif = !sibuk) { ListenTogetherManager.leaveRoom(context) }
                        }
                    }
                    else -> KartuBareng {
                        Icon(IkonPemutar.Bareng, null, Modifier.size(32.dp), tint = TeksPanel)
                        JudulBareng("Dengarkan bareng teman")
                        Text("Satu lagu jalan bersamaan di HP kalian.", color = SekunderPanel, textAlign = TextAlign.Center, fontSize = 14.sp)
                        TombolBareng(if (menghubungkan) "Menghubungkan…" else "Mulai Bareng",
                            utama = true, aktif = !menghubungkan && !sibuk, onClick = undanganViewModel::mulaiBareng)
                    }
                }
                listOfNotNull(ruang.pesanGalat, pesan, state.galatDaftar.takeIf { masuk != null }).distinct().forEach {
                    KartuBareng { Text(it, color = GalatPanel, fontSize = 13.sp) }
                }
                ruang.localOnlyNote?.let { KartuBareng { Text(it, color = SekunderPanel, fontSize = 13.sp) } }
            }
        }
        if (masuk != null) {
            item {
                Text(if (aktif) "TEMAN" else "TEMAN ONLINE", color = SekunderPanel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (daftar.isEmpty()) {
                    Text(if (state.memuatTeman) "Memuat daftar teman…" else if (aktif) "Belum ada teman" else "Belum ada teman online",
                        Modifier.padding(top = 8.dp), color = SekunderPanel, fontSize = 14.sp)
                }
            }
            items(daftar, key = { it.uid }) { teman ->
                val status = state.statusTeman[teman.uid] ?: StatusTeman()
                val izin = putuskanBolehAjak(status.online, teman.uid in diajak, sibuk || menghubungkan)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        AvatarPanel(teman.urlFoto)
                        Box(Modifier.align(Alignment.BottomEnd).size(12.dp).border(2.dp, LatarPanel, CircleShape)
                            .background(if (status.online) OnlinePanel else RedupPanel, CircleShape))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(teman.nama, color = TeksPanel, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(teksStatusTeman(status.online, status.judul, status.artis), color = SekunderPanel, fontSize = 12.5.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    TombolBareng(when {
                        izin == IzinAjak.SudahDiajak -> "Terkirim"
                        sedangDiajak == teman.uid -> "Mengirim…"
                        else -> "Ajak"
                    }, aktif = izin == IzinAjak.Boleh) { undanganViewModel.ajak(teman.uid, status.online) }
                }
            }
        }
    }
}

@Composable
private fun KartuBareng(content: @Composable ColumnScope.() -> Unit) {
    val bentuk = RoundedCornerShape(22.dp)
    Column(Modifier.fillMaxWidth().background(KartuPanel, bentuk).border(1.dp, GarisPanel, bentuk).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
}

@Composable
private fun JudulBareng(teks: String) {
    Text(teks, color = TeksPanel, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
}

@Composable
private fun AvatarPanel(foto: String?, border: Color = Color.Transparent) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(GarisPanel).border(2.dp, border, CircleShape)) {
        if (!foto.isNullOrBlank()) AsyncImage(foto, null, Modifier.fillMaxSize().padding(if (border == Color.Transparent) 0.dp else 2.dp)
            .clip(CircleShape), contentScale = ContentScale.Crop)
    }
}

@Composable
private fun TombolBareng(
    teks: String, utama: Boolean = false, aktif: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(modifier.heightIn(min = 44.dp).clip(CircleShape)
        .background(if (utama && aktif) TeksPanel else KartuPanel)
        .border(1.dp, if (utama && aktif) TeksPanel else GarisPanel, CircleShape)
        .clickable(enabled = aktif, role = Role.Button, onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center) {
        Text(teks, color = if (!aktif) SekunderPanel else if (utama) LatarPanel else TeksPanel,
            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}
