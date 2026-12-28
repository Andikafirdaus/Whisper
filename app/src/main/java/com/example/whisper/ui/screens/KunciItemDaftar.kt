package com.example.whisper.ui.screens

internal fun <T> kunciItemDaftar(prefix: String, daftar: List<T>, identitas: (T) -> String): List<String> {
    val jumlah = mutableMapOf<String, Int>()
    return daftar.map { item ->
        val id = identitas(item)
        val kemunculan = jumlah.getOrDefault(id, 0)
        jumlah[id] = kemunculan + 1
        "$prefix:$kemunculan:$id"
    }
}
