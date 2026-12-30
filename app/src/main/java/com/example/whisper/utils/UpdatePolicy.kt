package com.example.whisper.utils

import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.net.URI
import java.net.URISyntaxException

data class UpdateData(
    val versionCode: Long,
    val versionName: String,
    val minVersionCode: Long,
    val url: String,
    val apkUrl: String?,
    val sha256: String?,
    val catatan: String
)

enum class KeputusanUpdate { Tidak, Opsional, Paksa }

internal sealed interface HasilCekUpdate {
    data class Berhasil(val data: UpdateData, val keputusan: KeputusanUpdate) : HasilCekUpdate
    data object Gagal : HasilCekUpdate
}

internal fun pesanCekManual(hasil: HasilCekUpdate): String? = when (hasil) {
    HasilCekUpdate.Gagal -> "Gagal memeriksa pembaruan. Periksa koneksi internet."
    is HasilCekUpdate.Berhasil -> when (hasil.keputusan) {
        KeputusanUpdate.Tidak -> "Aplikasi sudah versi terbaru."
        KeputusanUpdate.Opsional, KeputusanUpdate.Paksa -> null
    }
}

internal fun bolehMulaiCekUpdate(
    manual: Boolean,
    sedangMemeriksa: Boolean,
    updateBerjalan: Boolean,
    mulaiTerakhir: Long?,
    sekarang: Long
): Boolean = !sedangMemeriksa && !updateBerjalan &&
    (manual || mulaiTerakhir == null || sekarang - mulaiTerakhir >= 30_000L)

internal fun tampilkanHasilUpdate(hasil: HasilCekUpdate.Berhasil, ditolakSesi: Long?, manual: Boolean): Boolean =
    tampilkanUpdate(hasil.keputusan, hasil.data.versionCode, if (manual) null else ditolakSesi)

private const val REPO_PATH = "/Andikafirdaus/Whisper/"
private val sha256Pattern = Regex("[0-9a-fA-F]{64}")

private fun urlValid(url: String, path: String): Boolean {
    if (!url.startsWith("https://github.com$path")) return false
    return try {
        val uri = URI(url)
        val decodedPath = uri.path ?: return false
        uri.rawAuthority == "github.com" && decodedPath.startsWith(path) &&
            decodedPath.split('/').none { it == "." || it == ".." } && '\\' !in decodedPath
    } catch (_: URISyntaxException) {
        false
    }
}

fun urlUpdateValid(url: String) = urlValid(url, REPO_PATH)

fun apkUrlValid(url: String) = urlValid(url, "${REPO_PATH}releases/download/")

// Android's JSONTokener accepts comments, single quotes, and other non-JSON syntax.
private val jsonToken = Regex("""[ \t\r\n]*+((?:"(?:[^"\\\x00-\x1F]|\\(?:["\\/bfnrt]|u[0-9a-fA-F]{4}))*+")|-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?|true|false|null|[{}\[\]:,])""")

private fun strictJsonObject(text: String): Boolean {
    var index = 0
    fun next(): String? {
        val token = jsonToken.matchAt(text, index) ?: return null
        index = token.range.last + 1
        return token.groupValues[1]
    }
    fun value(token: String?, depth: Int): Boolean {
        if (depth > 64 || token == null) return false
        if (token != "{" && token != "[") return token !in listOf("}", "]", ":", ",")
        val obj = token == "{"
        val close = if (obj) "}" else "]"
        var item = next()
        if (item == close) return true
        while (true) {
            if (obj) {
                if (item?.startsWith('"') != true || next() != ":") return false
                item = next()
            }
            if (!value(item, depth + 1)) return false
            when (next()) {
                close -> return true
                "," -> item = next()
                else -> return false
            }
        }
    }
    return next() == "{" && value("{", 0) && text.substring(index).all { it in " \t\r\n" }
}

fun parseUpdate(text: String): UpdateData? {
    if (!strictJsonObject(text)) return null
    return try {
        val tokener = JSONTokener(text)
        val json = tokener.nextValue() as? JSONObject ?: return null
        if (tokener.nextClean() != '\u0000') return null
        val versionCode = json.integer("versionCode")?.takeIf { it > 0 } ?: return null
        val versionName = (json.opt("versionName") as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: return null
        val minVersionCode = if (json.has("minVersionCode")) {
            json.integer("minVersionCode")?.takeIf { it >= 0 } ?: return null
        } else 0L
        val url = (json.opt("url") as? String)?.takeIf(::urlUpdateValid) ?: return null
        UpdateData(
            versionCode, versionName, minVersionCode, url,
            (json.opt("apkUrl") as? String)?.takeIf(::apkUrlValid),
            (json.opt("sha256") as? String)?.takeIf(sha256Pattern::matches),
            (json.opt("catatan") as? String).orEmpty().take(300)
        )
    } catch (_: JSONException) {
        null
    }
}

private fun JSONObject.integer(key: String): Long? = when (val value = opt(key)) {
    is Int -> value.toLong()
    is Long -> value
    else -> null
}

fun keputusanUpdate(versiTerpasang: Long, data: UpdateData): KeputusanUpdate = when {
    versiTerpasang < data.minVersionCode -> KeputusanUpdate.Paksa
    versiTerpasang < data.versionCode -> KeputusanUpdate.Opsional
    else -> KeputusanUpdate.Tidak
}

fun tampilkanUpdate(keputusan: KeputusanUpdate, versionCode: Long, ditolak: Long?) =
    keputusan == KeputusanUpdate.Paksa || (keputusan == KeputusanUpdate.Opsional && versionCode != ditolak)

fun persenUnduh(byteSudah: Long, byteTotal: Long): Int? =
    if (byteTotal <= 0) null else (byteSudah.coerceIn(0, byteTotal).toDouble() * 100 / byteTotal).toInt()

fun cocokSha256(hitung: String, harapan: String?): Boolean =
    harapan.isNullOrEmpty() || hitung.equals(harapan, ignoreCase = true)

fun arsipValid(
    namaPaketArsip: String?, versionCodeArsip: Long?, namaPaketAplikasi: String, versionCodeMinimum: Long
): Boolean = namaPaketArsip == namaPaketAplikasi && versionCodeArsip != null && versionCodeArsip >= versionCodeMinimum

