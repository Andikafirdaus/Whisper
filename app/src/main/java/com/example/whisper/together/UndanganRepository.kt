package com.example.whisper.together

import android.content.Context
import android.net.ConnectivityManager
import android.os.SystemClock
import android.util.Log
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.GalatDatabase
import com.example.whisper.akun.StatusAkun
import com.example.whisper.akun.databaseAkun
import com.example.whisper.akun.transaksi
import com.example.whisper.akun.tunggu
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException

internal class UndanganMasuk(
    val uidPengirim: String,
    val nama: String,
    val foto: String?,
    val kodeRuang: String,
    val waktu: Long
)

internal data class BacaanUndangan(
    val daftar: List<UndanganMasuk> = emptyList(),
    val pesan: String? = null
)

internal class UndanganRepository private constructor(private val aplikasi: Context) {
    private val akun = AkunRepository.getInstance(aplikasi)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val operasiKirim = Mutex()
    private val terkirim = mutableMapOf<String, Kiriman>()
    private val _sudahDiajak = MutableStateFlow<Set<String>>(emptySet())
    val sudahDiajak = _sudahDiajak.asStateFlow()

    private class Kiriman(val ref: DatabaseReference, val uidSaya: String, val kode: String) {
        var timer: Job? = null
    }

    init {
        scope.launch {
            combine(akun.status, ListenTogetherManager.uiState) { status, ruang ->
                val uid = if (status is StatusAkun.Masuk) akun.uidSaatIni() else null
                uid to ruang.kodeAktif()
            }.distinctUntilChanged().collect { (uid, kode) ->
                batalkanSemuaUndangan(uid, kode)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val masuk: Flow<BacaanUndangan> = akun.status.map {
        if (it is StatusAkun.Masuk) akun.uidSaatIni() else null
    }.distinctUntilChanged().flatMapLatest { uid ->
        if (uid == null) flowOf(BacaanUndangan()) else amatiMasuk(uid)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun amatiMasuk(uid: String): Flow<BacaanUndangan> = combine(
        amati { databaseAkun.child(PATH_UNDANGAN).child(uid) },
        amati { databaseAkun.child(".info/serverTimeOffset") }
    ) { daftar, offset -> daftar to offset }.transformLatest { (daftar, offset) ->
        val galat = daftar.pesan ?: offset.pesan
        val selisih = offset.snapshot?.value as? Number
        if (galat != null || selisih == null) {
            emit(BacaanUndangan(pesan = galat))
            return@transformLatest
        }
        val waktuServer = System.currentTimeMillis() + selisih.toLong()
        val awal = SystemClock.elapsedRealtime()
        var sisa = daftar.snapshot?.children?.mapNotNull { bacaUndangan(it) }.orEmpty()
            .sortedByDescending { it.waktu }
        do {
            val sekarang = waktuServer + (SystemClock.elapsedRealtime() - awal)
            val (hapus, tampil) = sisa.partition { undanganKedaluwarsa(it.waktu, sekarang) }
            emit(BacaanUndangan(tampil))
            hapus.forEach { undangan -> scope.launch { amanBersihkan { hapusVersi(uid, undangan) } } }
            sisa = tampil
            if (sisa.isNotEmpty()) delay((sisa.minOf { it.waktu } - sekarang + UMUR_UNDANGAN_MS).coerceAtLeast(1L))
        } while (sisa.isNotEmpty())
    }

    private fun bacaUndangan(snapshot: DataSnapshot): UndanganMasuk? {
        val uid = snapshot.key ?: return null
        val kode = (snapshot.child("kodeRuang").value as? String)?.takeIf { kodeValid(it) } ?: return null
        val waktu = (snapshot.child("waktu").value as? Long)?.takeIf { it > 0 } ?: return null
        val nama = (snapshot.child("nama").value as? String).orEmpty().ifBlank { "Teman" }
        return UndanganMasuk(uid, nama, snapshot.child("foto").value as? String, kode, waktu)
    }

    suspend fun ajak(uidTeman: String, kodeRuang: String): Result<Unit> = operasiKirim.withLock {
        jalankan {
            val (uidSaya, profil) = sesi()
            if (!kodeValid(kodeRuang) || ListenTogetherManager.uiState.value.kodeAktif() != kodeRuang) {
                throw GalatDatabase("Ruang sudah tidak tersedia.")
            }
            if (uidTeman == uidSaya || uidTeman.isBlank() || uidTeman.any { it in ".#$[]/" || it.isISOControl() }) {
                throw GalatDatabase("Teman tidak tersedia.")
            }
            val path = databaseAkun.child(PATH_UNDANGAN).child(uidTeman).child(uidSaya)
            val kiriman = Kiriman(path, uidSaya, kodeRuang)
            try {
                path.setValue(mapOf(
                    "nama" to profil.nama,
                    "foto" to profil.urlFoto.orEmpty(),
                    "kodeRuang" to kodeRuang,
                    "waktu" to ServerValue.TIMESTAMP
                )).tunggu()
                path.onDisconnect().removeValue().tunggu()
                if (sesi().first != uidSaya || ListenTogetherManager.uiState.value.kodeAktif() != kodeRuang) {
                    throw GalatDatabase("Ruang sudah tidak tersedia.")
                }
                terkirim[uidTeman] = kiriman
                _sudahDiajak.value = terkirim.keys.toSet()
                kiriman.timer = scope.launch {
                    delay(UMUR_UNDANGAN_MS)
                    operasiKirim.withLock {
                        if (terkirim[uidTeman] === kiriman) {
                            terkirim.remove(uidTeman)
                            _sudahDiajak.value = terkirim.keys.toSet()
                            mulaiBersihkan(kiriman)
                        }
                    }
                }
            } catch (e: Exception) {
                // SDK bisa tetap mengantrekan write setelah tunggu dibatalkan.
                mulaiBersihkan(kiriman)
                throw e
            }
        }
    }

    private suspend fun batalkanSemuaUndangan(uidAktif: String?, kodeAktif: String?) = operasiKirim.withLock {
        val lama = terkirim.filterValues { it.uidSaya != uidAktif || it.kode != kodeAktif }
        terkirim.keys.removeAll(lama.keys)
        _sudahDiajak.value = terkirim.keys.toSet()
        lama.values.forEach {
            it.timer?.cancel()
            mulaiBersihkan(it)
        }
    }

    private fun mulaiBersihkan(kiriman: Kiriman) {
        // Antrekan penghapusan sebelum melepas mutex agar kiriman berikutnya tidak terhapus.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            amanBersihkan {
                kiriman.ref.removeValue().tunggu()
                operasiKirim.withLock {
                    if (terkirim.values.none { it.ref == kiriman.ref }) {
                        kiriman.ref.onDisconnect().cancel().tunggu()
                    }
                }
            }
        }
    }

    suspend fun tolak(uidPengirim: String): Result<Unit> = jalankan {
        databaseAkun.child(PATH_UNDANGAN).child(sesi().first).child(uidPengirim).removeValue().tunggu()
    }

    suspend fun terima(undangan: UndanganMasuk): Result<String> = jalankan {
        if (!hapusVersi(sesi().first, undangan)) throw GalatDatabase("Ruang sudah tidak tersedia.")
        undangan.kodeRuang
    }

    // Jangan hapus undangan pengganti bila snapshot lama kedaluwarsa atau diklik.
    private suspend fun hapusVersi(uidSaya: String, undangan: UndanganMasuk): Boolean {
        val ref = databaseAkun.child(PATH_UNDANGAN).child(uidSaya).child(undangan.uidPengirim)
        var cocok = false
        val hasil = ref.transaksi {
            cocok = it.child("waktu").value == undangan.waktu && it.child("kodeRuang").value == undangan.kodeRuang
            when {
                cocok -> {
                    it.value = null
                    Transaction.success(it)
                }
                // Cache lokal boleh kosong; biarkan server memicu retry jika datanya ada.
                it.value == null -> Transaction.success(it)
                else -> Transaction.abort()
            }
        }
        return hasil.committed && cocok
    }

    private fun kodeValid(kode: String) =
        kode.length == 6 && kode.all { it in "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" }

    private fun sesi(): Pair<String, StatusAkun.Masuk> {
        val profil = akun.status.value as? StatusAkun.Masuk
        val uid = akun.uidSaatIni()
        if (profil == null || uid == null) throw GalatDatabase("Masuk dengan Google terlebih dahulu.")
        return uid to profil
    }

    private data class Amatan(val snapshot: DataSnapshot?, val pesan: String? = null)

    private fun amati(buatRef: () -> DatabaseReference): Flow<Amatan> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) { trySend(Amatan(snapshot)) }

            override fun onCancelled(error: DatabaseError) {
                Log.w(TAG, error.javaClass.simpleName)
                val pesan = when (error.code) {
                    DatabaseError.PERMISSION_DENIED -> PESAN_IZIN_DITOLAK
                    DatabaseError.DISCONNECTED, DatabaseError.NETWORK_ERROR -> PESAN_OFFLINE
                    else -> PESAN_OPERASI
                }
                trySend(Amatan(null, pesan))
                close()
            }
        }
        var ref: DatabaseReference? = null
        try {
            ref = buatRef()
            ref.addValueEventListener(listener)
            awaitClose()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            trySend(Amatan(null, pesanGalat(e)))
        } finally {
            try {
                ref?.removeEventListener(listener)
            } catch (e: Exception) {
                Log.w(TAG, e.javaClass.simpleName)
            }
        }
    }

    private suspend fun <T : Any> jalankan(aksi: suspend () -> T): Result<T> = try {
        if (aplikasi.getSystemService(ConnectivityManager::class.java)?.activeNetwork == null) {
            throw GalatDatabase(PESAN_OFFLINE)
        }
        val hasil = withTimeoutOrNull(15_000L) { aksi() }
            ?: throw GalatDatabase("Koneksi terlalu lama. Coba lagi nanti.")
        Result.success(hasil)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(GalatDatabase(pesanGalat(e)))
    }

    private suspend fun amanBersihkan(aksi: suspend () -> Unit) {
        try {
            withTimeoutOrNull(15_000L) { aksi() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, e.javaClass.simpleName)
        }
    }

    private fun pesanGalat(e: Exception): String {
        Log.w(TAG, e.javaClass.simpleName)
        return when {
            e is GalatDatabase -> e.message
            e is FirebaseNetworkException || e is IOException -> PESAN_OFFLINE
            e is DatabaseException && e.message.orEmpty().contains("permission denied", true) -> PESAN_IZIN_DITOLAK
            else -> PESAN_OPERASI
        }
    }

    companion object {
        private const val TAG = "UndanganRepository"
        private const val PATH_UNDANGAN = "undangan"
        private const val PESAN_OPERASI = "Undangan tidak dapat diproses. Coba lagi nanti."
        private const val PESAN_IZIN_DITOLAK = "Database menolak akses. Coba lagi nanti."
        private const val PESAN_OFFLINE = "Tidak ada koneksi internet."
        @Volatile private var instance: UndanganRepository? = null

        fun getInstance(context: Context): UndanganRepository = instance ?: synchronized(this) {
            instance ?: UndanganRepository(context.applicationContext).also { instance = it }
        }
    }
}

internal fun TogetherUiState.kodeAktif(): String? = kodeRuang?.takeIf { status == TogetherStatus.Terhubung }
