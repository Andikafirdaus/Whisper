package com.example.whisper.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whisper.data.local.AppDatabase
import com.example.whisper.data.model.MoodConfig
import com.example.whisper.data.model.MoodData
import com.example.whisper.data.model.OnlinePlaylistSearchResult
import com.example.whisper.data.remote.MoodCategorySection
import com.example.whisper.data.remote.YouTubeMusicApi
import com.example.whisper.data.repository.FavoritesRepository
import com.example.whisper.data.repository.HistoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class MoodSectionUiState(
    val title: String,
    val playlists: List<OnlinePlaylistSearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val isError: Boolean = false
)

data class MoodUiState(
    val mood: MoodConfig,
    val forYouSection: MoodSectionUiState? = null,
    val sections: List<MoodSectionUiState> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false
)

private const val MAX_PLAYLISTS_PER_SECTION = 12
internal const val COMMUNITY_SECTION_TITLE = "Dari komunitas"

internal fun urutkanBagianMood(
    resmi: List<MoodSectionUiState>,
    komunitas: List<OnlinePlaylistSearchResult>
): List<MoodSectionUiState> {
    val idResmi = resmi.flatMap { it.playlists }.mapTo(hashSetOf()) { it.browseId }
    val pilihan = komunitas.asSequence()
        .filterNot { it.browseId in idResmi || isForeignRegion(it.title) }
        .distinctBy { it.browseId }
        .take(MAX_PLAYLISTS_PER_SECTION)
        .toList()
    return if (pilihan.isEmpty()) resmi else resmi + MoodSectionUiState(COMMUNITY_SECTION_TITLE, pilihan)
}

private fun isForeignRegion(text: String): Boolean {
    if (text.isBlank()) return false
    val lower = text.lowercase(Locale.ROOT)
    return MoodData.foreignRegionKeywords.any { lower.contains(it) }
}

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val historyRepo = HistoryRepository(db.playHistoryDao())
    private val favoritesRepo = FavoritesRepository(db.favoriteSongDao())

    private val _uiState = MutableStateFlow<MoodUiState?>(null)
    val uiState: StateFlow<MoodUiState?> = _uiState.asStateFlow()

    companion object {
        private val memoryCache = ConcurrentHashMap<String, MoodUiState>()

        // Matikan bagian "Untukmu" untuk sementara. Set true untuk mengaktifkan kembali.
        private const val SHOW_FOR_YOU = false
    }

    private var loadJob: Job? = null

    fun loadMood(moodTitle: String, forceRefresh: Boolean = false) {
        loadJob?.cancel()
        val moodConfig = MoodData.getMoodByTitle(moodTitle)
        if (forceRefresh) memoryCache.remove(moodConfig.title)
        memoryCache[moodConfig.title]?.let {
            _uiState.value = it
            return
        }

        _uiState.value = MoodUiState(mood = moodConfig)
        loadJob = viewModelScope.launch {
            val official = async { loadOfficialSections(moodConfig) }
            val community = async { YouTubeMusicApi.searchPlaylists(moodConfig.title) }
            val officialResult = official.await()
            val officialSections = officialResult.getOrNull().orEmpty()
            if (officialSections.isNotEmpty()) {
                _uiState.value = MoodUiState(mood = moodConfig, sections = officialSections, isLoading = false)
            }

            val communityResult = community.await()
            val sections = urutkanBagianMood(officialSections, communityResult.getOrNull().orEmpty())
            val finalState = MoodUiState(
                mood = moodConfig,
                forYouSection = if (SHOW_FOR_YOU) buildForYouSection(moodConfig) else null,
                sections = sections,
                isLoading = false,
                isError = sections.isEmpty() && officialResult.isFailure && communityResult.isFailure
            )
            _uiState.value = finalState
            if (sections.isNotEmpty() || (officialResult.isSuccess && communityResult.isSuccess)) {
                memoryCache[moodConfig.title] = finalState
            }
        }
    }

    private suspend fun loadOfficialSections(mood: MoodConfig): Result<List<MoodSectionUiState>> {
        val categories = YouTubeMusicApi.browseMoodCategories()
        val params = findMatchingParams(categories.getOrNull().orEmpty(), mood.categoryTitles)
            ?: mood.fallbackParams
            ?: return categories.map { emptyList() }
        return YouTubeMusicApi.browseMoodCategory(params).map { processOfficialSections(it, mood) }
    }

    /**
     * Mencocokkan judul kategori resmi dengan target dari MoodData.
     * Normalisasi: trim, lowercase, buang "!" di akhir.
     */
    private fun findMatchingParams(
        categories: Map<String, String>,
        targets: List<String>
    ): String? {
        if (targets.isEmpty() || categories.isEmpty()) return null

        fun normalize(s: String): String =
            s.trim().lowercase(Locale.ROOT).trimEnd('!').trim()

        for (target in targets) {
            val normTarget = normalize(target)
            if (normTarget.isEmpty()) continue

            for ((title, params) in categories) {
                if (normalize(title) == normTarget) return params
            }
            for ((title, params) in categories) {
                val n = normalize(title)
                if (n.contains(normTarget) || normTarget.contains(n)) return params
            }
        }
        return null
    }

    /**
     * Memproses hasil kategori resmi menjadi MoodSectionUiState:
     * - buang bagian yang kosong
     * - buang playlist dengan judul regional asing
     * - buang duplikat browseId antarbagian
     * - batasi 12 playlist per bagian
     * - terapkan prioritas urutan bagian jika ada (mis. Galau)
     */
    private fun processOfficialSections(
        raw: List<MoodCategorySection>,
        moodConfig: MoodConfig
    ): List<MoodSectionUiState> {
        val seenBrowseIds = mutableSetOf<String>()
        val result = mutableListOf<MoodSectionUiState>()

        for (section in raw) {
            if (isForeignRegion(section.title)) continue

            val filteredPlaylists = mutableListOf<OnlinePlaylistSearchResult>()
            for (p in section.playlists) {
                if (isForeignRegion(p.title)) continue
                if (!seenBrowseIds.add(p.browseId)) continue
                filteredPlaylists.add(p)
                if (filteredPlaylists.size >= MAX_PLAYLISTS_PER_SECTION) break
            }

            if (filteredPlaylists.isNotEmpty()) {
                result.add(
                    MoodSectionUiState(
                        title = section.title,
                        playlists = filteredPlaylists,
                        isLoading = false,
                        isError = false
                    )
                )
            }
        }

        if (moodConfig.sectionPriority.isNotEmpty()) {
            val priority = moodConfig.sectionPriority
            result.sortBy { sec ->
                val lower = sec.title.lowercase(Locale.ROOT)
                val idx = priority.indexOfFirst { lower.contains(it) }
                if (idx >= 0) idx else Int.MAX_VALUE
            }
        }

        return result
    }

    /**
     * Bagian "Untukmu" lama; dipertahankan untuk diaktifkan kembali nanti lewat SHOW_FOR_YOU.
     */
    private suspend fun buildForYouSection(moodConfig: MoodConfig): MoodSectionUiState? {
        val keywords = getForYouKeywords(moodConfig.title) ?: return null
        return try {
            val res = YouTubeMusicApi.searchPlaylists(keywords)
            res.fold(
                onSuccess = { list ->
                    val filtered = list
                        .filterNot { isForeignRegion(it.title) }
                        .distinctBy { it.browseId }
                    if (filtered.isEmpty()) null else MoodSectionUiState(
                        title = "Untukmu",
                        playlists = filtered,
                        isLoading = false,
                        isError = false
                    )
                },
                onFailure = { null }
            )
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun getForYouKeywords(moodTitle: String): String? {
        return try {
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000L)
            val history = historyRepo.getSince(thirtyDaysAgo)
            val favs = favoritesRepo.getAll().firstOrNull() ?: emptyList()

            val artistCounts = mutableMapOf<String, Int>()
            history.forEach {
                val a = it.artist.trim()
                if (a.isNotBlank() && !a.equals("artis tidak diketahui", ignoreCase = true)) {
                    artistCounts[a] = (artistCounts[a] ?: 0) + 1
                }
            }
            favs.forEach {
                val a = it.artist.trim()
                if (a.isNotBlank() && !a.equals("artis tidak diketahui", ignoreCase = true)) {
                    artistCounts[a] = (artistCounts[a] ?: 0) + 2
                }
            }

            val topArtists = artistCounts.entries
                .sortedByDescending { it.value }
                .take(3)
                .map { it.key }

            if (topArtists.isNotEmpty()) {
                val artistsStr = topArtists.joinToString(" ")
                "$artistsStr $moodTitle"
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}