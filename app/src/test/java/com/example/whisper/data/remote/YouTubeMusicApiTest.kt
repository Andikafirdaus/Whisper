package com.example.whisper.data.remote

import com.example.whisper.data.model.JenisLagu
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeMusicApiTest {
    private val queries = listOf("bmth_na", "joji_run", "coldplay_live", "coldplay_artist")

    private fun fixture(name: String): String =
        checkNotNull(javaClass.getResourceAsStream("/yt/$name.json")).bufferedReader().use { it.readText() }

    @Test
    fun filterLaguHanyaBerisiVersiLagu() {
        for (query in queries) {
            val songs = YouTubeMusicApi.parseSongSearch(fixture("$query-songs"))
            assertEquals(query, 20, songs.size)
            assertTrue(query, songs.all { it.jenis == JenisLagu.LAGU })
        }
    }

    @Test
    fun tabSemuaMemisahkanLaguDanMelewatiKartuVideo() {
        for (query in queries) {
            val result = YouTubeMusicApi.parseSearchAllFromResponse(fixture("$query-all"))
            assertTrue(query, result.songs.isNotEmpty())
            assertTrue(query, result.songs.all { it.jenis == JenisLagu.LAGU })
            assertTrue(query, checkNotNull(result.topResult).song?.jenis != JenisLagu.VIDEO)
        }
        val joji = YouTubeMusicApi.parseSearchAllFromResponse(fixture("joji_run-all"), "joji run")
        assertEquals("LUQixkQB3sU", joji.topResult?.song?.videoId)
    }

    @Test
    fun tabSemuaMemuatVideoTerpisahDariLagu() {
        val hasil = YouTubeMusicApi.parseSearchAllFromResponse(fixture("joji_run-all"))
        assertTrue(hasil.videos.any { it.videoId == "K09_5IsgGe8" })
        assertTrue(hasil.videos.all { it.jenis == JenisLagu.VIDEO })
        assertTrue(hasil.songs.none { it.videoId == "K09_5IsgGe8" })
    }

    @Test
    fun lencanaLiveMengikutiMetadataVideo() {
        val videos = YouTubeMusicApi.parseSongSearch(fixture("bmth_na-videos"), video = true)
        assertTrue(videos.any { it.sedangLive })
        assertTrue(videos.any { !it.sedangLive })
    }

    @Test
    fun filterVideoMemuatOmvUgcKonserDanOfficialSourceMusic() {
        for (query in queries) {
            val videos = YouTubeMusicApi.parseSongSearch(fixture("$query-videos"), video = true)
            assertEquals(query, 20, videos.size)
            assertTrue(query, videos.all { it.jenis == JenisLagu.VIDEO })
        }
        val live = YouTubeMusicApi.parseSongSearch(fixture("coldplay_live-videos"), video = true)
        assertTrue(live.map { it.videoId }.containsAll(listOf("SSJCE5-eb4o", "Fpn1imb9qZg")))
        val coldplay = YouTubeMusicApi.parseSongSearch(fixture("coldplay_artist-videos"), video = true)
        assertTrue(coldplay.any { it.videoId == "nm5CiwNluKI" })
    }

    @Test
    fun cadanganTanpaFilterTetapMenolakVersiVideo() {
        val songs = YouTubeMusicApi.parseSongSearch(fixture("joji_run-all"))
        assertTrue(songs.any { it.videoId == "LUQixkQB3sU" })
        assertTrue(songs.none { it.jenis == JenisLagu.VIDEO || it.videoId == "K09_5IsgGe8" })
    }

    @Test
    fun tanpaPenandaTetapTampilSebagaiTakDiketahui() {
        val root = JSONObject(fixture("joji_run-songs"))
        fun removeTypes(value: Any?) {
            when (value) {
                is JSONObject -> {
                    value.remove("musicVideoType")
                    value.keys().forEach { removeTypes(value.opt(it)) }
                }
                is JSONArray -> (0 until value.length()).forEach { removeTypes(value.opt(it)) }
            }
        }
        removeTypes(root)
        val songs = YouTubeMusicApi.parseSongSearch(root.toString())
        val run = songs.single { it.videoId == "LUQixkQB3sU" }
        assertEquals(JenisLagu.TAK_DIKETAHUI, run.jenis)
        assertTrue(YouTubeMusicApi.parseSearchAllFromResponse(root.toString()).songs.none { it.videoId == run.videoId })
    }
}
