package com.example.still_wave_music_player.data.remote

const val TINGGI_VIDEO_BAWAAN = 360

fun pilihVideoOnly(
    kandidat: List<KandidatStreamVideo>,
    tinggiMaks: Int = TINGGI_VIDEO_BAWAAN
): KandidatStreamVideo? = kandidat.asSequence()
    .filter { it.hanyaVideo && it.url.isNotBlank() }
    .minWithOrNull(
        compareBy<KandidatStreamVideo> { it.tinggi.coerceAtLeast(0) > tinggiMaks }
            .thenBy {
                val tinggi = it.tinggi.coerceAtLeast(0)
                if (tinggi <= tinggiMaks) -tinggi else tinggi
            }
            .thenByDescending { it.mime.contains("mp4", ignoreCase = true) }
            .thenByDescending { it.bitrate }
    )

enum class Jalur { BIASA, GABUNG }

fun tentukanJalur(adalahVideo: Boolean, sudahGagal: Boolean): Jalur =
    if (adalahVideo && !sudahGagal) Jalur.GABUNG else Jalur.BIASA
