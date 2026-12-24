package com.example.still_wave_music_player.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PemilihPasanganVideoTest {
    private fun stream(itag: Int, tinggi: Int, format: String = "mp4", bitrate: Long = 100L) =
        KandidatStreamVideo("https://example.test/$itag", tinggi, itag, "video/$format", bitrate, true)

    private val klip = listOf(
        stream(313, 2160, "webm"), stream(271, 1440, "webm"),
        stream(137, 1080), stream(248, 1080, "webm"),
        stream(136, 720), stream(247, 720, "webm"),
        stream(135, 480), stream(244, 480, "webm"),
        stream(134, 360), stream(243, 360, "webm"),
        stream(133, 240), stream(242, 240, "webm"),
        stream(160, 144), stream(278, 144, "webm")
    )

    @Test
    fun bawaanMemilih134() = assertEquals(134, pilihVideoOnly(klip)?.itag)

    @Test
    fun batas720Memilih136() = assertEquals(136, pilihVideoOnly(klip, 720)?.itag)

    @Test
    fun batas1080Memilih137() = assertEquals(137, pilihVideoOnly(klip, 1080)?.itag)

    @Test
    fun batas144Memilih160() = assertEquals(160, pilihVideoOnly(klip, 144)?.itag)

    @Test
    fun batas100MemilihYangTerkecil() = assertEquals(160, pilihVideoOnly(klip, 100)?.itag)

    @Test
    fun abaikanStreamGabungan() {
        val gabungan = stream(18, 360, bitrate = 999).copy(hanyaVideo = false)
        assertEquals(134, pilihVideoOnly(listOf(gabungan) + klip)?.itag)
        assertNull(pilihVideoOnly(listOf(gabungan)))
    }

    @Test
    fun abaikanUrlKosongDanSpasi() {
        val kosong = stream(134, 360).copy(url = "")
        val spasi = stream(134, 360).copy(url = "  ")
        assertEquals(243, pilihVideoOnly(listOf(kosong, spasi, stream(243, 360, "webm")))?.itag)
    }

    @Test
    fun daftarKosongMenghasilkanNull() = assertNull(pilihVideoOnly(emptyList()))

    @Test
    fun pilihWebmJikaMp4TidakTersedia() =
        assertEquals(243, pilihVideoOnly(klip.filter { it.mime == "video/webm" })?.itag)

    @Test
    fun mp4DiutamakanWalaupunWebmLebihBesarBitratenya() =
        assertEquals(134, pilihVideoOnly(listOf(stream(243, 360, "webm", 999), stream(134, 360)))?.itag)

    @Test
    fun bitrateMemutuskanJikaTinggiDanFormatSama() {
        val kecil = stream(134, 360, bitrate = 100)
        val besar = stream(134, 360, bitrate = 200)
        assertEquals(besar, pilihVideoOnly(listOf(kecil, besar)))
    }

    @Test
    fun tinggiNolDanNegatifSamaSamaTerendah() {
        val nol = stream(1, 0, "webm", 999)
        val negatif = stream(2, -1)
        val dikenal = stream(160, 144)
        assertEquals(dikenal, pilihVideoOnly(listOf(nol, negatif, dikenal)))
        assertEquals(negatif, pilihVideoOnly(listOf(nol, negatif, dikenal), 0))
    }

    @Test
    fun videoBelumGagalMemakaiGabung() = assertEquals(Jalur.GABUNG, tentukanJalur(true, false))

    @Test
    fun videoSudahGagalMemakaiBiasa() = assertEquals(Jalur.BIASA, tentukanJalur(true, true))

    @Test
    fun bukanVideoBelumGagalMemakaiBiasa() = assertEquals(Jalur.BIASA, tentukanJalur(false, false))

    @Test
    fun bukanVideoSudahGagalMemakaiBiasa() = assertEquals(Jalur.BIASA, tentukanJalur(false, true))
}
