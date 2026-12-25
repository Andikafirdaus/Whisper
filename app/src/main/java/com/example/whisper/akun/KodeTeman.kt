package com.example.whisper.akun

import kotlin.random.Random

/**
 * Utilitas murni untuk kode teman 8 karakter dan normalisasi input.
 */
object KodeTeman {
    const val PANJANG = 8
    const val ALFABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    private val himpunanKarakter = ALFABET.toSet()

    fun buat(random: Random = Random.Default): String = buildString(PANJANG) {
        repeat(PANJANG) {
            append(ALFABET[random.nextInt(ALFABET.length)])
        }
    }

    fun normalisasi(input: String): String = buildString(input.length) {
        for (karakter in input) {
            if (!karakter.isWhitespace() && karakter != '-') {
                append(karakter.uppercaseChar())
            }
        }
    }

    fun adalahValid(kode: String): Boolean =
        kode.length == PANJANG && kode.all { it in himpunanKarakter }
}
