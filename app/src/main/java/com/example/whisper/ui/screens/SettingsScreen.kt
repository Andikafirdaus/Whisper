package com.example.whisper.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.whisper.R
import com.example.whisper.data.repository.LyricsRepository
import com.example.whisper.data.repository.AutoMixMode
import com.example.whisper.data.repository.SearchHistoryRepository
import com.example.whisper.playback.AutoMixTransitionPolicy
import com.example.whisper.playback.SleepTimerState
import com.example.whisper.playback.DebugLogBuffer
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.theme.Border
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.utils.DevicePerformance
import com.example.whisper.utils.UpdateHelper
import com.example.whisper.utils.formatDurasi
import com.example.whisper.viewmodels.PlayerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun SettingsScreen(
    isAutoRadioEnabled: Boolean,
    onAutoRadioChanged: (Boolean) -> Unit,
    autoMixEnabled: Boolean,
    onAutoMixChanged: (Boolean) -> Unit,
    autoMixMode: AutoMixMode,
    onAutoMixModeChanged: (AutoMixMode) -> Unit,
    autoMixPenuh: Boolean,
    onAutoMixPenuhChanged: (Boolean) -> Unit,
    isLyricsEnabled: Boolean,
    onLyricsEnabledChanged: (Boolean) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsEnabledChanged: (Boolean) -> Unit,
    sleepTimerState: SleepTimerState,
    onOpenTimer: () -> Unit,
    playerViewModel: PlayerViewModel,
    onBack: () -> Unit,
    onOpenCredit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val searchHistoryRepo = remember(context) { SearchHistoryRepository.getInstance(context) }
    // Kemampuan dasar perangkat menentukan apakah mode Otomatis memakai blend.
    val basicBlendOk = remember(context) { DevicePerformance.basicBlendRequirementsMet(context) }
    val equalizerPreset by playerViewModel.equalizerPreset.collectAsStateWithLifecycle()

    val appName = stringResource(id = R.string.app_name)
    val appVersion = remember(context) {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "-"
        } catch (_: Exception) {
            "-"
        }
    }

    var cacheSize by remember { mutableStateOf(0L) }
    var cacheBusy by remember { mutableStateOf(true) }
    var cacheRefreshTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(cacheRefreshTick) {
        cacheBusy = true
        val size = withContext(Dispatchers.IO) { computeCacheSize(context.cacheDir) }
        cacheSize = size
        cacheBusy = false
    }

    var pendingAction by remember { mutableStateOf<ConfirmAction?>(null) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateHelper.UpdateInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

    var halaman by rememberSaveable { mutableStateOf(HalamanPengaturan.MENU) }
    val sebelumnya = halamanSebelumnya(halaman)
    val kembali = {
        if (sebelumnya == null) onBack() else halaman = sebelumnya
    }
    BackHandler(enabled = sebelumnya != null, onBack = kembali)

    Column(modifier.fillMaxSize().background(LatarPengaturan).statusBarsPadding()
        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = LocalTinggiDok.current + bottomInset)) {
        HeaderPengaturan(halaman.judul, kembali)
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val tinggiKonten = maxHeight
            val scrollState = key(halaman) { rememberScrollState() }
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)
                    .heightIn(min = tinggiKonten).padding(top = 24.dp, bottom = 24.dp),
                verticalArrangement = if (halaman == HalamanPengaturan.MENU) Arrangement.SpaceBetween else Arrangement.Top
            ) {
                when (halaman) {
                    HalamanPengaturan.MENU -> {
                        MenuPengaturan { halaman = it }
                        Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                            SubjudulPengaturan("$appName $appVersion")
                        }
                    }
                    HalamanPengaturan.AKUN -> BagianAkun(scope)
                    HalamanPengaturan.PEMUTARAN -> {
                        KartuPengaturan {
                            SaklarPengaturan("Putar otomatis lagu serupa",
                                "Menambahkan radio otomatis saat memutar lagu tunggal", isAutoRadioEnabled, onAutoRadioChanged)
                            PemisahPengaturan()
                            SaklarPengaturan("Auto Mix", "Dua lagu saling menyatu saat berganti, dengan transisi halus",
                                autoMixEnabled, onAutoMixChanged)
                            if (autoMixEnabled) {
                                PemisahPengaturan()
                                SaklarPengaturan("Auto Mix penuh", "Bisa terasa berat di HP lama.", autoMixPenuh, onAutoMixPenuhChanged)
                                PemisahPengaturan()
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    JudulBarisPengaturan("Mode transisi")
                                    PilihanPengaturan(
                                        listOf(AutoMixMode.OTOMATIS to "Otomatis", AutoMixMode.SELALU_BLEND to "Selalu blend",
                                            AutoMixMode.SEDERHANA to "Sederhana"), autoMixMode, onAutoMixModeChanged
                                    )
                                    val note = when {
                                        autoMixMode == AutoMixMode.SELALU_BLEND -> "Bisa terasa berat di HP lama"
                                        autoMixMode == AutoMixMode.OTOMATIS && !AutoMixTransitionPolicy.blendAllowed(
                                            autoMixEnabled, autoMixMode, basicBlendOk, autoMixPenuh
                                        ) -> "Perangkat ini memakai transisi sederhana. Pilih 'Selalu blend' untuk mencoba."
                                        autoMixMode == AutoMixMode.SEDERHANA -> "Selalu memakai transisi sederhana satu pemutar"
                                        else -> ""
                                    }
                                    if (note.isNotEmpty()) SubjudulPengaturan(note)
                                }
                            }
                        }
                        LabelPengaturan("LAINNYA")
                        KartuPengaturan {
                            BarisPengaturan("Timer tidur", sleepTimerStatusText(sleepTimerState), onClick = onOpenTimer)
                            PemisahPengaturan()
                            SaklarPengaturan("Jeda otomatis saat headset dicabut", "Segera hadir", checked = true,
                                onCheckedChange = null, enabled = false)
                        }
                    }
                    HalamanPengaturan.AUDIO -> KartuPengaturan {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JudulBarisPengaturan("Equalizer")
                            SubjudulPengaturan("Pilih preset equalizer untuk mengatur keseimbangan frekuensi")
                            PilihanPengaturan(
                                listOf("Datar", "Bass", "Vocal", "Rock", "Pop").map { it to it },
                                equalizerPreset, playerViewModel::setEqualizerPreset
                            )
                        }
                    }
                    HalamanPengaturan.TAMPILAN -> KartuPengaturan {
                        SaklarPengaturan("Tampilkan lirik", "Tombol lirik muncul di layar pemutar", isLyricsEnabled, onLyricsEnabledChanged)
                        PemisahPengaturan()
                        SaklarPengaturan("Hapus animasi", "Matikan animasi agar lebih cepat", !animationsEnabled, onCheckedChange = {
                            onAnimationsEnabledChanged(!it)
                        })
                    }
                    HalamanPengaturan.PENYIMPANAN -> {
                        KartuPengaturan {
                            BarisPengaturan("Ukuran cache", value = if (cacheBusy) "Menghitung..." else formatBytes(cacheSize))
                            PemisahPengaturan()
                            BarisPengaturan("Hapus cache", "Menghapus berkas sementara aplikasi") { pendingAction = ConfirmAction.CLEAR_CACHE }
                            PemisahPengaturan()
                            BarisPengaturan("Hapus riwayat pencarian", "Menghapus semua kata kunci pencarian") {
                                pendingAction = ConfirmAction.CLEAR_SEARCH_HISTORY
                            }
                            PemisahPengaturan()
                            BarisPengaturan("Hapus riwayat putar", "Menghapus daftar lagu yang pernah diputar") {
                                pendingAction = ConfirmAction.CLEAR_PLAY_HISTORY
                            }
                        }
                        if (DebugLogBuffer.LOG_SAVER_ENABLED) {
                            LabelPengaturan("LOG")
                            KartuPengaturan {
                                BarisPengaturan("Simpan log", "Simpan log audio terakhir ke folder Download") {
                                    scope.launch {
                                        val result = withContext(Dispatchers.IO) {
                                            try {
                                                DebugLogBuffer.dump(context)
                                            } catch (e: kotlinx.coroutines.CancellationException) {
                                                throw e
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                        Toast.makeText(
                                            context,
                                            if (result != null) "Log disimpan ke Download/$result" else "Gagal menyimpan log",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    }
                    HalamanPengaturan.TENTANG -> KartuPengaturan {
                        BarisPengaturan("Nama aplikasi", value = appName)
                        PemisahPengaturan()
                        BarisPengaturan("Versi terpasang", value = appVersion)
                        PemisahPengaturan()
                        BarisPengaturan("Credit", "Lihat developer, teknologi, dan library", onClick = onOpenCredit)
                        PemisahPengaturan()
                        BarisPengaturan(
                            "Periksa pembaruan",
                            if (isCheckingUpdate) "Memeriksa..." else "Cek versi terbaru dari GitHub"
                        ) {
                            if (!isCheckingUpdate) {
                                isCheckingUpdate = true
                                UpdateHelper.checkForUpdate { info ->
                                    isCheckingUpdate = false
                                    if (info != null && info.version != appVersion) {
                                        updateInfo = info
                                    } else {
                                        Toast.makeText(context, "Anda sudah menggunakan versi terbaru", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingAction?.let { action ->
        val title: String
        val message: String
        when (action) {
            ConfirmAction.CLEAR_CACHE -> {
                title = "Hapus cache?"
                message = "Berkas sementara aplikasi akan dihapus. Lagu dan data lain tidak terpengaruh."
            }
            ConfirmAction.CLEAR_SEARCH_HISTORY -> {
                title = "Hapus riwayat pencarian?"
                message = "Semua riwayat pencarian akan dihapus."
            }
            ConfirmAction.CLEAR_PLAY_HISTORY -> {
                title = "Hapus riwayat putar?"
                message = "Semua riwayat pemutaran akan dihapus."
            }
        }
        DialogPengaturan(
            judul = title,
            onDismiss = { pendingAction = null },
            labelBatal = "Batal",
            labelUtama = "Hapus",
            onConfirm = {
                when (action) {
                    ConfirmAction.CLEAR_CACHE -> {
                        scope.launch {
                            cacheBusy = true
                            withContext(Dispatchers.IO) {
                                context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                                LyricsRepository.getInstance(context).clearCache()
                            }
                            cacheRefreshTick++
                        }
                    }
                    ConfirmAction.CLEAR_SEARCH_HISTORY -> {
                        searchHistoryRepo.clearAll()
                    }
                    ConfirmAction.CLEAR_PLAY_HISTORY -> {
                        scope.launch { playerViewModel.clearPlayHistory() }
                    }
                }
                pendingAction = null
            }
        ) { Text(message) }
    }

    updateInfo?.let { info ->
        val displayNotes = info.releaseNotes.ifBlank { "Perbaikan dan peningkatan." }
        DialogPengaturan(
            judul = "Pembaruan tersedia",
            onDismiss = { if (!isDownloading) updateInfo = null },
            labelBatal = "Nanti",
            labelUtama = "Perbarui",
            tampilkanAksi = !isDownloading,
            onConfirm = {
                UpdateHelper.savePendingUpdate(context, info.version, displayNotes)
                isDownloading = true
                UpdateHelper.downloadApk(
                    context = context,
                    url = info.downloadUrl,
                    onProgress = { downloadProgress = it },
                    onComplete = { file ->
                        isDownloading = false
                        updateInfo = null
                        if (file != null) {
                            UpdateHelper.installApk(context, file)
                        } else {
                            Toast.makeText(context, "Gagal mengunduh pembaruan", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Versi ${info.version}", color = TeksPengaturan, fontWeight = FontWeight.Bold)
                Text("Yang baru", color = TeksPengaturan, fontWeight = FontWeight.SemiBold)
                Box(Modifier.fillMaxWidth().heightIn(max = 200.dp).verticalScroll(rememberScrollState())) {
                    Text(displayNotes)
                }
                if (isDownloading) {
                    Text("Mengunduh: ${(downloadProgress * 100).toInt()}%")
                    LinearProgressIndicator(
                        progress = { downloadProgress }, modifier = Modifier.fillMaxWidth(),
                        color = TeksPengaturan, trackColor = GarisPengaturan
                    )
                }
            }
        }
    }
}

private enum class ConfirmAction { CLEAR_CACHE, CLEAR_SEARCH_HISTORY, CLEAR_PLAY_HISTORY }

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            letterSpacing = 0.5.sp
        ),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceHigh)
    ) {
        content()
    }
}

@Composable
fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .height(1.dp)
            .background(Border)
    )
}

@Composable
fun SettingsInfoRow(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                color = TextSecondary
            )
        )
    }
}

private fun sleepTimerStatusText(state: SleepTimerState): String {
    return when {
        !state.isActive -> "Mati"
        state.isUntilEndOfSong -> "Sampai lagu ini selesai"
        else -> "Sisa: ${formatDurasi(state.remainingMs)}"
    }
}

private fun computeCacheSize(dir: File): Long {
    if (!dir.exists()) return 0L
    var total = 0L
    dir.listFiles()?.forEach { file ->
        total += if (file.isDirectory) computeCacheSize(file) else file.length()
    }
    return total
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024) return "%.1f MB".format(mb)
    val gb = mb / 1024.0
    return "%.1f GB".format(gb)
}
