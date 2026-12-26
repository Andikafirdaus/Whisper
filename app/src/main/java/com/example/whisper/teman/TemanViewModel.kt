package com.example.whisper.teman

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.KodeTeman
import com.example.whisper.akun.StatusAkun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemanUiState(
    val statusAkun: StatusAkun = StatusAkun.Memproses,
    val daftarTeman: List<Teman> = emptyList(),
    val permintaanMasuk: List<PermintaanTeman> = emptyList(),
    val memuatTeman: Boolean = false,
    val galatDaftar: String? = null,
    val kodeInput: String = "",
    val sedangMenambah: Boolean = false,
    val uidSedangDiproses: String? = null,
    val pesanHasil: String? = null,
    val apakahHasilBerhasil: Boolean = false,
    val statusTeman: Map<String, StatusTeman> = emptyMap()
)

private data class FormTemanState(
    val kodeInput: String = "",
    val sedangMenambah: Boolean = false,
    val uidSedangDiproses: String? = null,
    val pesanHasil: String? = null,
    val apakahHasilBerhasil: Boolean = false
)

class TemanViewModel(application: Application) : AndroidViewModel(application) {
    private val akunRepository = AkunRepository.getInstance(application)
    private val temanRepository = TemanRepository.getInstance(application)

    private val formState = MutableStateFlow(FormTemanState())

    private val daftarTeman = temanRepository.daftarTeman.shareIn(
        viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), replay = 1
    )

    val uiState: StateFlow<TemanUiState> = combine(
        akunRepository.status,
        daftarTeman,
        temanRepository.permintaanMasuk,
        formState,
        temanRepository.statusTeman(daftarTeman)
    ) { status, teman, permintaan, form, presence ->
        TemanUiState(
            statusAkun = status,
            daftarTeman = teman.daftar,
            permintaanMasuk = permintaan.daftar,
            memuatTeman = teman.memuat || permintaan.memuat,
            galatDaftar = teman.pesan ?: permintaan.pesan,
            kodeInput = form.kodeInput,
            sedangMenambah = form.sedangMenambah,
            uidSedangDiproses = form.uidSedangDiproses,
            pesanHasil = form.pesanHasil,
            apakahHasilBerhasil = form.apakahHasilBerhasil,
            statusTeman = if (status is StatusAkun.Masuk) {
                teman.daftar.mapNotNull { teman -> presence[teman.uid]?.let { teman.uid to it } }.toMap()
            } else emptyMap()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TemanUiState(statusAkun = akunRepository.status.value)
    )

    fun ubahKodeInput(input: String) {
        val terfilter = KodeTeman.normalisasi(input).take(KodeTeman.PANJANG)
        formState.update { it.copy(kodeInput = terfilter, pesanHasil = null) }
    }

    fun tambahTeman() {
        val kode = formState.value.kodeInput
        if (formState.value.sedangMenambah) return
        formState.update { it.copy(sedangMenambah = true, pesanHasil = null) }
        viewModelScope.launch {
            var hasil: HasilAksiTeman? = null
            try {
                hasil = temanRepository.tambahTeman(kode)
            } finally {
                val selesai = hasil
                formState.update {
                    it.copy(
                        kodeInput = if (selesai?.berhasil == true) "" else it.kodeInput,
                        sedangMenambah = false,
                        pesanHasil = selesai?.pesan ?: it.pesanHasil,
                        apakahHasilBerhasil = selesai?.berhasil ?: it.apakahHasilBerhasil
                    )
                }
            }
        }
    }

    fun terimaPermintaan(uidPengirim: String) {
        jalankanAksiItem(uidPengirim) { temanRepository.terima(uidPengirim) }
    }

    fun tolakPermintaan(uidPengirim: String) {
        jalankanAksiItem(uidPengirim) { temanRepository.tolak(uidPengirim) }
    }

    fun hapusTeman(uidTeman: String) {
        jalankanAksiItem(uidTeman) { temanRepository.hapusTeman(uidTeman) }
    }

    private fun jalankanAksiItem(uid: String, aksi: suspend () -> HasilAksiTeman) {
        if (formState.value.uidSedangDiproses != null) return
        formState.update { it.copy(uidSedangDiproses = uid, pesanHasil = null) }
        viewModelScope.launch {
            var hasil: HasilAksiTeman? = null
            try {
                hasil = aksi()
            } finally {
                val selesai = hasil
                formState.update {
                    it.copy(
                        uidSedangDiproses = null,
                        pesanHasil = selesai?.pesan ?: it.pesanHasil,
                        apakahHasilBerhasil = selesai?.berhasil ?: it.apakahHasilBerhasil
                    )
                }
            }
        }
    }
}
