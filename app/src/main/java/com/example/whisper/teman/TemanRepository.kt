package com.example.whisper.teman

import android.content.Context
import android.net.ConnectivityManager
import android.util.Log
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.GalatDatabase
import com.example.whisper.akun.KodeTeman
import com.example.whisper.akun.StatusAkun
import com.example.whisper.akun.databaseAkun
import com.example.whisper.akun.tunggu
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException

data class BacaanTeman<out T>(
    val daftar: List<T> = emptyList(),
    val memuat: Boolean = false,
    val pesan: String? = null
)

data class Teman(
    val uid: String,
    val nama: String,
    val urlFoto: String?,
    val sejak: Long
)

data class PermintaanTeman(
    val uid: String,
    val nama: String,
    val urlFoto: String?,
    val waktu: Long
)

data class HasilAksiTeman(
    val berhasil: Boolean,
    val pesan: String
)

class TemanRepository private constructor(context: Context) {
    private val aplikasi = context.applicationContext
    private val akunRepository = AkunRepository.getInstance(aplikasi)
    private val database get() = databaseAkun

    val daftarTeman = amati(PATH_TEMAN) { data ->
        data.children.mapNotNull { anak ->
            anak.key?.let { Teman(it, anak.nama(), anak.foto(), anak.child("sejak").value as? Long ?: 0L) }
        }.sortedBy { it.nama.lowercase() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    internal fun statusTeman(daftar: Flow<BacaanTeman<Teman>>): Flow<Map<String, StatusTeman>> = daftar
        .map { bacaan -> bacaan.daftar.map { it.uid }.toSet() }
        .distinctUntilChanged()
        .flatMapLatest { uidTeman ->
            if (uidTeman.isEmpty()) flowOf(emptyMap()) else {
                combine(uidTeman.map { uid -> amatiStatusTeman(uid).map { uid to it } }) { it.toMap() }
                    .onStart { emit(uidTeman.associateWith { StatusTeman() }) }
            }
        }

    private fun amatiStatusTeman(uid: String): Flow<StatusTeman> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = try {
                    if (snapshot.child("online").value != true) StatusTeman() else {
                        val lagu = snapshot.child("lagu")
                        StatusTeman(
                            online = true,
                            judul = lagu.child("judul").value as? String,
                            artis = (lagu.child("artis").value as? String)
                                ?.takeUnless { it == ARTIS_TIDAK_DIKETAHUI }
                        )
                    }
                } catch (e: Exception) {
                    Log.w(TAG, e.javaClass.simpleName)
                    StatusTeman()
                }
                trySend(status)
            }

            override fun onCancelled(error: DatabaseError) {
                if (error.code != DatabaseError.PERMISSION_DENIED) Log.w(TAG, error.javaClass.simpleName)
                trySend(StatusTeman())
                close()
            }
        }
        var ref: DatabaseReference? = null
        try {
            ref = database.child(PATH_STATUS).child(uid)
            ref.addValueEventListener(listener)
            awaitClose()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, e.javaClass.simpleName)
            trySend(StatusTeman())
        } finally {
            try {
                ref?.removeEventListener(listener)
            } catch (e: Exception) {
                Log.w(TAG, e.javaClass.simpleName)
            }
        }
    }.onStart { emit(StatusTeman()) }.distinctUntilChanged()

    val permintaanMasuk = amati(PATH_PERMINTAAN) { data ->
        data.children.mapNotNull { anak ->
            anak.key?.let { PermintaanTeman(it, anak.nama(), anak.foto(), anak.child("waktu").value as? Long ?: 0L) }
        }.sortedByDescending { it.waktu }
    }

    suspend fun tambahTeman(kodeInput: String): HasilAksiTeman {
        val akun = akunRepository.status.value as? StatusAkun.Masuk
            ?: return HasilAksiTeman(false, "Masuk dengan Google terlebih dahulu.")
        val uidSaya = akunRepository.uidSaatIni()
            ?: return HasilAksiTeman(false, "Sesi akun tidak tersedia.")

        val kodeNormal = KodeTeman.normalisasi(kodeInput)
        val cekAwal = putuskanTambahTeman(
            kodeInput = kodeNormal,
            kodeSendiri = akun.kodeTeman,
            uidSaya = uidSaya,
            uidPemilik = null,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        if (cekAwal == HasilTambahTeman.KodeTidakValid || cekAwal == HasilTambahTeman.KodeSendiri) {
            return HasilAksiTeman(false, pesanUntuk(cekAwal))
        }

        return jalankanDenganAman("Permintaan teman gagal dikirim.") {
            periksaKoneksi()
            val uidTujuan = database.child(PATH_KODE_TEMAN).child(kodeNormal).get().tunggu()
                .getValue(String::class.java)
                ?.takeIf { adalahKeyAman(it) }

            if (uidTujuan == null) {
                return@jalankanDenganAman HasilAksiTeman(false, pesanUntuk(HasilTambahTeman.KodeTidakDitemukan))
            }
            if (uidTujuan == uidSaya) {
                return@jalankanDenganAman HasilAksiTeman(false, pesanUntuk(HasilTambahTeman.KodeSendiri))
            }

            val profilTujuanSnap = database.child(PATH_PENGGUNA).child(uidTujuan).get().tunggu()
            val pemilikValid = if (profilTujuanSnap.exists()) uidTujuan else null
            if (pemilikValid == null) {
                return@jalankanDenganAman HasilAksiTeman(false, pesanUntuk(HasilTambahTeman.KodeTidakDitemukan))
            }

            val sudahBerteman = database.child(PATH_TEMAN).child(uidSaya).child(pemilikValid).get().tunggu().exists()
            val adaPermintaanDariDia = if (!sudahBerteman) {
                database.child(PATH_PERMINTAAN).child(uidSaya).child(pemilikValid).get().tunggu().exists()
            } else {
                false
            }
            val sudahMengirimKeDia = if (!sudahBerteman && !adaPermintaanDariDia) {
                database.child(PATH_PERMINTAAN).child(pemilikValid).child(uidSaya).get().tunggu().exists()
            } else {
                false
            }

            when (
                val keputusan = putuskanTambahTeman(
                    kodeInput = kodeNormal,
                    kodeSendiri = akun.kodeTeman,
                    uidSaya = uidSaya,
                    uidPemilik = pemilikValid,
                    sudahBerteman = sudahBerteman,
                    adaPermintaanDariDia = adaPermintaanDariDia,
                    sudahMengirimKeDia = sudahMengirimKeDia
                )
            ) {
                HasilTambahTeman.TerimaSaja -> {
                    periksaSesi(uidSaya)
                    terima(pemilikValid)
                }
                HasilTambahTeman.KirimPermintaan -> {
                    periksaSesi(uidSaya)
                    val data = mapOf(
                        "nama" to akun.nama,
                        "foto" to akun.urlFoto.orEmpty(),
                        "waktu" to ServerValue.TIMESTAMP
                    )
                    database.child(PATH_PERMINTAAN).child(pemilikValid).child(uidSaya).setValue(data).tunggu()
                    HasilAksiTeman(true, "Permintaan teman terkirim.")
                }
                else -> HasilAksiTeman(false, pesanUntuk(keputusan))
            }
        }
    }

    suspend fun terima(uidPengirim: String): HasilAksiTeman {
        val akun = akunRepository.status.value as? StatusAkun.Masuk
            ?: return HasilAksiTeman(false, "Masuk dengan Google terlebih dahulu.")
        val uidSaya = akunRepository.uidSaatIni()
            ?: return HasilAksiTeman(false, "Sesi akun tidak tersedia.")
        if (!adalahKeyAman(uidPengirim) || uidPengirim == uidSaya) {
            return HasilAksiTeman(false, "Permintaan teman tidak valid.")
        }

        return jalankanDenganAman("Gagal menerima permintaan teman.") {
            periksaKoneksi()
            val permintaanSnap = database.child(PATH_PERMINTAAN).child(uidSaya).child(uidPengirim).get().tunggu()
            if (!permintaanSnap.exists()) {
                return@jalankanDenganAman HasilAksiTeman(false, "Permintaan sudah tidak tersedia.")
            }

            val profilPengirim = database.child(PATH_PENGGUNA).child(uidPengirim).get().tunggu()
            if (!profilPengirim.exists()) {
                return@jalankanDenganAman HasilAksiTeman(false, "Profil pengirim tidak tersedia.")
            }
            periksaSesi(uidSaya)

            val pembaruan = hashMapOf<String, Any?>(
                "$PATH_TEMAN/$uidSaya/$uidPengirim" to mapOf(
                    "nama" to profilPengirim.nama(),
                    "foto" to profilPengirim.foto().orEmpty(),
                    "sejak" to ServerValue.TIMESTAMP
                ),
                "$PATH_TEMAN/$uidPengirim/$uidSaya" to mapOf(
                    "nama" to akun.nama,
                    "foto" to akun.urlFoto.orEmpty(),
                    "sejak" to ServerValue.TIMESTAMP
                ),
                "$PATH_PERMINTAAN/$uidSaya/$uidPengirim" to null
            )
            database.updateChildren(pembaruan).tunggu()
            HasilAksiTeman(true, "Permintaan teman diterima.")
        }
    }

    suspend fun tolak(uidPengirim: String): HasilAksiTeman {
        if (akunRepository.status.value !is StatusAkun.Masuk) {
            return HasilAksiTeman(false, "Masuk dengan Google terlebih dahulu.")
        }
        val uidSaya = akunRepository.uidSaatIni()
            ?: return HasilAksiTeman(false, "Sesi akun tidak tersedia.")
        if (!adalahKeyAman(uidPengirim)) {
            return HasilAksiTeman(false, "Permintaan teman tidak valid.")
        }

        return jalankanDenganAman("Gagal menolak permintaan teman.") {
            periksaKoneksi()
            database.child(PATH_PERMINTAAN).child(uidSaya).child(uidPengirim).removeValue().tunggu()
            HasilAksiTeman(true, "Permintaan teman ditolak.")
        }
    }

    suspend fun hapusTeman(uidTeman: String): HasilAksiTeman {
        if (akunRepository.status.value !is StatusAkun.Masuk) {
            return HasilAksiTeman(false, "Masuk dengan Google terlebih dahulu.")
        }
        val uidSaya = akunRepository.uidSaatIni()
            ?: return HasilAksiTeman(false, "Sesi akun tidak tersedia.")
        if (!adalahKeyAman(uidTeman) || uidTeman == uidSaya) {
            return HasilAksiTeman(false, "Data teman tidak valid.")
        }

        return jalankanDenganAman("Gagal menghapus teman.") {
            periksaKoneksi()
            val penghapusan = hashMapOf<String, Any?>(
                "$PATH_TEMAN/$uidSaya/$uidTeman" to null,
                "$PATH_TEMAN/$uidTeman/$uidSaya" to null
            )
            database.updateChildren(penghapusan).tunggu()
            HasilAksiTeman(true, "Teman dihapus.")
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> amati(path: String, baca: (DataSnapshot) -> List<T>): Flow<BacaanTeman<T>> =
        akunRepository.status.flatMapLatest { status ->
            val uid = if (status is StatusAkun.Masuk) akunRepository.uidSaatIni() else null
            if (uid == null) flowOf(BacaanTeman()) else callbackFlow {
                val pesanDefault = "Daftar tidak dapat dimuat. Coba lagi nanti."
                val ref = try {
                    database.child(path).child(uid)
                } catch (e: Exception) {
                    trySend(BacaanTeman(pesan = pesanGalat(e, pesanDefault)))
                    close()
                    return@callbackFlow
                }
                trySend(BacaanTeman(memuat = true))
                val listener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val hasil = try {
                            BacaanTeman(baca(snapshot))
                        } catch (e: Exception) {
                            BacaanTeman(pesan = pesanGalat(e, pesanDefault))
                        }
                        trySend(hasil)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        val pesan = when (error.code) {
                            DatabaseError.PERMISSION_DENIED -> PESAN_IZIN_DITOLAK
                            DatabaseError.DISCONNECTED, DatabaseError.NETWORK_ERROR -> PESAN_OFFLINE
                            else -> pesanDefault
                        }
                        Log.w(TAG, error.javaClass.simpleName)
                        trySend(BacaanTeman(pesan = pesan))
                        close()
                    }
                }
                try {
                    ref.addValueEventListener(listener)
                } catch (e: Exception) {
                    trySend(BacaanTeman(pesan = pesanGalat(e, pesanDefault)))
                    close()
                }
                awaitClose {
                    try {
                        ref.removeEventListener(listener)
                    } catch (e: Exception) {
                        Log.w(TAG, e.javaClass.simpleName)
                    }
                }
            }
        }

    private suspend fun jalankanDenganAman(
        pesanDefault: String,
        aksi: suspend () -> HasilAksiTeman
    ): HasilAksiTeman = try {
        withTimeoutOrNull(15_000L) { aksi() }
            ?: HasilAksiTeman(false, "Koneksi terlalu lama. Periksa status sebelum mencoba lagi.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        HasilAksiTeman(false, pesanGalat(e, pesanDefault))
    }

    private fun pesanGalat(error: Exception, pesanDefault: String): String {
        Log.w(TAG, error.javaClass.simpleName)
        return when {
            error is GalatDatabase -> error.message
            error is FirebaseNetworkException || error is IOException -> PESAN_OFFLINE
            error is DatabaseException &&
                error.message.orEmpty().contains("permission denied", ignoreCase = true) -> PESAN_IZIN_DITOLAK
            else -> pesanDefault
        }
    }

    private fun pesanUntuk(hasil: HasilTambahTeman): String = when (hasil) {
        HasilTambahTeman.KodeTidakValid -> "Kode teman harus 8 karakter yang valid."
        HasilTambahTeman.KodeSendiri -> "Itu kode temanmu sendiri."
        HasilTambahTeman.KodeTidakDitemukan -> "Kode teman tidak ditemukan."
        HasilTambahTeman.SudahBerteman -> "Kalian sudah berteman."
        HasilTambahTeman.SudahMengirim -> "Permintaan sudah dikirim."
        HasilTambahTeman.TerimaSaja -> "Permintaan teman diterima."
        HasilTambahTeman.KirimPermintaan -> "Permintaan teman terkirim."
    }

    private fun periksaKoneksi() {
        val koneksi = aplikasi.getSystemService(ConnectivityManager::class.java)
        if (koneksi?.activeNetwork == null) throw GalatDatabase(PESAN_OFFLINE)
    }

    private fun periksaSesi(uidSaya: String) {
        if (akunRepository.status.value !is StatusAkun.Masuk) {
            throw GalatDatabase("Masuk dengan Google terlebih dahulu.")
        }
        val uidAktual = akunRepository.uidSaatIni()
            ?: throw GalatDatabase("Sesi akun tidak tersedia.")
        if (uidAktual != uidSaya) throw GalatDatabase("Sesi akun telah berubah. Ulangi permintaan.")
    }

    private fun adalahKeyAman(key: String): Boolean =
        key.isNotBlank() && key.none { it in ".#$[]/" || it.isISOControl() }

    private fun DataSnapshot.nama(): String =
        (child("nama").value as? String).orEmpty().ifBlank { "Pengguna Google" }

    private fun DataSnapshot.foto(): String? =
        (child("foto").value as? String)?.takeIf { it.isNotBlank() }

    companion object {
        private const val TAG = "TemanRepository"
        private const val PATH_KODE_TEMAN = "kodeTeman"
        private const val PATH_PENGGUNA = "pengguna"
        private const val PATH_PERMINTAAN = "permintaanTeman"
        private const val PATH_TEMAN = "teman"
        private const val PESAN_IZIN_DITOLAK = "Database menolak akses. Coba lagi nanti."
        private const val PESAN_OFFLINE = "Tidak ada koneksi internet."

        @Volatile private var instance: TemanRepository? = null

        fun getInstance(context: Context): TemanRepository = instance ?: synchronized(this) {
            instance ?: TemanRepository(context.applicationContext).also { instance = it }
        }
    }
}
