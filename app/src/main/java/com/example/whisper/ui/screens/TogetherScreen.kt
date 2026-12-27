package com.example.whisper.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.StatusAkun
import com.example.whisper.data.model.Song
import com.example.whisper.teman.TemanViewModel
import com.example.whisper.together.*
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.theme.Error
import kotlinx.coroutines.launch

@Composable
internal fun TogetherScreen(
    laguRuang: Song? = null,
    temanViewModel: TemanViewModel = viewModel(),
    undanganViewModel: UndanganViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repoAkun = remember(context) { AkunRepository.getInstance(context) }
    val uiState by ListenTogetherManager.uiState.collectAsStateWithLifecycle()
    val temanState by temanViewModel.uiState.collectAsStateWithLifecycle()
    val undangan by undanganViewModel.masuk.collectAsStateWithLifecycle()
    val sudahDiajak by undanganViewModel.sudahDiajak.collectAsStateWithLifecycle()
    val sedangDiajak by undanganViewModel.sedangDiajak.collectAsStateWithLifecycle()
    val sibuk by undanganViewModel.sibuk.collectAsStateWithLifecycle()
    val pesan by undanganViewModel.pesan.collectAsStateWithLifecycle()
    var konfirmasi by remember(temanState.statusAkun) { mutableStateOf<Pair<UndanganMasuk, String>?>(null) }

    val diRuang = uiState.status == TogetherStatus.Terhubung
    val sudahMasuk = temanState.statusAkun is StatusAkun.Masuk
    val subjudul = when {
        diRuang -> "Sedang mendengarkan bareng."
        !sudahMasuk -> "Dengarkan musik secara sinkron dengan teman."
        else -> "Ajak teman yang online untuk mendengarkan bareng."
    }
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeInset = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val tindakanAktif = !sibuk && uiState.status != TogetherStatus.Menghubungkan

    LazyColumn(
        Modifier.fillMaxSize().background(LatarBersama).statusBarsPadding(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp,
            bottom = LocalTinggiDok.current + 24.dp + maxOf(bottomInset, imeInset))
    ) {
        item {
            Text("Bersama", color = TeksBersama, fontSize = 30.sp, lineHeight = 36.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
            Spacer(Modifier.height(4.dp))
            Text(subjudul, color = RedupBersama, fontSize = 14.sp, lineHeight = 20.sp)
        }
        if (!sudahMasuk) {
            item {
                Spacer(Modifier.height(24.dp))
                KartuMasukBersama(temanState.statusAkun) {
                    val activity = context.cariActivity()
                    if (activity != null) scope.launch { repoAkun.signIn(activity) }
                    else Toast.makeText(context, "Login Google tidak dapat dibuka.", Toast.LENGTH_SHORT).show()
                }
            }
            return@LazyColumn
        }
        if (uiState.status == TogetherStatus.Menghubungkan) {
            item {
                Row(Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = TeksBersama, strokeWidth = 2.dp)
                    Text("Menghubungkan...", color = RedupBersama, fontSize = 14.sp)
                }
            }
        }
        if (diRuang) {
            item {
                JudulBagianBersama("Ruang")
                KartuRuangBersama(laguRuang, uiState) { ListenTogetherManager.leaveRoom(context) }
            }
        }
        (pesan ?: undangan.pesan)?.let { teks ->
            item { Text(teks, Modifier.padding(top = 12.dp), color = RedupBersama, fontSize = 13.sp, lineHeight = 18.sp) }
        }
        if (undangan.daftar.isNotEmpty()) {
            item { JudulBagianBersama("Undangan") }
            for (ajakan in undangan.daftar) {
                item(key = "undangan_${ajakan.uidPengirim}") {
                    KartuUndanganBersama(ajakan, tindakanAktif,
                        onGabung = {
                            val kodeKini = ListenTogetherManager.uiState.value.kodeAktif()
                            if (kodeKini != null && kodeKini != ajakan.kodeRuang) konfirmasi = ajakan to kodeKini
                            else undanganViewModel.gabung(ajakan)
                        },
                        onTolak = { undanganViewModel.tolak(ajakan) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
        bagianTeman(temanState, temanViewModel::ubahKodeInput, temanViewModel::tambahTeman,
            temanViewModel::terimaPermintaan, temanViewModel::tolakPermintaan, temanViewModel::hapusTeman,
            sudahDiajak, sedangDiajak, !tindakanAktif) { uid ->
            undanganViewModel.ajak(uid, temanState.statusTeman[uid]?.online == true)
        }
    }
    konfirmasi?.let { (ajakan, kodeKini) ->
        DialogPengaturan(
            judul = "Keluar dari ruang sekarang?",
            onDismiss = { konfirmasi = null },
            labelBatal = "Batal",
            labelUtama = "Keluar & Gabung",
            onConfirm = { konfirmasi = null; undanganViewModel.gabung(ajakan, kodeKini) }
        ) { Text("Kamu akan pindah ke ruang ${ajakan.nama}.") }
    }
}

@Composable
private fun KartuMasukBersama(status: StatusAkun, onMasuk: () -> Unit) {
    val galat = status as? StatusAkun.Galat
    val memproses = status == StatusAkun.Memproses
    KartuBersama(padding = PaddingValues(20.dp)) {
        Box(Modifier.size(52.dp).background(GarisBersama, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            IkonGrupBersama()
        }
        Spacer(Modifier.height(16.dp))
        Text("Masuk untuk mulai", color = TeksBersama, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Masuk dengan Google untuk menambah teman, melihat siapa yang online, dan mengajak mereka mendengarkan bareng.",
            color = RedupBersama, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(CircleShape).background(TeksBersama)
                .clickable(enabled = !memproses, role = Role.Button, onClick = onMasuk).padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            if (memproses) {
                CircularProgressIndicator(Modifier.padding(end = 8.dp).size(16.dp), color = RedupBersama, strokeWidth = 2.dp)
                Text("Memproses...", color = LatarBersama, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text(if (galat?.sudahAutentikasi == true) "Coba muat profil" else "Masuk dengan Google",
                    color = LatarBersama, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (galat != null) {
            Spacer(Modifier.height(10.dp))
            Text(galat.pesan, color = Error, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun KartuRuangBersama(lagu: Song?, uiState: TogetherUiState, onKeluar: () -> Unit) {
    val anggota = if (uiState.isPartnerOnline) listOf(uiState.partnerName?.takeIf { it.isNotBlank() } ?: "Teman") else emptyList()
    KartuBersama {
        LabelBersama("RUANG BERSAMA")
        if (lagu != null) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AlbumArt(lagu, Modifier.size(56.dp), RoundedCornerShape(12.dp), 56.dp, fallbackColor = GarisBersama)
                InfoBersama(lagu.title, lagu.artist, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                Box(Modifier.border(2.dp, KartuBersama, CircleShape)) { AvatarBersama("K", ukuran = 40.dp) }
                anggota.forEach { nama ->
                    Box(Modifier.border(2.dp, KartuBersama, CircleShape)) { AvatarBersama(nama, ukuran = 40.dp) }
                }
            }
            Text(ringkasanAnggotaRuang(anggota), color = RedupBersama, fontSize = 13.sp, lineHeight = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(16.dp))
        TombolBersama("Keluar Ruang", onKeluar, Modifier.fillMaxWidth())
    }
}

@Composable
private fun KartuUndanganBersama(ajakan: UndanganMasuk, aktif: Boolean, onGabung: () -> Unit, onTolak: () -> Unit) {
    val selisih = remember(ajakan.waktu) { (System.currentTimeMillis() - ajakan.waktu).coerceAtLeast(0L) }
    KartuBersama {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarBersama(ajakan.nama, ajakan.foto)
            Column(Modifier.weight(1f)) {
                Text("${ajakan.nama} mengajakmu mendengarkan bareng", color = TeksBersama, fontSize = 15.sp,
                    lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(waktuUndangan(selisih), color = RedupBersama, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TombolBersama("Gabung", onGabung, utama = true, enabled = aktif)
            TombolBersama("Tolak", onTolak, enabled = aktif)
        }
    }
}
