package com.example.still_wave_music_player.ui.player

fun tampilkanVideo(itemVideo: Boolean, punyaTrackVideo: Boolean): Boolean =
    itemVideo && punyaTrackVideo

fun rasioVideo(lebar: Int, tinggi: Int): Float =
    if (lebar > 0 && tinggi > 0) lebar.toFloat() / tinggi else 16f / 9f
