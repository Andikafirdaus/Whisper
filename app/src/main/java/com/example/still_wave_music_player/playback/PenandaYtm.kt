package com.example.still_wave_music_player.playback

import java.net.URI
import java.net.URISyntaxException

internal object PenandaYtm {
    fun bangunUri(videoId: String, asli: Boolean, video: Boolean): String =
        "ytm://$videoId" + when {
            asli && video -> "?asli=1&video=1"
            asli -> "?asli=1"
            video -> "?video=1"
            else -> ""
        }

    fun pakaiAsli(uri: String?): Boolean = punyaPenanda(uri, "asli")

    fun adalahVideo(uri: String?): Boolean = punyaPenanda(uri, "video")

    private fun punyaPenanda(uri: String?, nama: String): Boolean {
        if (uri == null || !uri.startsWith("ytm://")) return false
        val parsed = try {
            URI(uri)
        } catch (_: URISyntaxException) {
            return false
        }
        if (parsed.rawAuthority.isNullOrEmpty()) return false
        val parameter = parsed.rawQuery?.split('&') ?: return false
        val nilai = parameter.firstOrNull { it.substringBefore('=') == nama }
            ?.substringAfter('=', "")
        // Android Uri juga menerima nilai 1 yang di-percent-encode.
        return nilai == "1" || nilai == "%31"
    }
}
