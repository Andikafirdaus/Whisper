package com.example.still_wave_music_player.data.remote

data class BarisStream(
    val jenis: String,
    val itag: Int,
    val tinggi: Int,
    val mime: String,
    val bitrate: Long,
    val metode: String
)

fun ringkasan(videoId: String, baris: List<BarisStream>, jumlahAudio: Int): String {
    val gabungan = baris.filter { it.jenis == "gabungan" }
    val hanyaVideo = baris.filter { it.jenis == "hanyaVideo" }

    fun tinggiUnik(daftar: List<BarisStream>): String = daftar.map { it.tinggi }
        .distinct()
        .sorted()
        .joinToString(separator = ",", prefix = "[", postfix = "]")

    return "VIDEO ringkas id=$videoId gabungan=${gabungan.size} hanyaVideo=${hanyaVideo.size} " +
            "audio=$jumlahAudio tinggiGabungan=${tinggiUnik(gabungan)} tinggiHanyaVideo=${tinggiUnik(hanyaVideo)}"
}

fun barisDetail(videoId: String, baris: List<BarisStream>, maks: Int = 30): List<String> =
    baris.take(maks.coerceAtLeast(0)).map {
        "VIDEO kandidat id=$videoId jenis=${it.jenis} itag=${it.itag} tinggi=${it.tinggi} " +
                "mime=${it.mime} bitrate=${it.bitrate} metode=${it.metode}"
    }
