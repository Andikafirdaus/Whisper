package com.example.whisper.viewmodels

import android.app.Application
import android.content.Intent
import android.content.pm.PackageInfo
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whisper.utils.KeputusanUpdate
import com.example.whisper.utils.UpdateData
import com.example.whisper.utils.UpdateHelper
import com.example.whisper.utils.arsipValid
import com.example.whisper.utils.cocokSha256
import com.example.whisper.utils.keputusanUpdate
import com.example.whisper.utils.parseUpdate
import com.example.whisper.utils.persenUnduh
import com.example.whisper.utils.tampilkanUpdate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

internal enum class JenisGagalUpdate { Unduh, Arsip, Pasang }
internal sealed interface StatusUpdate {
    data object Awal : StatusUpdate
    data class Mengunduh(val persen: Int?) : StatusUpdate
    data object SiapPasang : StatusUpdate
    data object PerluIzin : StatusUpdate
    data class Gagal(val jenis: JenisGagalUpdate) : StatusUpdate
}
internal data class TawaranUpdate(val data: UpdateData, val keputusan: KeputusanUpdate)

internal class UpdateViewModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("update_prefs", Application.MODE_PRIVATE)
    private val folder get() = File(app.cacheDir, "update")
    private val sementara get() = File(folder, "whisper-update.part.apk")
    private val apk get() = File(folder, "whisper-update.apk")
    private val _tawaran = MutableStateFlow<TawaranUpdate?>(null)
    val tawaran = _tawaran.asStateFlow()
    private val _status = MutableStateFlow<StatusUpdate>(StatusUpdate.Awal)
    val status = _status.asStateFlow()
    private val _memeriksa = MutableStateFlow(true)
    val memeriksa = _memeriksa.asStateFlow()
    private var pekerjaan: Job? = null

    private val pemeriksaan = synchronized(scopeProses) {
        cekProses ?: scopeProses.async { cekVersi() }.also { cekProses = it }
    }

    init {
        viewModelScope.launch {
            _tawaran.value = hasilTawaran()
            _memeriksa.value = false
        }
    }

    private suspend fun hasilTawaran() = pemeriksaan.await()?.takeIf {
        val kode = it.data.versionCode
        tampilkanUpdate(it.keputusan, kode, prefs.all["$KEY_PENOLAKAN$kode"] as? Long)
    }

    fun tampilkanHasilCek() {
        if (_memeriksa.value || _tawaran.value != null) return
        viewModelScope.launch {
            val hasil = hasilTawaran()
            if (hasil == null) Toast.makeText(app, "Tidak ada pembaruan yang tersedia.", Toast.LENGTH_SHORT).show()
            else {
                _status.value = StatusUpdate.Awal
                _tawaran.value = hasil
            }
        }
    }

    fun nanti() {
        val aktif = _tawaran.value ?: return
        if (aktif.keputusan != KeputusanUpdate.Opsional || _status.value is StatusUpdate.Mengunduh) return
        val kode = aktif.data.versionCode
        prefs.edit().putLong("$KEY_PENOLAKAN$kode", kode).apply()
        _tawaran.value = null
    }

    fun batalUnduh() {
        if (_tawaran.value?.keputusan != KeputusanUpdate.Opsional || _status.value !is StatusUpdate.Mengunduh) return
        val job = pekerjaan?.takeIf { it.isActive } ?: return
        job.cancel()
        viewModelScope.launch {
            job.join()
            _status.value = StatusUpdate.Awal
        }
    }

    fun bukaBrowser() {
        val aktif = _tawaran.value ?: return
        try {
            app.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(aktif.data.url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            if (aktif.keputusan == KeputusanUpdate.Opsional) _tawaran.value = null
        } catch (_: RuntimeException) {
            Toast.makeText(app, "Tidak bisa membuka halaman pembaruan.", Toast.LENGTH_SHORT).show()
        }
    }

    fun bukaPengaturan() {
        try {
            val paket = Uri.fromParts("package", app.packageName, null)
            app.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, paket).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: RuntimeException) {
            _status.value = StatusUpdate.Gagal(JenisGagalUpdate.Pasang)
        }
    }

    fun cekIzinKembali() {
        if (_status.value != StatusUpdate.PerluIzin) return
        try {
            if (app.packageManager.canRequestPackageInstalls()) _status.value = StatusUpdate.SiapPasang
        } catch (_: RuntimeException) {
            _status.value = StatusUpdate.Gagal(JenisGagalUpdate.Pasang)
        }
    }

    fun perbarui() {
        val data = _tawaran.value?.data ?: return
        if (pekerjaan?.isActive == true || _status.value is StatusUpdate.Mengunduh) return
        val url = data.apkUrl ?: return bukaBrowser()
        _status.value = StatusUpdate.Mengunduh(null)
        pekerjaan = viewModelScope.launch {
            var jenis = JenisGagalUpdate.Arsip
            try {
                withContext(Dispatchers.IO) {
                    if (!apk.exists() || !periksa(apk, data)) {
                        apk.delete()
                        jenis = JenisGagalUpdate.Unduh
                        try {
                            if (!folder.isDirectory && !folder.mkdirs()) throw IOException()
                            unduh(url)
                            jenis = JenisGagalUpdate.Arsip
                            if (!periksa(sementara, data)) throw IOException()
                            coroutineContext.ensureActive()
                            jenis = JenisGagalUpdate.Unduh
                            if (!sementara.renameTo(apk)) throw IOException()
                        } finally {
                            sementara.delete()
                        }
                    }
                }
                jenis = JenisGagalUpdate.Pasang
                if (!app.packageManager.canRequestPackageInstalls()) {
                    _status.value = StatusUpdate.PerluIzin
                    return@launch
                }
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", apk)
                app.startActivity(Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                UpdateHelper.savePendingUpdate(app, data.versionName, data.catatan)
                _status.value = StatusUpdate.SiapPasang
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                coroutineContext.ensureActive()
                _status.value = StatusUpdate.Gagal(jenis)
            }
        }
    }

    private suspend fun cekVersi(): TawaranUpdate? = try {
        sementara.delete()
        // Berkas alur lama ditulis langsung tanpa verifikasi atau penanda kelengkapan.
        File(app.cacheDir, "update.apk").delete()
        @Suppress("DEPRECATION")
        val terpasang = app.packageManager.getPackageInfo(app.packageName, 0).kode()
        if (terpasang >= prefs.getLong(KEY_TERAKHIR, Long.MAX_VALUE) || apk.length() == 0L) {
            folder.deleteRecursively()
        }
        val data = clientCek.newCall(Request.Builder().url(VERSION_URL).build()).konsumsi { respons ->
            val body = respons.body ?: return@konsumsi null
            if (!respons.isSuccessful) return@konsumsi null
            val sumber = body.source()
            if (sumber.request(65537L)) return@konsumsi null
            parseUpdate(sumber.readUtf8())
        }
        data?.let {
            prefs.edit().putLong(KEY_TERAKHIR, it.versionCode).apply()
            if (terpasang >= it.versionCode) folder.deleteRecursively()
            TawaranUpdate(it, keputusanUpdate(terpasang, it))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private suspend fun unduh(url: String) {
        clientUnduh.newCall(Request.Builder().url(url).build()).konsumsi { respons ->
            val body = respons.body ?: throw IOException()
            if (!respons.isSuccessful || respons.code == 206) throw IOException()
            val total = body.contentLength()
            var selesai = 0L
            var terakhir = SystemClock.elapsedRealtime()
            _status.value = StatusUpdate.Mengunduh(persenUnduh(0, total))
            body.byteStream().use { masuk ->
                sementara.outputStream().buffered().use { keluar ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        coroutineContext.ensureActive()
                        val jumlah = masuk.read(buffer)
                        if (jumlah == -1) break
                        keluar.write(buffer, 0, jumlah)
                        selesai += jumlah
                        val kini = SystemClock.elapsedRealtime()
                        if (kini - terakhir >= 100) {
                            terakhir = kini
                            _status.value = StatusUpdate.Mengunduh(persenUnduh(selesai, total))
                        }
                    }
                }
            }
            if (total >= 0 && selesai != total) throw IOException()
        }
    }

    private suspend fun periksa(file: File, data: UpdateData): Boolean {
        if (!file.isFile || file.length() <= 0) return false
        data.sha256?.let { harapan ->
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().buffered().use { masuk ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    coroutineContext.ensureActive()
                    val jumlah = masuk.read(buffer)
                    if (jumlah == -1) break
                    digest.update(buffer, 0, jumlah)
                }
            }
            val aktual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (!cocokSha256(aktual, harapan)) return false
        }
        @Suppress("DEPRECATION")
        val info = app.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
        return arsipValid(info?.packageName, info?.kode(), app.packageName, data.versionCode)
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.kode(): Long = if (Build.VERSION.SDK_INT >= 28) longVersionCode else versionCode.toLong()

    private suspend fun <T> Call.konsumsi(blok: suspend (Response) -> T): T = coroutineScope {
        val panggil = this@konsumsi
        val pengawas = launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                awaitCancellation()
            } finally {
                panggil.cancel()
            }
        }
        try {
            withContext(Dispatchers.IO) { panggil.execute().use { blok(it) } }
        } finally {
            pengawas.cancel()
        }
    }

    private companion object {
        const val VERSION_URL = "https://raw.githubusercontent.com/Andikafirdaus/Whisper/main/versi.json"
        const val KEY_PENOLAKAN = "update_rejected_version_code"
        const val KEY_TERAKHIR = "update_last_version_code"
        val clientCek = UpdateHelper.client.newBuilder()
            .callTimeout(8, TimeUnit.SECONDS).followSslRedirects(false).build()
        val clientUnduh = UpdateHelper.client.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true).followSslRedirects(false).build()
        val scopeProses = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        var cekProses: kotlinx.coroutines.Deferred<TawaranUpdate?>? = null
    }
}
