package com.example.whisper.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JelajahMusikParserTest {
    @Test fun tanggaMembacaRendererLaguDanMengabaikanItemTakLengkap() {
        val json = """{"contents":[{"musicShelfRenderer":{"contents":[
          {"musicResponsiveListItemRenderer":{"playlistItemData":{"videoId":"abcdefghijk"},
            "navigationEndpoint":{"watchEndpoint":{"videoId":"abcdefghijk","watchEndpointMusicSupportedConfigs":{
              "watchEndpointMusicConfig":{"musicVideoType":"MUSIC_VIDEO_TYPE_ATV"}}}},"flexColumns":[
            {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Judul tes"}]}}},
            {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Artis tes"},{"text":" • "},{"text":"3:42"}]}}}
          ]}},
          {"musicResponsiveListItemRenderer":{"playlistItemData":{"videoId":"12345678901"}}}
        ]}}]}"""
        val lagu = YouTubeMusicApi.uraiTanggaLagu(json).single()
        assertEquals("abcdefghijk", lagu.videoId)
        assertEquals("Judul tes", lagu.title)
        assertEquals("Artis tes", lagu.artist)
        assertEquals(222_000L, lagu.durationMs)
    }

    @Test fun rilisMembacaRendererAlbumDanMengabaikanPlaylist() {
        val json = """{"contents":[{"musicCarouselShelfRenderer":{"contents":[
          {"musicTwoRowItemRenderer":{
            "title":{"runs":[{"text":"Rilis tes"}]},
            "subtitle":{"runs":[{"text":"Single"},{"text":" • "},{"text":"Artis tes"},{"text":" • "},{"text":"2026"}]},
            "navigationEndpoint":{"browseEndpoint":{"browseId":"MPRE123"}}
          }},
          {"musicTwoRowItemRenderer":{"title":{"runs":[{"text":"Playlist tes"}]},
            "navigationEndpoint":{"browseEndpoint":{"browseId":"VL123"}}}}
        ]}}]}"""
        val album = YouTubeMusicApi.uraiRilisBaru(json).single()
        assertEquals("MPRE123", album.browseId)
        assertEquals("Rilis tes", album.title)
        assertEquals("Artis tes", album.artist)
        assertEquals("2026", album.year)
    }

    @Test fun kosongAtauJsonRusakTidakMenghasilkanItem() {
        for (json in listOf("{}", "{", """{"contents":[]}""")) {
            assertTrue(YouTubeMusicApi.uraiTanggaLagu(json).isEmpty())
            assertTrue(YouTubeMusicApi.uraiRilisBaru(json).isEmpty())
        }
    }
}
