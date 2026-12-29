package com.example.whisper.data.remote

import com.example.whisper.data.model.AlbumSearchResult
import com.example.whisper.data.model.Song
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

internal object JelajahMusik {
    private val sesi = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tangga = simpanSelamaSesi("FEmusic_charts", YouTubeMusicApi::uraiTanggaLagu)
    private val rilis = simpanSelamaSesi("FEmusic_new_releases_albums", YouTubeMusicApi::uraiRilisBaru)

    suspend fun tanggaLagu(): List<Song> = tangga.await()
    suspend fun rilisBaru(): List<AlbumSearchResult> = rilis.await()

    private fun <T> simpanSelamaSesi(browseId: String, urai: (String) -> List<T>) =
        sesi.async(start = CoroutineStart.LAZY) {
            try {
                urai(YouTubeMusicApi.browse(browseId))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }
}
