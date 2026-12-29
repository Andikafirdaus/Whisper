package com.example.whisper.together

import android.app.Application
import android.net.ConnectivityManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.GalatDatabase
import com.example.whisper.akun.StatusAkun
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal class UndanganViewModel(private val aplikasi: Application) : AndroidViewModel(aplikasi) {
    private val akun = AkunRepository.getInstance(aplikasi)
    private val repository = UndanganRepository.getInstance(aplikasi)
    private val ruang = ListenTogetherManager
    val masuk = repository.masuk.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), BacaanUndangan()
    )
    val statusAkun = akun.status
    // Tetap di memori Activity agar snapshot yang diputar ulang tidak memunculkan banner lagi.
    private val sudahDibacaBanner = mutableSetOf<KunciUndangan>()

    fun catatUndanganUntukBanner(daftar: List<UndanganMasuk>): List<UndanganMasuk> =
        daftar.filter { sudahDibacaBanner.add(it.kunci()) }

    val sudahDiajak = repository.sudahDiajak
    private val _sibuk = MutableStateFlow(false)
    val sibuk = _sibuk.asStateFlow()
    private val _sedangDiajak = MutableStateFlow<String?>(null)
    val sedangDiajak = _sedangDiajak.asStateFlow()
    private val _pesan = MutableStateFlow<String?>(null)
    val pesan = _pesan.asStateFlow()

    private fun siapkanNamaAkun() {
        val nama = (statusAkun.value as? StatusAkun.Masuk)?.nama.orEmpty().trim()
        if (nama.isNotEmpty()) TogetherPreferences(aplikasi).nickname = nama
    }

    fun mulaiBareng() = proses { uidSaya ->
        if (ruang.uiState.value.kodeAktif() != null) return@proses
        periksaAkun(uidSaya)
        siapkanNamaAkun()
        ruang.createRoom(aplikasi)
        tungguRuang()
    }

    fun ajak(uid: String, temanOnline: Boolean) {
        if (putuskanBolehAjak(temanOnline, uid in sudahDiajak.value, sibuk.value) != IzinAjak.Boleh) return
        proses(uid) { uidSaya ->
            if (aplikasi.getSystemService(ConnectivityManager::class.java)?.activeNetwork == null) {
                throw GalatDatabase("Tidak ada koneksi internet.")
            }
            val kode = ruang.uiState.value.kodeAktif() ?: run {
                periksaAkun(uidSaya)
                siapkanNamaAkun()
                ruang.createRoom(aplikasi)
                tungguRuang()?.kodeAktif() ?: throw GalatDatabase("Ruang tidak dapat dibuat. Coba lagi nanti.")
            }
            periksaAkun(uidSaya)
            repository.ajak(uid, kode).getOrThrow()
        }
    }

    fun tolak(undangan: UndanganMasuk) = proses { repository.tolak(undangan.uidPengirim).getOrThrow() }

    fun gabung(undangan: UndanganMasuk, ruangYangDikonfirmasi: String? = null) = proses { uidSaya ->
        val kodeSaatIni = ruang.uiState.value.kodeAktif()
        if (kodeSaatIni != null && kodeSaatIni != undangan.kodeRuang && kodeSaatIni != ruangYangDikonfirmasi) {
            throw GalatDatabase("Ruang sudah berubah. Coba lagi.")
        }
        if (masuk.value.daftar.none { it.uidPengirim == undangan.uidPengirim && it.waktu == undangan.waktu }) {
            throw GalatDatabase(PESAN_RUANG_HILANG)
        }
        val kode = repository.terima(undangan).getOrThrow()
        periksaAkun(uidSaya)
        if (ruang.uiState.value.kodeAktif() == kode) return@proses
        if (ruang.uiState.value.kodeAktif() != null) {
            if (ruang.uiState.value.kodeAktif() != ruangYangDikonfirmasi) {
                throw GalatDatabase("Ruang sudah berubah. Coba lagi.")
            }
            ruang.leaveRoom(aplikasi)
        }
        siapkanNamaAkun()
        ruang.joinRoom(aplikasi, kode)
        if (tungguRuang()?.kodeAktif() != kode) throw GalatDatabase(PESAN_RUANG_HILANG)
    }

    private suspend fun tungguRuang(): TogetherUiState? = withTimeoutOrNull(15_000L) {
        ruang.uiState.first { it.status != TogetherStatus.Menghubungkan }
    }

    private fun proses(uidTeman: String? = null, aksi: suspend (String) -> Unit) {
        if (sibuk.value || ruang.uiState.value.status == TogetherStatus.Menghubungkan) return
        val uidSaya = if (akun.status.value is StatusAkun.Masuk) akun.uidSaatIni() else null
        if (uidSaya == null) return
        _sibuk.value = true
        _sedangDiajak.value = uidTeman
        _pesan.value = null
        viewModelScope.launch {
            try {
                aksi(uidSaya)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, e.javaClass.simpleName)
                _pesan.value = (e as? GalatDatabase)?.message ?: "Undangan tidak dapat diproses. Coba lagi nanti."
            } finally {
                _sedangDiajak.value = null
                _sibuk.value = false
            }
        }
    }

    private fun periksaAkun(uid: String) {
        if (akun.status.value !is StatusAkun.Masuk || akun.uidSaatIni() != uid) {
            throw GalatDatabase("Sesi akun telah berubah. Coba lagi.")
        }
    }

    private companion object {
        const val TAG = "UndanganViewModel"
        const val PESAN_RUANG_HILANG = "Ruang sudah tidak tersedia."
    }
}
