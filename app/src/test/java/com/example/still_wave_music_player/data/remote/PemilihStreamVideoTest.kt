package com.example.still_wave_music_player.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PemilihStreamVideoTest {
    private fun stream(tinggi: Int) = KandidatStreamVideo(
        url = "https://example.test/$tinggi",
        tinggi = tinggi,
        itag = tinggi,
        mime = "video/mp4",
        bitrate = 100_000L,
        hanyaVideo = false
    )

    @Test
    fun pilihTinggiTerbesarDalamBatasDefault() {
        val p360 = stream(360)
        assertEquals(p360, PemilihStreamVideo.pilih(listOf(stream(240), stream(720), p360)))
    }

    @Test
    fun pilihTinggiTerendahJikaSemuaMelebihiBatas() {
        val p480 = stream(480)
        assertEquals(p480, PemilihStreamVideo.pilih(listOf(stream(1080), p480, stream(720))))
    }

    @Test
    fun abaikanStreamTanpaAudio() {
        val gabungan = stream(240)
        assertEquals(gabungan, PemilihStreamVideo.pilih(listOf(stream(360).copy(hanyaVideo = true), gabungan)))
    }

    @Test
    fun utamakanMp4PadaTinggiSamaWalaupunBitrateLebihRendah() {
        val mp4 = stream(360)
        val webm = mp4.copy(itag = 43, mime = "video/webm", bitrate = 200_000L)
        assertEquals(mp4, PemilihStreamVideo.pilih(listOf(webm, mp4)))
    }

    @Test
    fun pilihBitrateTerbesarJikaTinggiDanPreferensiMimeSama() {
        val rendah = stream(360)
        val tinggi = rendah.copy(itag = 18, bitrate = 200_000L)
        assertEquals(tinggi, PemilihStreamVideo.pilih(listOf(rendah, tinggi)))
    }

    @Test
    fun abaikanUrlKosongDanSpasi() {
        val valid = stream(144)
        val kosong = stream(360).copy(url = "")
        val spasi = stream(240).copy(url = "  ")
        assertEquals(valid, PemilihStreamVideo.pilih(listOf(kosong, spasi, valid)))
        assertNull(PemilihStreamVideo.pilih(listOf(kosong, spasi)))
    }

    @Test
    fun daftarKosongMenghasilkanNull() {
        assertNull(PemilihStreamVideo.pilih(emptyList()))
    }

    @Test
    fun tinggiTidakDiketahuiDianggapPalingRendah() {
        val nol = stream(0)
        val negatif = stream(-1).copy(bitrate = 200_000L)
        val p144 = stream(144)
        assertEquals(p144, PemilihStreamVideo.pilih(listOf(nol, negatif, p144)))
        assertEquals(negatif, PemilihStreamVideo.pilih(listOf(nol, negatif, stream(720))))
    }

    @Test
    fun gunakanBatasTinggiYangDiminta() {
        val p720 = stream(720)
        assertEquals(p720, PemilihStreamVideo.pilih(listOf(stream(360), stream(1080), p720), tinggiMaks = 720))
    }
}
