package com.example.still_wave_music_player.data.remote

val DAFTAR_TINGGI_VIDEO = listOf(144, 240, 360, 480, 720, 1080)

fun normalisasiTinggiVideo(nilai: Int?): Int =
    nilai?.takeIf { it in DAFTAR_TINGGI_VIDEO } ?: TINGGI_VIDEO_BAWAAN

fun labelKualitas(tinggi: Int): String = "${tinggi}p"

fun labelKualitasAktual(dipilih: Int, aktual: Int): String =
    if (aktual > 0 && aktual != dipilih) {
        "${labelKualitas(dipilih)} (klip: ${labelKualitas(aktual)})"
    } else {
        labelKualitas(dipilih)
    }
