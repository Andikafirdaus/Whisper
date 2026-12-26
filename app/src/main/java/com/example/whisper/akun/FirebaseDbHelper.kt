package com.example.whisper.akun

import com.example.whisper.together.TogetherPreferences
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Logger
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal data class HasilTransaksi(val committed: Boolean, val snapshot: DataSnapshot?)

internal class GalatDatabase(override val message: String) : Exception(message)

internal val databaseAkun by lazy {
    FirebaseDatabase.getInstance(TogetherPreferences.DEFAULT_SERVER_URL).apply {
        setLogLevel(Logger.Level.NONE)
    }.reference
}

internal suspend fun DatabaseReference.transaksi(
    pesanIzinDitolak: String = "Database menolak akses. Coba lagi nanti.",
    pesanGagal: String = "Operasi database gagal. Periksa koneksi atau coba lagi.",
    bungkusGalat: (String) -> Exception = ::GalatDatabase,
    ubah: (MutableData) -> Transaction.Result
): HasilTransaksi = suspendCancellableCoroutine { lanjutan ->
    runTransaction(object : Transaction.Handler {
        override fun doTransaction(currentData: MutableData) = ubah(currentData)

        override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
            if (error == null) {
                lanjutan.resume(HasilTransaksi(committed, snapshot))
            } else {
                val pesan = if (error.code == DatabaseError.PERMISSION_DENIED) {
                    pesanIzinDitolak
                } else {
                    pesanGagal
                }
                lanjutan.resumeWithException(bungkusGalat(pesan))
            }
        }
    }, false)
}

internal suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjutan ->
    addOnCompleteListener { task ->
        when {
            task.isCanceled -> lanjutan.cancel()
            task.isSuccessful -> lanjutan.resume(task.result)
            else -> lanjutan.resumeWithException(task.exception ?: IllegalStateException())
        }
    }
}
