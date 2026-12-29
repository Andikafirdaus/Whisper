package com.example.whisper.data.local

import android.content.Context
import com.example.whisper.data.model.MoodConfig
import com.example.whisper.data.model.MoodData
import com.example.whisper.data.model.OnlinePlaylistSearchResult
import com.example.whisper.data.remote.MoodCategorySection
import com.example.whisper.data.remote.YouTubeMusicApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale

internal data class SampulSuasana(val besar: String?, val kecil: String?)

private const val TTL_MS = 24L * 60 * 60 * 1000

internal data class EntriSampulSuasana(
    val url: String?,
    val browseId: String?,
    val urlKedua: String?,
    val browseIdKedua: String?,
    val waktu: Long
) {
    val ids: List<String> get() = listOfNotNull(browseId?.takeIf { it.isNotBlank() }, browseIdKedua?.takeIf { it.isNotBlank() })
    val sampul: SampulSuasana get() = SampulSuasana(url?.takeIf { it.isNotBlank() }, urlKedua?.takeIf { it.isNotBlank() })

    fun masihValid(sekarang: Long): Boolean =
        waktu > 0 && sekarang - waktu in 0 until TTL_MS &&
            url != null && browseId != null && urlKedua != null && browseIdKedua != null &&
            (url.isEmpty() || browseId.isNotBlank()) &&
            (browseIdKedua.isEmpty() || (browseId.isNotBlank() && browseIdKedua != browseId)) &&
            (urlKedua.isEmpty() || browseIdKedua.isNotBlank())
}

internal fun pilihDuaSampul(
    mood: MoodConfig,
    sections: List<MoodCategorySection>,
    usedBrowseIds: Set<String>
): List<OnlinePlaylistSearchResult> {
    fun tersedia(playlist: OnlinePlaylistSearchResult): Boolean =
        playlist.browseId.isNotBlank() && playlist.browseId !in usedBrowseIds

    val pilihan = sections.flatMap { it.playlists }.filter(::tersedia)
    val prioritas = if (mood.id == "galau") {
        pilihan.firstOrNull { it.title.contains("galau", ignoreCase = true) }
            ?: mood.sectionPriority.firstNotNullOfOrNull { kata ->
                sections.firstOrNull { it.title.contains(kata, ignoreCase = true) }
                    ?.playlists?.firstOrNull(::tersedia)
            }
    } else null
    val pertama = prioritas ?: pilihan.firstOrNull() ?: return emptyList()
    val kedua = pilihan.firstOrNull { it.browseId != pertama.browseId }
    return listOfNotNull(pertama, kedua)
}

/** Sampul kategori resmi; urutan tetap menjaga dedup antarkartu Beranda dan Cari. */
internal object MoodCoverCache {
    private const val PREFS = "mood_cover_cache"
    private const val KEY_URL = "url_"
    private const val KEY_BID = "bid_"
    private const val KEY_URL_KEDUA = "url2_"
    private const val KEY_BID_KEDUA = "bid2_"
    private const val KEY_TS = "ts_"

    val moods = listOf("Sedih", "Galau", "Santai", "Semangat", "Fokus", "Romantis", "Pesta", "Tidur")
        .map(MoodData::getMoodByTitle)
    private val mutex = Mutex()
    private val memory = mutableMapOf<String, EntriSampulSuasana>()

    suspend fun loadAll(context: Context): Map<String, SampulSuasana> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val usedBrowseIds = mutableSetOf<String>()

            for (mood in moods) {
                val id = mood.id
                val entri = memory[id] ?: EntriSampulSuasana(
                    prefs.getString(KEY_URL + id, null), prefs.getString(KEY_BID + id, null),
                    prefs.getString(KEY_URL_KEDUA + id, null), prefs.getString(KEY_BID_KEDUA + id, null),
                    prefs.getLong(KEY_TS + id, 0L)
                )
                if (entri.masihValid(now) && entri.ids.none { it in usedBrowseIds }) {
                    memory[id] = entri
                    usedBrowseIds.addAll(entri.ids)
                } else {
                    memory.remove(id)
                }
            }

            val missing = moods.filterNot { memory.containsKey(it.id) }
            if (missing.isNotEmpty()) {
                val categories = YouTubeMusicApi.browseMoodCategories().getOrNull().orEmpty()
                val paramsByMood = missing.associateWith { mood ->
                    findMatchingParams(categories, MoodData.coverCategoryTitlesFor(mood))
                        ?: MoodData.coverFallbackParamsFor(mood)
                        ?: mood.fallbackParams
                }
                val contentByParams = coroutineScope {
                    paramsByMood.values.filterNotNull().distinct().map { params ->
                        async { params to YouTubeMusicApi.browseMoodCategory(params).getOrNull() }
                    }.awaitAll().toMap()
                }

                for ((mood, params) in paramsByMood) {
                    val sections = contentByParams[params] ?: continue
                    val pilihan = pilihDuaSampul(mood, sections, usedBrowseIds)
                    val pertama = pilihan.getOrNull(0)
                    val kedua = pilihan.getOrNull(1)
                    // String kosong menandai slot yang sudah diperiksa; null berarti key belum ada.
                    val entri = EntriSampulSuasana(
                        pertama?.thumbnailUrl.orEmpty(), pertama?.browseId.orEmpty(),
                        kedua?.thumbnailUrl.orEmpty(), kedua?.browseId.orEmpty(), System.currentTimeMillis()
                    )
                    usedBrowseIds.addAll(entri.ids)
                    memory[mood.id] = entri
                    prefs.edit()
                        .putString(KEY_URL + mood.id, entri.url)
                        .putString(KEY_BID + mood.id, entri.browseId)
                        .putString(KEY_URL_KEDUA + mood.id, entri.urlKedua)
                        .putString(KEY_BID_KEDUA + mood.id, entri.browseIdKedua)
                        .putLong(KEY_TS + mood.id, entri.waktu)
                        .apply()
                }
            }
            memory.mapValues { it.value.sampul }
        }
    }

    private fun findMatchingParams(
        categories: Map<String, String>,
        targets: List<String>
    ): String? {
        if (targets.isEmpty() || categories.isEmpty()) return null

        fun normalize(s: String): String =
            s.trim().lowercase(Locale.ROOT).trimEnd('!').trim()

        for (target in targets) {
            val n = normalize(target)
            if (n.isEmpty()) continue
            for ((title, params) in categories) {
                if (normalize(title) == n) return params
            }
            for ((title, params) in categories) {
                val ct = normalize(title)
                if (ct.contains(n) || n.contains(ct)) return params
            }
        }
        return null
    }
}