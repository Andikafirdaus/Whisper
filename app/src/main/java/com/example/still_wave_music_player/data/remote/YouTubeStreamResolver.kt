package com.example.still_wave_music_player.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.still_wave_music_player.data.repository.VersiLaguPeta
import com.example.still_wave_music_player.youtube.DownloaderImpl
import com.example.still_wave_music_player.youtube.NewPipePoTokenProvider
import com.example.still_wave_music_player.youtube.PoTokenWebView
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.services.youtube.extractors.YoutubeStreamExtractor
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.VideoStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Data hasil resolusi alamat audio YouTube.
 *
 * Ditambahkan field [resolvedAtMs] untuk menghitung umur cache
 * dan memudahkan debugging saat URL kedaluwarsa.
 */
data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val expiresAtMs: Long,
    val resolvedAtMs: Long = System.currentTimeMillis(),
    val itag: Int = 0,
    val clientName: String = ""
)

data class PasanganVideo(
    val video: ResolvedStream,
    val audio: ResolvedStream,
    val tinggi: Int,
    val mime: String
)

/**
 * Pengambil alamat audio YouTube online menggunakan NewPipeExtractor dan mekanisme PoToken (BotGuard).
 */
object YouTubeStreamResolver {
    private const val TAG = "MusikPlayer"

    private val cache = ConcurrentHashMap<String, ResolvedStream>()
    private data class VideoCacheEntry(
        val tinggiMaks: Int,
        val kandidat: KandidatStreamVideo,
        val resolved: ResolvedStream
    )
    private val videoCache = ConcurrentHashMap<String, VideoCacheEntry>()
    private val pasanganCache = ConcurrentHashMap<String, PasanganVideo>()
    private var isInitialized = false

    private val versiLaguPeta by lazy { VersiLaguPeta.getInstance(getAppContext()) }

    private fun idCache(videoId: String): String = versiLaguPeta.idEfektif(videoId)

    private fun getAppContext(): Context {
        return try {
            val activityThread = Class.forName("android.app.ActivityThread")
            val currentApp = activityThread.getMethod("currentApplication").invoke(null) as? Context
            currentApp ?: throw IllegalStateException("Application context not available")
        } catch (e: Exception) {
            throw IllegalStateException("Failed to obtain Application context for NewPipe: ${e.message}", e)
        }
    }

    // Dipanggil di bawah monitor resolver, yang juga dipakai saat reset sesi.
    private fun ensureInitialized() {
        if (isInitialized) return
        val context = getAppContext()
        val downloader = DownloaderImpl.init()
        NewPipe.init(downloader)
        YoutubeStreamExtractor.setPoTokenProvider(NewPipePoTokenProvider(context))
        isInitialized = true
        Log.i(TAG, "NewPipeExtractor initialized with DownloaderImpl and NewPipePoTokenProvider")
    }

    /**
     * Memeriksa cache memori yang belum kedaluwarsa.
     *
     * Menambahkan log age (umur cache) dan remaining (sisa waktu valid)
     * untuk memudahkan deteksi cache stale saat debugging.
     */
    fun getCached(videoId: String): ResolvedStream? = getCachedByKey(idCache(videoId))

    private fun getCachedByKey(videoId: String): ResolvedStream? {
        val cached = cache[videoId] ?: return null
        val now = System.currentTimeMillis()

        if (now < cached.expiresAtMs) {
            val ageMs = now - cached.resolvedAtMs
            val remainingMs = cached.expiresAtMs - now
            Log.d(
                TAG,
                "cache hit videoId=$videoId client=${cached.clientName} itag=${cached.itag} " +
                        "age=${ageMs / 1000}s remaining=${remainingMs / 1000}s"
            )
            return cached
        }

        // Cache sudah kedaluwarsa
        val ageMs = now - cached.resolvedAtMs
        Log.w(
            TAG,
            "cache expired videoId=$videoId client=${cached.clientName} " +
                    "age=${ageMs / 1000}s, removing"
        )
        cache.remove(videoId)
        return null
    }

    /**
     * Menghapus cache stream untuk videoId tertentu (misalnya saat terjadi HTTP 403/410).
     */
    fun invalidate(videoId: String, failedClient: String? = null) {
        val key = idCache(videoId)
        // Hapus baik key efektif maupun key asal (bila sudah dipetakan) untuk
        // memastikan cache klip lama dan cache versi lagu keduanya bersih.
        cache.remove(key)
        if (key != videoId) cache.remove(videoId)
        videoCache.remove("v:$videoId")
        if (key != videoId) videoCache.remove("v:$key")
        pasanganCache.keys.removeAll { it.startsWith("p:$videoId:") || it.startsWith("p:$key:") }
        Log.d(TAG, "Cache di-invalidate untuk videoId=$videoId (key=$key, failedClient=$failedClient)")
    }

    /**
     * Mengosongkan seluruh memori cache stream.
     */
    fun clearCache() {
        cache.clear()
        videoCache.clear()
        pasanganCache.clear()
    }

    /** Reset sesi lokal di thread latar; tidak ada berkas sesi milik resolver. */
    @Synchronized
    fun segarkanSesi(): Pair<String?, String?> {
        var hashLama: String? = null
        var hashBaru: String? = null
        try {
            val visitorLama = DownloaderImpl.cachedVisitorData
            DownloaderImpl.init().clearSession()
            clearCache()
            isInitialized = false
            hashLama = hashVisitorData(visitorLama)
            hashBaru = hashVisitorData(PoTokenWebView(getAppContext()).fetchVisitorData())
        } catch (e: Exception) {
            Log.w(TAG, "Reset sesi YouTube gagal: ${e.javaClass.simpleName}")
        }
        return hashLama to hashBaru
    }

    private fun hashVisitorData(visitorData: String?): String? = visitorData
        ?.takeIf { it.isNotBlank() }
        ?.let { MessageDigest.getInstance("SHA-256").digest(it.toByteArray()) }
        ?.take(3)
        ?.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }

    /**
     * Fungsi blocking untuk mencari alamat audio YouTube.
     * Dipanggil dari thread pemuat ExoPlayer / background thread.
     * Menggunakan NewPipeExtractor + BotGuard PoToken dan menerapkan fail-fast.
     */
    @Synchronized
    @Throws(IOException::class)
    fun resolve(videoId: String, pakaiAsli: Boolean = false): ResolvedStream {
        val key = if (pakaiAsli) videoId else idCache(videoId)
        getCachedByKey(key)?.let { cached ->
            Log.d(TAG, "resolve cache hit videoId=$videoId key=$key client=${cached.clientName} itag=${cached.itag}")
            return cached
        }

        Log.d(TAG, "resolve mulai videoId=$videoId key=$key menggunakan NewPipeExtractor + PoToken")
        ensureInitialized()

        val watchUrl = "https://www.youtube.com/watch?v=$key"
        val streamInfo = try {
            StreamInfo.getInfo(ServiceList.YouTube, watchUrl)
        } catch (e: Exception) {
            val msg = e.message ?: e.javaClass.simpleName
            Log.e(TAG, "StreamInfo.getInfo error untuk videoId=$videoId: ${e.javaClass.simpleName}")

            // Fail-fast: Deteksi bot-check, LOGIN_REQUIRED, atau 403
            val isBotCheckOrAuth = msg.contains("LOGIN_REQUIRED", ignoreCase = true) ||
                    msg.contains("bot", ignoreCase = true) ||
                    msg.contains("Sign in", ignoreCase = true) ||
                    msg.contains("403", ignoreCase = true)

            if (isBotCheckOrAuth) {
                Log.e(TAG, "FAIL-FAST: Bot-check / LOGIN_REQUIRED terdeteksi. Menghentikan request tanpa retry.")
                throw IOException("YouTube memblokir pemutaran (bot-check / LOGIN_REQUIRED): $msg", e)
            }
            throw if (e is IOException) e else IOException("Gagal mengekstrak audio stream YouTube: $msg", e)
        }

        val audioStreams = streamInfo.audioStreams
        if (audioStreams.isNullOrEmpty()) {
            Log.e(TAG, "Tidak ada audio stream yang ditemukan untuk videoId=$videoId")
            throw IllegalStateException("No audio stream available for videoId=$videoId")
        }

        val chosenStream = audioStreams
            .filter { it.averageBitrate > 0 }
            .maxByOrNull { it.averageBitrate }
            ?: audioStreams.first()

        val streamUrl = chosenStream.content.takeIf { it.isNotBlank() } ?: chosenStream.getUrl()
        ?: throw IllegalStateException("Audio stream URL is null for videoId=$videoId")

        // Ekstrak waktu expire dari URL
        val expireParam = Uri.parse(streamUrl).getQueryParameter("expire")
        val expiresAtMs = if (!expireParam.isNullOrBlank()) {
            val expireSec = expireParam.toLongOrNull()
            if (expireSec != null) {
                (expireSec * 1000L) - (5 * 60 * 1000L)
            } else {
                System.currentTimeMillis() + (5 * 3600 * 1000L)
            }
        } else {
            System.currentTimeMillis() + (5 * 3600 * 1000L)
        }

        val resolved = ResolvedStream(
            url = streamUrl,
            userAgent = DownloaderImpl.USER_AGENT,
            expiresAtMs = expiresAtMs,
            resolvedAtMs = System.currentTimeMillis(),
            itag = chosenStream.itag,
            clientName = "NEWPIPE_POTOKEN"
        )

        cache[key] = resolved
        val validForSec = (expiresAtMs - System.currentTimeMillis()) / 1000
        Log.i(
            TAG,
            "resolve sukses videoId=$videoId itag=${resolved.itag} client=${resolved.clientName} " +
                    "validFor=${validForSec}s"
        )
        return resolved
    }

    @Synchronized
    @Throws(IOException::class)
    fun resolveVideo(videoId: String, tinggiMaks: Int = 360): ResolvedStream {
        val key = "v:$videoId"
        val alasan = try {
            videoCache[key]?.let { cached ->
                if (System.currentTimeMillis() >= cached.resolved.expiresAtMs) {
                    videoCache.remove(key, cached)
                } else if (cached.tinggiMaks == tinggiMaks) {
                    logResolveVideo(videoId, cached.resolved, cached.kandidat)
                    return cached.resolved
                }
            }

            ensureInitialized()
            val watchUrl = "https://www.youtube.com/watch?v=$videoId"
            val streamInfo = try {
                StreamInfo.getInfo(ServiceList.YouTube, watchUrl)
            } catch (e: Exception) {
                val msg = e.message ?: e.javaClass.simpleName
                Log.e(TAG, "StreamInfo.getInfo error untuk videoId=$videoId: $msg")

                val isBotCheckOrAuth = msg.contains("LOGIN_REQUIRED", ignoreCase = true) ||
                        msg.contains("bot", ignoreCase = true) ||
                        msg.contains("Sign in", ignoreCase = true) ||
                        msg.contains("403", ignoreCase = true)

                if (isBotCheckOrAuth) {
                    Log.e(TAG, "FAIL-FAST: Bot-check / LOGIN_REQUIRED terdeteksi. Menghentikan request tanpa retry.")
                    throw IOException("YouTube memblokir pemutaran (bot-check / LOGIN_REQUIRED): $msg", e)
                }
                throw if (e is IOException) e else IOException("Gagal mengekstrak video stream YouTube: $msg", e)
            }

            logKandidatVideo(videoId, streamInfo)

            val kandidat = streamInfo.videoStreams.orEmpty()
                .filter { it.isUrl && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
                .map {
                    KandidatStreamVideo(
                        url = it.content.orEmpty(),
                        tinggi = it.height,
                        itag = it.itag,
                        mime = it.format?.mimeType.orEmpty(),
                        bitrate = it.bitrate.toLong(),
                        hanyaVideo = it.isVideoOnly()
                    )
                }
            val pilihan = PemilihStreamVideo.pilih(kandidat, tinggiMaks)
            if (pilihan != null) {
                val expireSec = Uri.parse(pilihan.url).getQueryParameter("expire")?.toLongOrNull()
                val expiresAtMs = if (expireSec != null) {
                    (expireSec * 1000L) - (5 * 60 * 1000L)
                } else {
                    System.currentTimeMillis() + (5 * 3600 * 1000L)
                }
                val resolved = ResolvedStream(
                    url = pilihan.url,
                    userAgent = DownloaderImpl.USER_AGENT,
                    expiresAtMs = expiresAtMs,
                    itag = pilihan.itag,
                    clientName = "NEWPIPE_POTOKEN"
                )
                videoCache[key] = VideoCacheEntry(tinggiMaks, pilihan, resolved)
                logResolveVideo(videoId, resolved, pilihan)
                return resolved
            }
            "tidak ada stream gabungan progressive yang layak"
        } catch (e: Exception) {
            e.message ?: e.javaClass.simpleName
        }

        Log.w(TAG, "VIDEO fallback audio alasan=$alasan")
        return resolve(videoId, pakaiAsli = true).also { logResolveVideo(videoId, it, null) }
    }

    @Synchronized
    @Throws(IOException::class)
    fun resolvePasangan(videoId: String, tinggiMaks: Int = TINGGI_VIDEO_BAWAAN): PasanganVideo {
        val key = "p:$videoId:$tinggiMaks"
        pasanganCache[key]?.let { cached ->
            if (System.currentTimeMillis() < minOf(cached.video.expiresAtMs, cached.audio.expiresAtMs)) {
                return cached
            }
            pasanganCache.remove(key, cached)
        }

        ensureInitialized()
        val watchUrl = "https://www.youtube.com/watch?v=$videoId"
        val streamInfo = try {
            StreamInfo.getInfo(ServiceList.YouTube, watchUrl)
        } catch (e: Exception) {
            val msg = e.message ?: e.javaClass.simpleName
            Log.e(TAG, "StreamInfo.getInfo error untuk videoId=$videoId: $msg")
            val isBotCheckOrAuth = msg.contains("LOGIN_REQUIRED", ignoreCase = true) ||
                    msg.contains("bot", ignoreCase = true) ||
                    msg.contains("Sign in", ignoreCase = true) ||
                    msg.contains("403", ignoreCase = true)
            if (isBotCheckOrAuth) {
                Log.e(TAG, "FAIL-FAST: Bot-check / LOGIN_REQUIRED terdeteksi. Menghentikan request tanpa retry.")
                throw IOException("YouTube memblokir pemutaran (bot-check / LOGIN_REQUIRED): $msg", e)
            }
            throw if (e is IOException) e else IOException("Gagal mengekstrak video stream YouTube: $msg", e)
        }

        val kandidat = (streamInfo.videoOnlyStreams.orEmpty() +
                streamInfo.videoStreams.orEmpty().filter { it.isVideoOnly() })
            .filter { it.isUrl && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            .map {
                KandidatStreamVideo(
                    url = it.content.orEmpty(),
                    tinggi = it.height,
                    itag = it.itag,
                    mime = it.format?.mimeType.orEmpty(),
                    bitrate = it.bitrate.toLong(),
                    hanyaVideo = true
                )
            }
        val tidakLayak = "tidak ada stream video-only yang layak"
        val video = pilihVideoOnly(kandidat, tinggiMaks) ?: throw IOException(tidakLayak)
        val audioStreams = streamInfo.audioStreams.orEmpty()
        val audio = audioStreams.filter { it.averageBitrate > 0 }.maxByOrNull { it.averageBitrate }
            ?: audioStreams.firstOrNull() ?: throw IOException(tidakLayak)
        val audioUrl = audio.content?.takeIf { it.isNotBlank() }
            ?: audio.getUrl()?.takeIf { it.isNotBlank() } ?: throw IOException(tidakLayak)

        val pasangan = PasanganVideo(
            video = resolvedPasangan(video.url, video.itag),
            audio = resolvedPasangan(audioUrl, audio.itag),
            tinggi = video.tinggi,
            mime = video.mime
        )
        pasanganCache[key] = pasangan
        Log.i(TAG, "VIDEO pasangan id=$videoId tinggi=${video.tinggi} itagV=${video.itag} " +
                "mimeV=${video.mime} itagA=${audio.itag} fallback=tidak")
        return pasangan
    }

    private fun resolvedPasangan(url: String, itag: Int): ResolvedStream {
        val expireSec = Uri.parse(url).getQueryParameter("expire")?.toLongOrNull()
        val expiresAtMs = if (expireSec != null) {
            (expireSec * 1000L) - (5 * 60 * 1000L)
        } else {
            System.currentTimeMillis() + (5 * 3600 * 1000L)
        }
        return ResolvedStream(
            url = url,
            userAgent = DownloaderImpl.USER_AGENT,
            expiresAtMs = expiresAtMs,
            itag = itag,
            clientName = "NEWPIPE_POTOKEN"
        )
    }

    private fun logKandidatVideo(videoId: String, streamInfo: StreamInfo) {
        try {
            fun baris(stream: VideoStream, jenis: String) = BarisStream(
                jenis = jenis,
                itag = stream.itag,
                tinggi = stream.height,
                mime = stream.format?.mimeType.orEmpty(),
                bitrate = stream.bitrate.toLong(),
                metode = stream.deliveryMethod.name
            )

            val daftar = streamInfo.videoStreams.orEmpty().map { stream ->
                baris(stream, if (stream.isVideoOnly()) "hanyaVideo" else "gabungan")
            } + streamInfo.videoOnlyStreams.orEmpty().map { baris(it, "hanyaVideo") }

            Log.i(TAG, ringkasan(videoId, daftar, streamInfo.audioStreams.orEmpty().size))
            barisDetail(videoId, daftar).forEach { Log.i(TAG, it) }
        } catch (_: Exception) {
            // Diagnostik tidak boleh mengubah hasil resolve, termasuk saat Log.i gagal.
        }
    }

    private fun logResolveVideo(videoId: String, resolved: ResolvedStream, kandidat: KandidatStreamVideo?) {
        val fallback = if (kandidat == null) "ya" else "tidak"
        Log.i(
            TAG,
            "VIDEO resolve id=$videoId itag=${resolved.itag} tinggi=${kandidat?.tinggi ?: 0} " +
                    "mime=${kandidat?.mime ?: "unknown"} fallback=$fallback"
        )
    }
}