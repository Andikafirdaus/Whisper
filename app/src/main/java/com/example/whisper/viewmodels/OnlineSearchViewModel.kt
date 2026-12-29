package com.example.whisper.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.ArtistSearchResult
import com.example.whisper.data.model.SearchAllResult
import com.example.whisper.data.model.Song
import com.example.whisper.data.model.TopResultType
import com.example.whisper.data.remote.YouTubeMusicApi
import com.example.whisper.data.repository.SearchHistoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Kategori pencarian online YouTube Music.
 */
enum class OnlineSearchCategory(val label: String) {
    SEMUA("Semua"),
    LAGU("Lagu"),
    VIDEO("Video"),
    ARTIS("Artis"),
    ALBUM("Album")
}

/**
 * Status UI untuk pencarian online YouTube Music.
 */
sealed interface OnlineSearchUiState {
    data object Kosong : OnlineSearchUiState
    data object Memuat : OnlineSearchUiState
    data class BerisiSemua(val hasil: SearchAllResult) : OnlineSearchUiState
    data class Berisi(val daftar: List<Song>) : OnlineSearchUiState
    data class BerisiVideo(val daftar: List<Song>) : OnlineSearchUiState
    data class BerisiArtis(val daftar: List<ArtistSearchResult>) : OnlineSearchUiState
    data class BerisiAlbum(val daftar: List<AlbumSearchResult>) : OnlineSearchUiState
    data object TidakAda : OnlineSearchUiState
    data class Galat(val pesan: String) : OnlineSearchUiState
}

/**
 * ViewModel untuk menangani pencarian lagu, artis, dan album online serta riwayat dan saran pencarian.
 */
class OnlineSearchViewModel(application: Application) : AndroidViewModel(application) {

    internal data class SaranEntitas(
        val artis: ArtistSearchResult? = null,
        val lagu: List<Song> = emptyList(),
        val album: AlbumSearchResult? = null
    )

    private val _saranEntitas = MutableStateFlow(SaranEntitas())
    internal val saranEntitas = _saranEntitas.asStateFlow()

    private val historyRepo = SearchHistoryRepository.getInstance(application)
    val searchHistory: StateFlow<List<String>> = historyRepo.history

    private val _uiState = MutableStateFlow<OnlineSearchUiState>(OnlineSearchUiState.Kosong)
    val uiState: StateFlow<OnlineSearchUiState> = _uiState.asStateFlow()

    private val _selectedCategory = MutableStateFlow(OnlineSearchCategory.SEMUA)
    val selectedCategory: StateFlow<OnlineSearchCategory> = _selectedCategory.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val _isSuggestionsLoading = MutableStateFlow(false)
    val isSuggestionsLoading: StateFlow<Boolean> = _isSuggestionsLoading.asStateFlow()

    private var currentQuery: String = ""
    private var searchJob: Job? = null
    private var suggestionJob: Job? = null

    /**
     * Mengubah kategori pencarian online (Semua, Lagu, Artis, Album).
     */
    fun setCategory(category: OnlineSearchCategory) {
        if (_selectedCategory.value == category) return
        _selectedCategory.value = category

        val trimmed = currentQuery.trim()
        if (trimmed.isNotEmpty()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                jalankanPencarian(trimmed)
            }
        }
    }

    /**
     * Dipanggil saat pengguna sedang mengetik kueri pencarian.
     * Mengambil saran pencarian otomatis dengan debounce ~300 ms dan membatalkan permintaan sebelumnya.
     */
    fun onTypingChanged(query: String) {
        suggestionJob?.cancel()
        val trimmed = query.trim()
        _isSuggestionsLoading.value = trimmed.isNotEmpty()
        if (trimmed.isEmpty()) {
            _suggestions.value = emptyList()
            _saranEntitas.value = SaranEntitas()
            return
        }
        if (trimmed.length < 2) _saranEntitas.value = SaranEntitas()

        suggestionJob = viewModelScope.launch {
            delay(300)
            coroutineScope {
                launch {
                    val result = YouTubeMusicApi.getSearchSuggestions(trimmed)
                    ensureActive()
                    result.getOrNull()?.let { _suggestions.value = it }
                }
                if (trimmed.length >= 2) launch {
                    val hasil = YouTubeMusicApi.searchAll(trimmed).getOrNull()
                    ensureActive()
                    val artisTeratas = hasil?.topResult?.takeIf { it.type == TopResultType.ARTIS }?.artist
                    _saranEntitas.value = SaranEntitas(
                        artisTeratas ?: hasil?.artists?.firstOrNull(),
                        hasil?.songs.orEmpty().take(2),
                        hasil?.albums?.firstOrNull()
                    )
                }
            }
            _isSuggestionsLoading.value = false
        }
    }

    /**
     * Kompatibilitas dengan pemanggil lama jika ada.
     */
    fun onQueryChanged(query: String) {
        onTypingChanged(query)
    }

    /**
     * Menjalankan pencarian langsung untuk kueri tertentu.
     * Menyimpan kueri ke riwayat lokal dan memuat hasil pencarian.
     */
    fun executeSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        suggestionJob?.cancel()
        _suggestions.value = emptyList()
        _saranEntitas.value = SaranEntitas()
        _isSuggestionsLoading.value = false

        currentQuery = trimmed
        historyRepo.addSearch(trimmed)

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            jalankanPencarian(trimmed)
        }
    }

    /**
     * Menghapus satu item dari riwayat pencarian.
     */
    fun deleteHistory(query: String) {
        historyRepo.removeSearch(query)
    }

    /**
     * Menghapus semua riwayat pencarian.
     */
    fun clearAllHistory() {
        historyRepo.clearAll()
    }

    /**
     * Membersihkan hasil pencarian saat menutup mode pencarian.
     */
    fun clearSearchResults() {
        currentQuery = ""
        _selectedCategory.value = OnlineSearchCategory.SEMUA
        searchJob?.cancel()
        suggestionJob?.cancel()
        _uiState.value = OnlineSearchUiState.Kosong
        _suggestions.value = emptyList()
        _saranEntitas.value = SaranEntitas()
        _isSuggestionsLoading.value = false
    }

    /**
     * Mencoba ulang pencarian terakhir yang gagal atau tertunda.
     */
    fun cobaLagi() {
        val trimmed = currentQuery.trim()
        if (trimmed.isNotEmpty()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                jalankanPencarian(trimmed)
            }
        }
    }

    private suspend fun jalankanPencarian(kueri: String) {
        _uiState.value = OnlineSearchUiState.Memuat

        when (_selectedCategory.value) {
            OnlineSearchCategory.SEMUA -> {
                val result = YouTubeMusicApi.searchAll(kueri)
                result.fold(
                    onSuccess = { res ->
                        _uiState.value = if (res.topResult == null && res.songs.isEmpty() && res.artists.isEmpty() &&
                            res.albums.isEmpty() && res.videos.isEmpty()
                        ) {
                            OnlineSearchUiState.TidakAda
                        } else {
                            OnlineSearchUiState.BerisiSemua(res)
                        }
                    },
                    onFailure = { error ->
                        _uiState.value = OnlineSearchUiState.Galat(
                            error.message ?: "Gagal memuat hasil pencarian"
                        )
                    }
                )
            }
            OnlineSearchCategory.LAGU -> {
                val result = YouTubeMusicApi.cari(kueri)
                result.fold(
                    onSuccess = { list ->
                        _uiState.value = if (list.isEmpty()) {
                            OnlineSearchUiState.TidakAda
                        } else {
                            OnlineSearchUiState.Berisi(list)
                        }
                    },
                    onFailure = { error ->
                        _uiState.value = OnlineSearchUiState.Galat(
                            error.message ?: "Gagal memuat lagu"
                        )
                    }
                )
            }
            OnlineSearchCategory.VIDEO -> {
                _uiState.value = YouTubeMusicApi.cariVideo(kueri).fold(
                    onSuccess = { if (it.isEmpty()) OnlineSearchUiState.TidakAda else OnlineSearchUiState.BerisiVideo(it) },
                    onFailure = { OnlineSearchUiState.Galat(it.message ?: "Gagal memuat video") }
                )
            }
            OnlineSearchCategory.ARTIS -> {
                val result = YouTubeMusicApi.searchArtists(kueri)
                result.fold(
                    onSuccess = { list ->
                        _uiState.value = if (list.isEmpty()) {
                            OnlineSearchUiState.TidakAda
                        } else {
                            OnlineSearchUiState.BerisiArtis(list)
                        }
                    },
                    onFailure = { error ->
                        _uiState.value = OnlineSearchUiState.Galat(
                            error.message ?: "Gagal memuat artis"
                        )
                    }
                )
            }
            OnlineSearchCategory.ALBUM -> {
                val result = YouTubeMusicApi.searchAlbums(kueri)
                result.fold(
                    onSuccess = { list ->
                        _uiState.value = if (list.isEmpty()) {
                            OnlineSearchUiState.TidakAda
                        } else {
                            OnlineSearchUiState.BerisiAlbum(list)
                        }
                    },
                    onFailure = { error ->
                        _uiState.value = OnlineSearchUiState.Galat(
                            error.message ?: "Gagal memuat album"
                        )
                    }
                )
            }
        }
    }
}
