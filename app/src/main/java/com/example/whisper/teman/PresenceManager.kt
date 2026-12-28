package com.example.whisper.teman

import android.content.Context
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.StatusAkun
import com.example.whisper.akun.databaseAkun
import com.example.whisper.akun.tunggu
import com.example.whisper.data.repository.SettingsRepository
import com.example.whisper.together.ListenTogetherManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal class PresenceManager(context: Context, private val akun: AkunRepository) {
    private val aplikasi = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val layarDepan = MutableStateFlow(false)

    fun mulai() {
        akun.sebelumSignOut = ::sebelumKeluar
        scope.launch {
            denganAman {
                val lifecycle = ProcessLifecycleOwner.get().lifecycle
                layarDepan.value = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                lifecycle.addObserver(object : DefaultLifecycleObserver {
                    override fun onStart(owner: LifecycleOwner) { layarDepan.value = true }
                    override fun onStop(owner: LifecycleOwner) { layarDepan.value = false }
                })
                akun.status.map { if (it is StatusAkun.Masuk) akun.uidSaatIni() else null }
                    .distinctUntilChanged().collectLatest { uid ->
                        if (uid != null) denganAman { jalankanSesi(uid) }
                    }
            }
        }
    }

    private suspend fun jalankanSesi(uid: String): Unit = coroutineScope {
        val pengaturan = SettingsRepository.getInstance(aplikasi)
        val pemutar = amatiPemutarPresence(aplikasi)
            .stateIn(this, SharingStarted.Eagerly, PemutarPresence())
        val ref = databaseAkun.child(PATH_STATUS).child(uid)
        amatiKoneksi().distinctUntilChanged().collectLatest { terhubung ->
            if (!terhubung) return@collectLatest
            combine(layarDepan, pemutar) { depan, media -> sebaiknyaOnline(depan, media.sedangDiputar) }
                .distinctUntilChanged().collectLatest { online ->
                    denganAman {
                        if (!masihMasuk(uid)) return@denganAman
                        if (!online) {
                            ref.setValue(statusDasar(false)).tunggu()
                        } else {
                            // Tunggu konfirmasi server sebelum memublikasikan online.
                            ref.onDisconnect().setValue(statusDasar(false)).tunggu()
                            if (!masihMasuk(uid)) return@denganAman
                            ref.setValue(statusDasar(true)).tunggu()
                            bagikanLagu(uid, ref, pemutar, pengaturan)
                        }
                    }
                }
        }
    }

    private fun amatiKoneksi() = callbackFlow {
        val ref = databaseAkun.child(PATH_KONEKSI)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    trySend(snapshot.value == true)
                } catch (e: Exception) {
                    Log.w(TAG, e.javaClass.simpleName)
                    trySend(false)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, error.javaClass.simpleName)
                trySend(false)
                close()
            }
        }
        try {
            ref.addValueEventListener(listener)
            awaitClose()
        } finally {
            denganAman { ref.removeEventListener(listener) }
        }
    }

    private fun masihMasuk(uid: String): Boolean =
        akun.status.value is StatusAkun.Masuk && akun.uidSaatIni() == uid

    private suspend fun sebelumKeluar() {
        denganAman {
            if (perluKeluarRuangSaatLogout(ListenTogetherManager.uiState.value.kodeRuang)) {
                withTimeoutOrNull(BATAS_KELUAR_BARENG_MS) {
                    // Job jaringan terpisah; timeout membatasi penantian, bukan pembersihan lokal.
                    ListenTogetherManager.leaveRoom(aplikasi)?.join()
                }
            }
        }
        denganAman {
            val uid = akun.uidSaatIni() ?: return@denganAman
            val ref = databaseAkun.child(PATH_STATUS).child(uid)
            // Jika server tidak mengonfirmasi offline, pertahankan cadangan onDisconnect.
            val selesai = withTimeoutOrNull(BATAS_KELUAR_MS) {
                ref.setValue(statusDasar(false)).tunggu()
                ref.onDisconnect().cancel().tunggu()
                true
            }
            if (selesai != true) Log.w(TAG, "TimeoutCancellationException")
        }
    }

    private fun statusDasar(online: Boolean) = mapOf(
        "online" to online,
        "terakhir" to ServerValue.TIMESTAMP,
        "lagu" to null
    )

    private suspend inline fun denganAman(aksi: () -> Unit) {
        try {
            aksi()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, e.javaClass.simpleName)
        }
    }

    private companion object {
        const val TAG = "PresenceManager"
        const val JEDA_LAGU_MS = 1_500L
        const val BATAS_KELUAR_MS = 2_000L
        const val BATAS_KELUAR_BARENG_MS = 3_000L
    }

    private suspend fun bagikanLagu(
        uid: String,
        ref: DatabaseReference,
        pemutar: StateFlow<PemutarPresence>,
        pengaturan: SettingsRepository
    ) {
        val refLagu = ref.child("lagu")
        var terakhirDikirim: Pair<String, String>? = null
        fun kandidat(media: PemutarPresence, aktif: Boolean) =
            putuskanLaguDibagikan(media.sedangDiputar, aktif, media.judul, media.artis)

        suspend fun tulisJikaBerubah(lagu: Pair<String, String>?) {
            if (lagu == terakhirDikirim || !masihMasuk(uid)) return
            denganAman {
                val nilai = lagu?.let { (judul, artis) ->
                    mapOf("judul" to judul, "artis" to artis.ifEmpty { ARTIS_TIDAK_DIKETAHUI })
                }
                val operasi = refLagu.setValue(nilai)
                // Firebase tidak membatalkan write yang sudah dikirim saat coroutine dibatalkan.
                val sebelumnya = terakhirDikirim
                terakhirDikirim = lagu
                try {
                    operasi.tunggu()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    terakhirDikirim = sebelumnya
                    throw e
                }
            }
        }

        combine(pemutar, pengaturan.tampilkanLagu, ::kandidat)
            .distinctUntilChanged().collectLatest { lagu ->
                if (lagu == terakhirDikirim) return@collectLatest
                tulisJikaBerubah(null)
                if (lagu != null) {
                    delay(JEDA_LAGU_MS)
                    if (lagu == kandidat(pemutar.value, pengaturan.tampilkanLagu.value)) {
                        tulisJikaBerubah(lagu)
                    }
                }
            }
    }
}
