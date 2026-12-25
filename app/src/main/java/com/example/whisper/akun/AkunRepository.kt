package com.example.whisper.akun

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.whisper.R
import com.example.whisper.together.TogetherPreferences
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Logger
import com.google.firebase.database.MutableData
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed interface StatusAkun {
    data object BelumMasuk : StatusAkun
    data object Memproses : StatusAkun
    data class Masuk(val nama: String, val urlFoto: String?, val kodeTeman: String) : StatusAkun
    data class Galat(val pesan: String, val sudahAutentikasi: Boolean) : StatusAkun
}

class AkunRepository(context: Context) {
    private val aplikasi = context.applicationContext
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy {
        FirebaseDatabase.getInstance(TogetherPreferences.DEFAULT_SERVER_URL).apply {
            setLogLevel(Logger.Level.NONE)
        }.reference
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _status = MutableStateFlow<StatusAkun>(StatusAkun.Memproses)
    val status = _status.asStateFlow()

    init {
        scope.launch { proses("Sesi akun tidak dapat dipulihkan.") { statusSesi() } }
    }

    // Operasi akun dimulai dari main thread; Activity hanya digunakan untuk pemilih Google.
    suspend fun signIn(activityContext: Activity) {
        if (_status.value == StatusAkun.Memproses || _status.value is StatusAkun.Masuk) return
        _status.value = StatusAkun.Memproses
        try {
            val kredensial = if (auth.currentUser == null) {
                periksaKoneksi()
                val opsi = GetSignInWithGoogleOption.Builder(
                    activityContext.getString(R.string.default_web_client_id)
                ).build()
                val hasil = CredentialManager.create(activityContext).getCredential(
                    context = activityContext,
                    request = GetCredentialRequest.Builder().addCredentialOption(opsi).build()
                ).credential
                if (hasil !is CustomCredential ||
                    hasil.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) throw GalatAkun("Kredensial Google tidak didukung.")
                val token = GoogleIdTokenCredential.createFrom(hasil.data).idToken
                GoogleAuthProvider.getCredential(token, null)
            } else null
            scope.launch {
                proses("Tidak dapat masuk dengan Google.") {
                    if (kredensial != null) auth.signInWithCredential(kredensial).tunggu()
                    statusSesi()
                }
            }
        } catch (_: GetCredentialCancellationException) {
            _status.value = StatusAkun.BelumMasuk
        } catch (e: CancellationException) {
            _status.value = StatusAkun.BelumMasuk
            throw e
        } catch (e: Exception) {
            tampilkanGalat(e, "Tidak dapat masuk dengan Google.")
        }
    }

    fun signOut() {
        if (_status.value == StatusAkun.Memproses) return
        _status.value = StatusAkun.Memproses
        scope.launch {
            proses("Sesi Google tidak dapat dibersihkan.") {
                auth.signOut()
                withTimeoutOrNull(15_000L) {
                    CredentialManager.create(aplikasi).clearCredentialState(ClearCredentialStateRequest())
                    StatusAkun.BelumMasuk
                } ?: throw GalatAkun("Sesi Google tidak dapat dibersihkan.")
            }
        }
    }

    private suspend fun statusSesi(): StatusAkun {
        val user = auth.currentUser ?: return StatusAkun.BelumMasuk
        periksaKoneksi()
        return try {
            withTimeoutOrNull(15_000L) { simpanProfil(user) }
                ?: throw GalatAkun("Profil tidak dapat dimuat. Periksa koneksi internet.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: GalatAkun) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Sinkronisasi profil: ${e.javaClass.simpleName}")
            throw GalatAkun("Profil tidak dapat diakses. Periksa koneksi atau izin database.")
        }
    }

    private suspend fun proses(pesanDefault: String, aksi: suspend () -> StatusAkun) {
        try {
            _status.value = aksi()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            tampilkanGalat(e, pesanDefault)
        }
    }

    private suspend fun simpanProfil(user: FirebaseUser): StatusAkun.Masuk {
        val profil = database.child("pengguna").child(user.uid)
        val awal = profil.get().tunggu()
        val nama = user.displayName.orEmpty().ifBlank { "Pengguna Google" }
        val foto = user.photoUrl?.toString().orEmpty()
        val tersimpan = if (awal.child("kodeTeman").value == null) {
            val kandidat = klaimKode(user.uid)
            val hasil = profil.transaksi { nilai ->
                if (nilai.child("kodeTeman").value != null) return@transaksi Transaction.abort()
                nilai.child("nama").value = nama
                nilai.child("foto").value = foto
                nilai.child("kodeTeman").value = kandidat
                nilai.child("dibuat").value = ServerValue.TIMESTAMP
                Transaction.success(nilai)
            }
            hasil.snapshot ?: throw GalatAkun("Kode teman tidak dapat disimpan.")
        } else {
            awal
        }
        val kode = tersimpan.child("kodeTeman").getValue(String::class.java)
            ?.takeIf(KodeTeman::adalahValid) ?: throw GalatAkun("Kode teman profil tidak valid.")
        val perubahan = buildMap<String, Any> {
            if (tersimpan.child("nama").getValue(String::class.java) != nama) put("nama", nama)
            if (tersimpan.child("foto").getValue(String::class.java) != foto) put("foto", foto)
        }
        if (perubahan.isNotEmpty()) profil.updateChildren(perubahan).tunggu()
        return StatusAkun.Masuk(nama, foto.ifBlank { null }, kode)
    }

    private suspend fun klaimKode(uid: String): String {
        val indeks = database.child("kodeTeman")
        repeat(5) {
            val kode = KodeTeman.buat()
            val hasil = indeks.child(kode).transaksi { nilai ->
                if (nilai.value != null) return@transaksi Transaction.abort()
                nilai.value = uid
                Transaction.success(nilai)
            }
            if (hasil.committed) return kode
        }
        throw GalatAkun("Kode teman belum tersedia. Coba lagi.")
    }

    private fun periksaKoneksi() {
        val koneksi = aplikasi.getSystemService(ConnectivityManager::class.java)
        if (koneksi.activeNetwork == null) throw GalatAkun("Tidak ada koneksi internet.")
    }

    private fun tampilkanGalat(error: Exception, pesanDefault: String) {
        Log.w(TAG, "Operasi akun: ${error.javaClass.simpleName}")
        val pesan = when (error) {
            is GalatAkun -> error.message
            is FirebaseNetworkException -> "Tidak dapat terhubung. Periksa koneksi internet."
            is NoCredentialException -> "Tidak ada akun Google yang tersedia."
            is GetCredentialException -> "Tidak dapat membuka login Google. Coba lagi."
            else -> pesanDefault
        }
        val sudahAutentikasi = try {
            auth.currentUser != null
        } catch (_: Exception) {
            false
        }
        _status.value = StatusAkun.Galat(pesan, sudahAutentikasi)
    }

    private class GalatAkun(override val message: String) : Exception(message)

    private data class HasilTransaksi(val committed: Boolean, val snapshot: DataSnapshot?)

    private suspend fun DatabaseReference.transaksi(ubah: (MutableData) -> Transaction.Result): HasilTransaksi =
        suspendCancellableCoroutine { lanjutan ->
            runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData) = ubah(currentData)

                override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
                    if (error == null) {
                        lanjutan.resume(HasilTransaksi(committed, snapshot))
                    } else {
                        val pesan = if (error.code == DatabaseError.PERMISSION_DENIED) {
                            "Database menolak akses profil."
                        } else {
                            "Profil gagal disimpan. Periksa koneksi atau coba lagi."
                        }
                        lanjutan.resumeWithException(GalatAkun(pesan))
                    }
                }
            }, false)
        }

    private suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjutan ->
        addOnCompleteListener { task ->
            when {
                task.isCanceled -> lanjutan.cancel()
                task.isSuccessful -> lanjutan.resume(task.result)
                else -> lanjutan.resumeWithException(task.exception ?: IllegalStateException())
            }
        }
    }

    companion object {
        private const val TAG = "AkunRepository"

        @Volatile private var instance: AkunRepository? = null

        fun getInstance(context: Context): AkunRepository = instance ?: synchronized(this) {
            instance ?: AkunRepository(context.applicationContext).also { instance = it }
        }
    }
}

