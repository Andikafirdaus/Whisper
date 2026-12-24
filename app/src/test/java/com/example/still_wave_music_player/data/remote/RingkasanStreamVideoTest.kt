package com.example.still_wave_music_player.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class RingkasanStreamVideoTest {
    private fun stream(tinggi: Int, jenis: String = "gabungan", itag: Int = 18) = BarisStream(
        jenis = jenis,
        itag = itag,
        tinggi = tinggi,
        mime = "video/mp4",
        bitrate = 120_000L,
        metode = "PROGRESSIVE_HTTP"
    )

    @Test
    fun daftarKosongTetapMencatatJumlahAudio() {
        assertEquals(
            "VIDEO ringkas id=abc gabungan=0 hanyaVideo=0 audio=3 tinggiGabungan=[] tinggiHanyaVideo=[]",
            ringkasan("abc", emptyList(), jumlahAudio = 3)
        )
    }

    @Test
    fun tinggiUnikDanTerurutTanpaMengurangiJumlahKandidat() {
        val daftar = listOf(stream(360), stream(144), stream(360), stream(240))
        assertEquals(
            "VIDEO ringkas id=abc gabungan=4 hanyaVideo=0 audio=0 tinggiGabungan=[144,240,360] tinggiHanyaVideo=[]",
            ringkasan("abc", daftar, jumlahAudio = 0)
        )
    }

    @Test
    fun tinggiDanJumlahDipisahkanMenurutJenis() {
        val daftar = listOf(stream(1080, "hanyaVideo"), stream(360), stream(720, "hanyaVideo"), stream(720))
        assertEquals(
            "VIDEO ringkas id=abc gabungan=2 hanyaVideo=2 audio=1 tinggiGabungan=[360,720] tinggiHanyaVideo=[720,1080]",
            ringkasan("abc", daftar, jumlahAudio = 1)
        )
    }

    @Test
    fun detailDibatasiDanMempertahankanUrutanMasukan() {
        val daftar = listOf(stream(360), stream(720, "hanyaVideo", itag = 136), stream(240))
        assertEquals(
            listOf(
                "VIDEO kandidat id=abc jenis=gabungan itag=18 tinggi=360 mime=video/mp4 bitrate=120000 metode=PROGRESSIVE_HTTP",
                "VIDEO kandidat id=abc jenis=hanyaVideo itag=136 tinggi=720 mime=video/mp4 bitrate=120000 metode=PROGRESSIVE_HTTP"
            ),
            barisDetail("abc", daftar, maks = 2)
        )
        assertEquals(emptyList<String>(), barisDetail("abc", daftar, maks = 0))
        assertEquals(30, barisDetail("abc", List(31) { stream(360) }).size)
    }

    @Test
    fun tinggiTidakDiketahuiTetapDicatat() {
        val daftar = listOf(stream(360), stream(0), stream(0), stream(-1, "hanyaVideo"))
        assertEquals(
            "VIDEO ringkas id=abc gabungan=3 hanyaVideo=1 audio=0 tinggiGabungan=[0,360] tinggiHanyaVideo=[-1]",
            ringkasan("abc", daftar, jumlahAudio = 0)
        )
    }
}
