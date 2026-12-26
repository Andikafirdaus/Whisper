package com.example.whisper.ui.screens

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.util.Log
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.IconButton
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.whisper.data.model.LyricLine
import com.example.whisper.data.model.LyricsUiState
import com.example.whisper.data.model.Song
import com.example.whisper.data.remote.DAFTAR_TINGGI_VIDEO
import com.example.whisper.data.remote.labelKualitas
import com.example.whisper.data.remote.labelKualitasAktual
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherStatus
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.IkonPemutar
import com.example.whisper.ui.components.ListenTogetherSheet
import com.example.whisper.ui.components.QueueContent
import com.example.whisper.ui.components.QueueSheet
import com.example.whisper.ui.player.rasioVideo
import com.example.whisper.ui.player.tampilkanVideo
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.Background
import com.example.whisper.ui.theme.DarkAppColors
import com.example.whisper.ui.theme.LocalAppColors
import com.example.whisper.ui.theme.Motion
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.utils.ArtworkBackdrop
import com.example.whisper.utils.ArtworkBackdropLoader
import com.example.whisper.utils.formatDurasi
import androidx.core.view.WindowInsetsControllerCompat
import com.example.whisper.viewmodels.RepeatMode
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

private val PlayerBackground = Color(0xFF0B0B0F)
private val PlayerForeground = Color(0xFFF5F5F7)
private val PlayerSecondary = Color(0xFFA1A1A9)
private val PlayerSurface = Color(0xFF1C1C21)
private val PlayerOutline = Color(0xFF2C2C32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    song: Song,
    isPlaying: Boolean,
    progress: Float,
    currentPositionMs: Long = 0L,
    lyricsState: LyricsUiState = LyricsUiState.Loading,
    isBuffering: Boolean = false,
    isLyricsEnabled: Boolean = true,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    isFavorite: Boolean = false,
    queue: List<Song> = emptyList(),
    isRadioQueue: Boolean = false,
    animationsEnabled: Boolean = true,
    itemVideo: Boolean,
    punyaTrackVideo: Boolean,
    lebarVideo: Int,
    tinggiVideo: Int,
    tinggiVideoDipilih: Int,
    onPilihKualitasVideo: (Int) -> Unit,
    onPasangLayarVideo: (SurfaceView) -> Unit,
    onLepasLayarVideo: (SurfaceView) -> Unit,
    expansion: () -> Float = { 1f },
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onSeekToPosition: (Long) -> Unit = {},
    onToggleShuffle: () -> Unit,
    onChangeRepeatMode: () -> Unit,
    onToggleFavorite: () -> Unit = {},
    onJumpToQueue: (Int) -> Unit = {},
    onRemoveFromQueue: (Int) -> Unit = {},
    onClearQueue: () -> Unit = {},
    onOpenAddToPlaylist: () -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onOpenTogether: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalAppColors provides DarkAppColors) {
        val videoTampil = tampilkanVideo(itemVideo, punyaTrackVideo)
        val rasio = rasioVideo(lebarVideo, tinggiVideo)
        var layarPenuh by rememberSaveable { mutableStateOf(false) }
        val bisaPertahankanLayarPenuh = itemVideo && (punyaTrackVideo || isBuffering)
        val overlayVideoAktif = layarPenuh && bisaPertahankanLayarPenuh
        LaunchedEffect(bisaPertahankanLayarPenuh) {
            if (!bisaPertahankanLayarPenuh) layarPenuh = false
        }
        BackHandler(enabled = true) {
            if (layarPenuh) layarPenuh = false else onClose()
        }

        var showLyrics by rememberSaveable { mutableStateOf(false) }
        var showQueue by rememberSaveable { mutableStateOf(false) }
        var showTogetherSheet by rememberSaveable { mutableStateOf(false) }

        var isControlsVisible by rememberSaveable { mutableStateOf(true) }
        var isProgressBarVisible by rememberSaveable { mutableStateOf(true) }

        var interactionTrigger by remember { mutableIntStateOf(0) }

        // Tinggi panel kontrol: penuh (dengan bilah progres) dan saat ini (bisa lebih pendek)
        var fullControlsHeightPx by remember { mutableIntStateOf(0) }
        var currentControlsHeightPx by remember { mutableIntStateOf(0) }

        val context = LocalContext.current
        val density = LocalDensity.current
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

        var backdrop by remember(song.id) {
            mutableStateOf(ArtworkBackdropLoader.getCached(song.id))
        }
        LaunchedEffect(song.id) {
            backdrop = ArtworkBackdropLoader.load(context, song)
            // TEMP hapus nanti
            Log.d(
                "PlayerBackdrop",
                "song=${song.id} backdrop=${if (backdrop == null) "NULL" else "OK ${backdrop?.image?.width}x${backdrop?.image?.height}"}"
            )
        }

        // Player selalu memakai status bar terang; nilai halaman sebelumnya dipulihkan saat keluar.
        val playerView = LocalView.current
        DisposableEffect(playerView) {
            val window = (playerView.context as? android.app.Activity)?.window
            val controller = window?.let { WindowInsetsControllerCompat(it, playerView) }
            val previousLight = controller?.isAppearanceLightStatusBars
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                if (previousLight != null) controller.isAppearanceLightStatusBars = previousLight
            }
        }

        // ── Animasi morph sampul <-> lirik ─────────────────────────────────────
        // 0f = mode sampul, 1f = mode lirik. Satu nilai ini menggerakkan judul, artis,
        // tombol, sampul kecil, dan memudarkan sampul besar sebagai satu halaman.
        val morphProgress by animateFloatAsState(
            targetValue = if (showLyrics || showQueue) 1f else 0f,
            animationSpec = if (animationsEnabled) {
                tween(durationMillis = if (showLyrics || showQueue) 600 else 500, easing = FastOutSlowInEasing)
            } else {
                snap()
            },
            label = "MorphProgress"
        )

        // Blur bertahap khusus konten lirik: 24dp -> 0 saat masuk, 0 -> 24dp saat keluar
        val lyricsBlur by animateDpAsState(
            targetValue = if (showLyrics) 0.dp else 24.dp,
            animationSpec = if (animationsEnabled) {
                if (showLyrics) {
                    tween(durationMillis = 1000, easing = FastOutSlowInEasing, delayMillis = 130)
                } else {
                    tween(durationMillis = 400, easing = FastOutSlowInEasing)
                }
            } else {
                snap()
            },
            label = "LyricsBlur"
        )

        // Lirik naik + memudar masuk; mulai sedikit setelah gerakan header dimulai
        val lyricsEnterProgress by animateFloatAsState(
            targetValue = if (showLyrics) 1f else 0f,
            animationSpec = if (animationsEnabled) {
                if (showLyrics) {
                    tween(durationMillis = 650, delayMillis = 130, easing = FastOutSlowInEasing)
                } else {
                    tween(durationMillis = 350, easing = FastOutSlowInEasing)
                }
            } else {
                snap()
            },
            label = "LyricsEnterProgress"
        )

        // Antrean menunggu header selesai morph terlebih dahulu agar tidak muncul mendadak.
        val queueEnterProgress by animateFloatAsState(
            targetValue = if (showQueue) 1f else 0f,
            animationSpec = if (animationsEnabled) {
                if (showQueue) {
                    tween(durationMillis = 420, delayMillis = 620, easing = FastOutSlowInEasing)
                } else {
                    tween(durationMillis = 280, easing = FastOutSlowInEasing)
                }
            } else {
                snap()
            },
            label = "QueueEnterProgress"
        )

        val queueLayerVisible by remember {
            derivedStateOf { showQueue || queueEnterProgress > 0.001f }
        }

        // Hanya berubah saat nilainya membalik, sehingga tidak merekomposisi tiap frame
        val coverVisible by remember {
            derivedStateOf { !(showLyrics || showQueue) || morphProgress < 0.999f }
        }
        val lyricsLayerVisible by remember {
            derivedStateOf { showLyrics || lyricsEnterProgress > 0.001f }
        }

        val togetherState by ListenTogetherManager.uiState.collectAsState()
        val isTogetherConnected = togetherState.status == TogetherStatus.Terhubung

        LaunchedEffect(isLyricsEnabled) {
            if (!isLyricsEnabled) {
                showLyrics = false
            }
        }

        LaunchedEffect(showLyrics, interactionTrigger) {
            if (showLyrics) {
                isProgressBarVisible = true
                delay(4000)
                isProgressBarVisible = false
            } else {
                isProgressBarVisible = true
            }
        }

        val toggleLyrics: () -> Unit = {
            showLyrics = !showLyrics
            if (showLyrics) showQueue = false
            if (showLyrics) isControlsVisible = true
            interactionTrigger++
        }

        val toggleQueue: () -> Unit = {
            showQueue = !showQueue
            if (showQueue) showLyrics = false
            if (showQueue) isControlsVisible = true
            interactionTrigger++
        }

        val mainScreen = !showLyrics && !showQueue

        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(PlayerBackground)
        ) {
            if (!mainScreen) {
                PlayerSheet(
                    song = song,
                    topInset = maxOf(96.dp, statusTop + 24.dp),
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    showLyrics = showLyrics,
                    showQueue = showQueue,
                    isLyricsEnabled = isLyricsEnabled,
                    isTogetherConnected = isTogetherConnected,
                    controlsVisible = !showLyrics || isControlsVisible,
                    onClose = if (showLyrics) toggleLyrics else toggleQueue,
                    onTogglePlayPause = onTogglePlayPause,
                    onToggleLyrics = toggleLyrics,
                    onOpenTogether = { showTogetherSheet = true },
                    onToggleQueue = toggleQueue,
                    onNavigateToArtist = onNavigateToArtist,
                    modifier = Modifier.graphicsLayer {
                        alpha = ((expansion() - 0.1f) / 0.4f).coerceIn(0f, 1f)
                    }
                ) {
                    // 2. Lirik: naik dari bawah, memudar masuk, buram -> tajam
                    if (lyricsLayerVisible) {
                        LyricsArea(
                            song = song,
                            lyricsState = lyricsState,
                            currentPositionMs = currentPositionMs,
                            showLyrics = showLyrics,
                            animationsEnabled = animationsEnabled,
                            onToggleControls = {
                                isControlsVisible = !isControlsVisible
                                interactionTrigger++
                            },
                            onSeekToPosition = { timeMs ->
                                onSeekToPosition(timeMs)
                                interactionTrigger++
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .graphicsLayer {
                                    val p = lyricsEnterProgress
                                    alpha = p
                                    translationY = (1f - p) * 48.dp.toPx()
                                    if (animationsEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        val blurPx = lyricsBlur.toPx()
                                        if (blurPx > 0.5f) {
                                            renderEffect = BlurEffect(blurPx, blurPx, TileMode.Decal)
                                        }
                                    }
                                }
                        )
                    }
                    if (queueLayerVisible) {
                        QueueContent(
                            currentSong = song,
                            queue = queue,
                            isRadioQueue = isRadioQueue,
                            onJumpTo = onJumpToQueue,
                            onRemove = onRemoveFromQueue,
                            onClearQueue = onClearQueue,
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .graphicsLayer {
                                    alpha = queueEnterProgress
                                    translationY = (1f - queueEnterProgress) * 36.dp.toPx()
                                }
                        )
                    }
                }
                return@BoxWithConstraints
            }
            val screenHeightPx = with(density) { maxHeight.toPx() }
            val screenWidthPx = with(density) { maxWidth.toPx() }
            val statusTopPx = with(density) { statusTop.toPx() }
            val rowHeight = 56.dp
            val rowHeightPx = with(density) { rowHeight.toPx() }
            val headerHeightPx = with(density) { 56.dp.toPx() }
            val sideInset = 26.dp
            val coverHeight = maxHeight * 0.66f
            val compact = maxHeight <= 640.dp
            val artWidthPx = screenWidthPx
            val artHeightPx = if (mainScreen) with(density) { coverHeight.toPx() } else screenWidthPx
            val artLeftPx = 0f
            val artTopPx = 0f
            // Pusat metadata berada setelah fade sampul, bukan di tengah sisa layar.
            val metadataCenterPx = artHeightPx + with(density) { 64.dp.toPx() }
            val coverCenterPx = metadataCenterPx
            val headerCenterPx = statusTopPx + with(density) { 36.dp.toPx() }

            // Latar BitChord: artwork diperbesar, diburamkan, lalu diberi wash gelap
            // agar seluruh halaman tetap mengambil warna dari lagu tanpa hard edge.
            // Backdrop hasil bake 56px: crossfade antar lagu, lalu diperbesar centerCrop.
            Crossfade(
                targetState = if (mainScreen) null else backdrop,
                animationSpec = tween(500),
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = if (mainScreen) 0f else 1f - 0.65f * morphProgress },
                label = "artwork_backdrop_crossfade"
            ) { baked ->
                // Pakai fillMaxSize(), bukan matchParentSize(): isi Crossfade berada dalam Box.
                Box(modifier = Modifier.fillMaxSize()) {
                    if (baked != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val seamY = artHeightPx.coerceIn(1f, size.height)
                            val src = baked.image
                            val srcSize = IntSize(src.width, src.height)
                            val w = size.width.roundToInt()
                            drawImage(
                                image = src,
                                srcSize = srcSize,
                                dstOffset = IntOffset(0, 0),
                                dstSize = IntSize(w, seamY.roundToInt()),
                                filterQuality = FilterQuality.High
                            )
                            val rest = size.height - seamY
                            if (rest > 1f) {
                                withTransform({
                                    scale(scaleX = 1f, scaleY = -1f, pivot = Offset(0f, seamY))
                                }) {
                                    drawImage(
                                        image = src,
                                        srcSize = srcSize,
                                        dstOffset = IntOffset(0, (seamY - rest).roundToInt()),
                                        dstSize = IntSize(w, rest.roundToInt()),
                                        filterQuality = FilterQuality.High
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.10f),
                                            Color.Black.copy(alpha = 0.38f)
                                        ),
                                        startY = artHeightPx * 0.8f,
                                        endY = screenHeightPx
                                    )
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Background)
                        )
                    }
                }
            }

            // 1. Sampul besar full-bleed: menyentuh tepi kiri/kanan dan menembus status bar,
            //    dengan tepi bawah yang melebur ke latar blur (tanpa garis potong).
            if (videoTampil && !layarPenuh) {
                if (mainScreen && expansion() >= 0.99f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((maxHeight - with(density) {
                                currentControlsHeightPx.toDp()
                            }).coerceAtLeast(0.dp))
                            .padding(top = statusTop + 58.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PermukaanVideo(rasio, onPasangLayarVideo, onLepasLayarVideo)
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(end = 12.dp)
                                .background(PlayerBackground, RoundedCornerShape(20.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MenuKualitasVideo(tinggiVideoDipilih, tinggiVideo, onPilihKualitasVideo)
                            IkonLayarPenuh(keluar = false, onClick = { layarPenuh = true })
                        }
                    }
                }
            } else if (coverVisible && !layarPenuh) {
                Box(
                    modifier = Modifier
                        .offset {
                            val e = expansion().coerceIn(0f, 1f)
                            IntOffset(
                                lerp(24.dp.roundToPx().toFloat(), artLeftPx, e).roundToInt(),
                                lerp(8.dp.roundToPx().toFloat(), artTopPx, e).roundToInt()
                            )
                        }
                        .layout { measurable, constraints ->
                            val e = expansion().coerceIn(0f, 1f)
                            val thumb = 40.dp.roundToPx().toFloat()
                            val w = lerp(thumb, artWidthPx, e).roundToInt().coerceAtLeast(1)
                            val h = lerp(thumb, artHeightPx, e).roundToInt().coerceAtLeast(1)
                            val placeable = measurable.measure(Constraints.fixed(w, h))
                            layout(w, h) { placeable.place(0, 0) }
                        }
                        .graphicsLayer {
                            alpha = 1f - morphProgress
                            val e = expansion().coerceIn(0f, 1f)
                            shape = RoundedCornerShape(lerp(10.dp.toPx(), 0.dp.toPx(), e))
                            clip = true
                            if (!mainScreen) compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            // Pudar halus: 42% bawah sampul, kurva smootherstep.
                            val stops = Array(17) { i ->
                                val t = i / 16f
                                val s = t * t * t * (t * (t * 6f - 15f) + 10f)
                                t to if (mainScreen) PlayerBackground.copy(alpha = s)
                                    else Color.Black.copy(alpha = 1f - s)
                            }
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colorStops = stops,
                                    startY = size.height * (if (mainScreen) 0.36f else 0.58f),
                                    endY = size.height * (if (mainScreen) 0.92f else 1f)
                                ),
                                blendMode = if (mainScreen) BlendMode.SrcOver else BlendMode.DstIn
                            )
                            if (mainScreen) {
                                drawRect(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent),
                                        endY = size.height * 0.18f
                                    )
                                )
                            }
                        }
                ) {
                    AlbumArt(
                        song = song,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(0.dp),
                        sizeDp = 600.dp,
                        customSizePx = 1200
                    )
                    if (itemVideo && !showLyrics && !showQueue && expansion() >= 0.99f) {
                        Box(Modifier.align(Alignment.TopEnd).padding(top = statusTop + 58.dp, end = 12.dp)) {
                            MenuKualitasVideo(tinggiVideoDipilih, tinggiVideo, onPilihKualitasVideo)
                        }
                    }
                }
            }

            // Header BitChord: drag handle + konteks pemutaran, dilukis DI ATAS sampul.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = statusTop + 8.dp)
                    .graphicsLayer { alpha = ((expansion() - 0.1f) / 0.4f).coerceIn(0f, 1f) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(if (mainScreen) 44.dp else 42.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (mainScreen) PlayerForeground else Color.White.copy(alpha = 0.85f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (mainScreen) {
                    val pill = RoundedCornerShape(20.dp)
                    Text(
                        text = "SEDANG DIPUTAR",
                        color = PlayerForeground,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp
                        ),
                        modifier = Modifier.clip(pill)
                            .background(PlayerBackground.copy(alpha = 0.72f))
                            .border(1.dp, PlayerForeground.copy(alpha = 0.3f), pill)
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            // 3. Judul, artis, tombol: satu baris yang berpindah dari bawah sampul ke header,
            //    dan saat kartu ditutup meluncur ke posisi teks mini player. Berada di luar
            //    wrapper pemudar supaya tetap terlihat sampai tiba di mini player.
            if (expansion() < 0.5f) MorphingTitleRow(
                expansion = expansion,
                song = song,
                isFavorite = isFavorite,
                morph = { morphProgress },
                coverCenterPx = coverCenterPx,
                headerCenterPx = headerCenterPx,
                rowHeight = rowHeight,
                isReady = fullControlsHeightPx > 0,
                onToggleFavorite = onToggleFavorite,
                onOpenAddToPlaylist = onOpenAddToPlaylist,
                artistTint = backdrop?.accent?.let { lerpColor(Color.White, it, 0.35f) } ?: Color.White,
                onNavigateToArtist = onNavigateToArtist
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = ((expansion() - 0.1f) / 0.4f).coerceIn(0f, 1f) }
            ) {
                // 4. Panel kontrol: SATU saja, diam di tempat saat transisi sampul <-> lirik
                AnimatedVisibility(
                    visible = !showLyrics || isControlsVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    // Tanpa kotak, tanpa bingkai. Latar panel menyatu dengan latar layar:
                    //  - mode sampul: cahaya buram dari sampul (glow) yang memudar ke atas
                    //  - mode lirik/antrean: warna latar polos + pemudar halus di tepi atas,
                    //    supaya teks yang menggulir tidak terpotong tajam
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { size ->
                                if (size.height > 0) {
                                    currentControlsHeightPx = size.height
                                    if (!showLyrics || isProgressBarVisible) {
                                        fullControlsHeightPx = size.height
                                    }
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 8.dp)
                        ) {
                            if (mainScreen) {
                                MainPlayerTitle(
                                    song = song,
                                    isFavorite = isFavorite,
                                    isShuffle = isShuffle,
                                    repeatMode = repeatMode,
                                    onToggleFavorite = onToggleFavorite,
                                    onToggleShuffle = onToggleShuffle,
                                    onChangeRepeatMode = onChangeRepeatMode,
                                    onOpenMenu = onOpenAddToPlaylist,
                                    onNavigateToArtist = onNavigateToArtist
                                )
                                Spacer(Modifier.height(if (compact) 4.dp else 12.dp))
                            }
                            PlayerPlaybackControls(
                                mainScreen = mainScreen,
                                compact = compact,
                                song = song,
                                progress = progress,
                                isProgressBarVisible = !showLyrics || isProgressBarVisible,
                                isPlaying = isPlaying,
                                isBuffering = isBuffering,
                                isLyricsEnabled = isLyricsEnabled,
                                showLyrics = showLyrics,
                                showQueue = showQueue,
                                isTogetherConnected = isTogetherConnected,
                                onSeek = onSeek,
                                onTogglePlayPause = onTogglePlayPause,
                                onPrevious = onPrevious,
                                onNext = onNext,
                                onToggleLyrics = toggleLyrics,
                                onOpenTogether = { showTogetherSheet = true },
                                onOpenQueue = toggleQueue,
                                onInteraction = { interactionTrigger++ }
                            )
                        }
                    }
                }
            }
        }

        if (overlayVideoAktif) {
            VideoLayarPenuh(
                rasio = rasio,
                isPlaying = isPlaying,
                progress = progress,
                tinggiVideoDipilih = tinggiVideoDipilih,
                tinggiVideo = tinggiVideo,
                onPilihKualitasVideo = onPilihKualitasVideo,
                onTogglePlayPause = onTogglePlayPause,
                onSeek = onSeek,
                onPasang = onPasangLayarVideo,
                onLepas = onLepasLayarVideo,
                onClose = { layarPenuh = false }
            )
        }

        if (showTogetherSheet) {
            ListenTogetherSheet(
                onDismiss = { showTogetherSheet = false },
                onOpenTogether = onOpenTogether,
                onOpenSettings = onOpenSettings
            )
        }
    }
}

private tailrec fun Context.aktivitasVideo(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.aktivitasVideo()
    else -> null
}

@Composable
private fun VideoLayarPenuh(
    rasio: Float,
    isPlaying: Boolean,
    progress: Float,
    tinggiVideoDipilih: Int,
    tinggiVideo: Int,
    onPilihKualitasVideo: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onPasang: (SurfaceView) -> Unit,
    onLepas: (SurfaceView) -> Unit,
    onClose: () -> Unit
) {
    val activity = LocalContext.current.aktivitasVideo()
    DisposableEffect(activity) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(onBack = onClose)
        val view = LocalView.current
        val dialogWindow = (view.parent as? DialogWindowProvider)?.window
        DisposableEffect(activity, dialogWindow) {
            val bars = WindowInsetsCompat.Type.systemBars()
            val controllers = listOfNotNull(activity?.window, dialogWindow).map { window ->
                WindowInsetsControllerCompat(window, window.decorView)
            }
            val previousBehaviors = controllers.map { it.systemBarsBehavior }
            controllers.forEach {
                it.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(bars)
            }
            onDispose {
                controllers.zip(previousBehaviors).forEach { (controller, behavior) ->
                    controller.systemBarsBehavior = behavior
                    controller.show(bars)
                }
            }
        }

        var kontrolTampil by remember { mutableStateOf(true) }
        var interaksi by remember { mutableIntStateOf(0) }
        var progresGeser by remember { mutableStateOf<Float?>(null) }
        var menuKualitasTerbuka by remember { mutableStateOf(false) }
        LaunchedEffect(kontrolTampil, interaksi, progresGeser != null, menuKualitasTerbuka) {
            if (kontrolTampil && progresGeser == null && !menuKualitasTerbuka) {
                delay(3000)
                kontrolTampil = false
            }
        }

        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            PermukaanVideo(rasio, onPasang, onLepas)
            Box(
                Modifier.matchParentSize().clickable(
                    onClickLabel = if (kontrolTampil) "Sembunyikan kontrol" else "Tampilkan kontrol"
                ) { kontrolTampil = !kontrolTampil }
            )
            if (kontrolTampil) {
                Row(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { interaksi++; onTogglePlayPause() }) {
                        Icon(
                            if (isPlaying) AppIcons.Pause else AppIcons.Play,
                            contentDescription = if (isPlaying) "Jeda" else "Putar",
                            tint = Color.White
                        )
                    }
                    Slider(
                        value = progresGeser ?: progress.coerceIn(0f, 1f),
                        onValueChange = { progresGeser = it },
                        onValueChangeFinished = {
                            progresGeser?.let(onSeek)
                            progresGeser = null
                            interaksi++
                        },
                        modifier = Modifier.weight(1f).semantics { contentDescription = "Progres pemutaran" }
                    )
                    MenuKualitasVideo(
                        tinggiVideoDipilih, tinggiVideo, onPilihKualitasVideo,
                        onUbahTerbuka = { menuKualitasTerbuka = it }
                    )
                    IkonLayarPenuh(keluar = true, onClick = onClose)
                }
            }
        }
    }
}

@Composable
private fun MenuKualitasVideo(
    dipilih: Int,
    aktual: Int,
    onPilih: (Int) -> Unit,
    onUbahTerbuka: (Boolean) -> Unit = {}
) {
    var terbuka by remember { mutableStateOf(false) }
    fun ubahTerbuka(nilai: Boolean) {
        terbuka = nilai
        onUbahTerbuka(nilai)
    }

    Box {
        TextButton(
            onClick = { ubahTerbuka(true) },
            modifier = Modifier.semantics { contentDescription = "Kualitas video" }
        ) {
            Text(
                labelKualitasAktual(dipilih, aktual),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall
            )
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { ubahTerbuka(false) }) {
            DAFTAR_TINGGI_VIDEO.forEach { tinggi ->
                DropdownMenuItem(
                    text = { Text(labelKualitas(tinggi)) },
                    trailingIcon = if (tinggi == dipilih) {
                        { Icon(AppIcons.Check, contentDescription = "Dipilih") }
                    } else null,
                    onClick = {
                        ubahTerbuka(false)
                        onPilih(tinggi)
                    }
                )
            }
        }
    }
}

@Composable
private fun PermukaanVideo(
    rasio: Float,
    onPasang: (SurfaceView) -> Unit,
    onLepas: (SurfaceView) -> Unit
) {
    val context = LocalContext.current
    val surface = remember(context) { SurfaceView(context) }
    val lepasTerbaru by androidx.compose.runtime.rememberUpdatedState(onLepas)
    AndroidView(factory = { surface }, modifier = Modifier.aspectRatio(rasio))
    DisposableEffect(surface) {
        onPasang(surface)
        onDispose { lepasTerbaru(surface) }
    }
}

@Composable
private fun IkonLayarPenuh(keluar: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = if (keluar) "Keluar layar penuh" else "Layar penuh"
    IconButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label }
    ) {
        Canvas(Modifier.size(24.dp)) {
            val tepi = size.width * if (keluar) 0.39f else 0.15f
            val panjang = size.width * 0.24f
            val arah = if (keluar) -1 else 1
            for (x in listOf(1, -1)) for (y in listOf(1, -1)) {
                val sudut = Offset(
                    if (x == 1) tepi else size.width - tepi,
                    if (y == 1) tepi else size.height - tepi
                )
                drawLine(Color.White, sudut, sudut + Offset(x * arah * panjang, 0f), 2.dp.toPx())
                drawLine(Color.White, sudut, sudut + Offset(0f, y * arah * panjang), 2.dp.toPx())
            }
        }
    }
}

/**
 * Baris judul + artis + tombol (menu, favorit) yang berpindah dari bawah sampul (mode sampul)
 * ke header (mode lirik) mengikuti nilai morph 0..1. Sampul kecil muncul di kiri saat mendekati 1.
 */
@Composable
private fun MorphingTitleRow(
    expansion: () -> Float,
    song: Song,
    isFavorite: Boolean,
    morph: () -> Float,
    coverCenterPx: Float,
    headerCenterPx: Float,
    rowHeight: Dp,
    isReady: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenAddToPlaylist: () -> Unit,
    artistTint: Color,
    onNavigateToArtist: (String) -> Unit
) {
    val t = morph()
    // c: 0f = kartu penuh, 1f = sudah menjadi mini player
    val c = (1f - expansion()).coerceIn(0f, 1f)
    val baseSide = lerp(24f, 20f, t)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .offset {
                val base = lerp(coverCenterPx, headerCenterPx, morph())
                // Pusat teks mini player = 28dp dari atas kartu saat sudah turun penuh
                val center = lerp(base, 28.dp.toPx(), c)
                IntOffset(0, (center - rowHeight.toPx() / 2f).roundToInt())
            }
            .graphicsLayer {
                // Memudar di akhir, bergantian dengan teks mini player yang muncul
                alpha = if (isReady) (expansion() / 0.3f).coerceIn(0f, 1f) else 0f
            }
            .padding(
                start = lerp(baseSide, 76f, c).dp,
                end = lerp(baseSide, 72f, c).dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (t > 0.01f && c < 0.99f) {
            AlbumArt(
                song = song,
                modifier = Modifier
                    .width(lerp(0f, 48f, t * (1f - c)).dp)
                    .height(48.dp)
                    .graphicsLayer { alpha = t * (1f - c) },
                shape = RoundedCornerShape(8.dp),
                sizeDp = 48.dp,
                customSizePx = 150
            )
            Spacer(modifier = Modifier.width(lerp(0f, 12f, t * (1f - c)).dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = lerp(lerp(23f, 18f, t), 14f, c).sp,
                    fontWeight = FontWeight(lerp(700f, 500f, c).roundToInt()),
                    letterSpacing = (-0.4).sp,
                    color = TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Artis memudar dan tingginya menyusut ke nol saat menjadi satu baris di mini player
            Column(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val h = (placeable.height * (1f - c)).roundToInt()
                        layout(placeable.width, h) { placeable.place(0, 0) }
                    }
                    .clipToBounds()
                    .graphicsLayer { alpha = (1f - c * 1.6f).coerceIn(0f, 1f) }
            ) {
                Spacer(modifier = Modifier.height(lerp(4f, 0f, t).dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = lerp(16f, 14f, t).sp,
                        fontWeight = FontWeight.Medium,
                        color = artistTint.copy(alpha = 0.75f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(enabled = song.artistBrowseId != null) {
                        song.artistBrowseId?.let { onNavigateToArtist(it) }
                    }
                )
            }
        }

        // Tombol favorit & menu: favorit berupa glyph polos, menu memakai lingkaran tipis
        // (pola BitChord). Keduanya memudar dan menyusut saat menjadi mini player.
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val w = (placeable.width * (1f - c)).roundToInt()
                    layout(w, placeable.height) { placeable.place(0, 0) }
                }
                .clipToBounds()
                .graphicsLayer { alpha = (1f - c * 2.5f).coerceIn(0f, 1f) }
        ) {
            BouncyIconButton(
                icon = if (isFavorite) AppIcons.FavoriteFilled else AppIcons.Favorite,
                contentDescription = "Favorit",
                tint = if (isFavorite) Color.White else Color.White.copy(alpha = 0.75f),
                onClick = onToggleFavorite,
                iconSize = 24.dp,
                minTouchSize = 40.dp
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { onOpenAddToPlaylist() })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "•••",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.labelLarge.copy(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.35f),
                                offset = Offset(0f, 1f),
                                blurRadius = 2f
                            )
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MainPlayerTitle(
    song: Song,
    isFavorite: Boolean,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onChangeRepeatMode: () -> Unit,
    onOpenMenu: () -> Unit,
    onNavigateToArtist: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = song.title,
                color = PlayerForeground,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = PlayerSecondary,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(enabled = song.artistBrowseId != null) {
                    song.artistBrowseId?.let(onNavigateToArtist)
                }
            )
        }
        Box {
            var menuTerbuka by remember { mutableStateOf(false) }
            IconButton(
                onClick = { menuTerbuka = true },
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .background(PlayerSurface).border(1.dp, PlayerOutline, CircleShape)
            ) {
                Icon(
                    IkonPemutar.TitikTiga,
                    contentDescription = "Menu lagu",
                    tint = PlayerForeground,
                    modifier = Modifier.size(24.dp)
                )
            }
            DropdownMenu(expanded = menuTerbuka, onDismissRequest = { menuTerbuka = false }) {
                DropdownMenuItem(
                    text = { Text("Acak") },
                    leadingIcon = { Icon(AppIcons.Shuffle, contentDescription = null) },
                    trailingIcon = { Text(if (isShuffle) "Aktif" else "Nonaktif") },
                    onClick = onToggleShuffle
                )
                DropdownMenuItem(
                    text = { Text("Ulangi") },
                    leadingIcon = { Icon(AppIcons.Repeat, contentDescription = null) },
                    trailingIcon = {
                        Text(when (repeatMode) {
                            RepeatMode.OFF -> "Nonaktif"
                            RepeatMode.ALL -> "Semua lagu"
                            RepeatMode.ONE -> "Satu lagu"
                        })
                    },
                    onClick = onChangeRepeatMode
                )
                DropdownMenuItem(
                    text = { Text(if (isFavorite) "Batal suka" else "Suka") },
                    leadingIcon = {
                        Icon(
                            if (isFavorite) AppIcons.FavoriteFilled else AppIcons.Favorite,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        menuTerbuka = false
                        onToggleFavorite()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Opsi lagu lainnya") },
                    onClick = {
                        menuTerbuka = false
                        onOpenMenu()
                    }
                )
            }
        }
    }
}

@Composable
private fun CustomProgressBar(
    mainScreen: Boolean,
    progress: Float,
    songDurationMs: Long,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    val activeProgress = if (isDragging) dragProgress else progress.coerceIn(0f, 1f)

    val trackHeight by animateDpAsState(
        targetValue = if (!mainScreen && isDragging) 10.dp else 5.dp,
        animationSpec = tween(durationMillis = 120),
        label = "progress_track_height"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { offset ->
                            isDragging = true
                            dragProgress = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val released = tryAwaitRelease()
                            if (released) {
                                onSeek(dragProgress)
                            }
                            isDragging = false
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragProgress = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onSeek(dragProgress)
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragProgress = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val widthPx = constraints.maxWidth.toFloat()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (mainScreen) PlayerOutline else Color.White.copy(alpha = 0.25f))
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth(activeProgress)
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (mainScreen) PlayerForeground else Color.White.copy(alpha = 0.92f))
            )

            if (mainScreen || isDragging) {
                val thumbSize = if (mainScreen) 14.dp else 10.dp
                Box(
                    modifier = Modifier
                        .offset { IntOffset((widthPx * activeProgress - thumbSize.toPx() / 2).roundToInt(), 0) }
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(if (mainScreen) PlayerForeground else Color.White)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val currentMs = (activeProgress * songDurationMs).toLong().coerceAtLeast(0L)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDurasi(currentMs),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = if (mainScreen) PlayerSecondary else Color.White.copy(alpha = 0.85f),
                    fontFeatureSettings = if (mainScreen) "tnum" else null
                )
            )
            Text(
                text = "-" + formatDurasi((songDurationMs - currentMs).coerceAtLeast(0L)),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = if (mainScreen) PlayerSecondary else Color.White.copy(alpha = 0.85f),
                    fontFeatureSettings = if (mainScreen) "tnum" else null
                )
            )
        }
    }
}

@Composable
private fun DeviceVolumeRow(modifier: Modifier = Modifier, mainScreen: Boolean = false) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    } ?: return

    val maxVolume = remember(audioManager) {
        audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    var volume by remember(audioManager) {
        mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
    }

    // Ikuti perubahan volume dari tombol fisik / panel sistem
    DisposableEffect(context, audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter("android.media.VOLUME_CHANGED_ACTION"),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = AppIcons.VolumeDown,
            contentDescription = "Volume",
            tint = if (mainScreen) PlayerSecondary else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(18.dp)
        )
        Slider(
            value = volume.toFloat() / maxVolume,
            onValueChange = { value ->
                val target = (value * maxVolume).roundToInt().coerceIn(0, maxVolume)
                if (target != volume) {
                    volume = target
                    runCatching {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                    }
                }
            },
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = if (mainScreen) PlayerSecondary else Color.White,
                activeTrackColor = if (mainScreen) PlayerSecondary else Color.White,
                inactiveTrackColor = if (mainScreen) PlayerOutline else Color.White.copy(alpha = 0.3f)
            )
        )
        Icon(
            imageVector = AppIcons.VolumeUp,
            contentDescription = "Volume maksimal",
            tint = if (mainScreen) PlayerSecondary else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun BigPlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mainScreen: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 400f
        ),
        label = "big_play_scale"
    )

    val buttonTint = if (mainScreen) PlayerBackground else Color.White
    Box(
        modifier = modifier
            .size(if (mainScreen) 76.dp else 72.dp)
            .scale(scale)
            .then(if (mainScreen) Modifier.clip(CircleShape).background(PlayerForeground) else Modifier)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (isBuffering) {
            CircularProgressIndicator(
                modifier = Modifier.size(34.dp),
                color = buttonTint,
                strokeWidth = 2.5.dp
            )
        } else {
            Icon(
                imageVector = if (mainScreen) {
                    if (isPlaying) IkonPemutar.Jeda else IkonPemutar.Putar
                } else {
                    if (isPlaying) AppIcons.Pause else AppIcons.Play
                },
                contentDescription = if (isPlaying) "Jeda" else "Putar",
                tint = buttonTint,
                modifier = Modifier.size(if (mainScreen) 38.dp else 46.dp)
            )
        }
    }
}

@Composable
private fun BouncyIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    minTouchSize: androidx.compose.ui.unit.Dp = 48.dp
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.80f else 1f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 400f
        ),
        label = "icon_btn_scale"
    )

    Box(
        modifier = modifier
            .sizeIn(minWidth = minTouchSize, minHeight = minTouchSize)
            .scale(scale)
            .semantics { role = Role.Button }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

private enum class PlayerGlyph { Lyrics, Output, Queue }

@Composable
private fun PlayerGlyphButton(
    kind: PlayerGlyph,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) Color.White.copy(alpha = 0.2f) else Color.Transparent)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val c = Color.White.copy(alpha = if (active) 1f else 0.82f)
            when (kind) {
                PlayerGlyph.Lyrics -> {
                    drawRoundRect(
                        color = c,
                        topLeft = Offset(size.width * 0.08f, size.height * 0.12f),
                        size = Size(size.width * 0.84f, size.height * 0.62f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.18f)
                    )
                    val tail = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.25f, size.height * 0.70f)
                        lineTo(size.width * 0.20f, size.height * 0.94f)
                        lineTo(size.width * 0.45f, size.height * 0.72f)
                        close()
                    }
                    drawPath(tail, c)
                    drawCircle(Color.Black.copy(alpha = 0.65f), size.width * 0.045f, Offset(size.width * 0.34f, size.height * 0.43f))
                    drawCircle(Color.Black.copy(alpha = 0.65f), size.width * 0.045f, Offset(size.width * 0.50f, size.height * 0.43f))
                    drawCircle(Color.Black.copy(alpha = 0.65f), size.width * 0.045f, Offset(size.width * 0.66f, size.height * 0.43f))
                }
                PlayerGlyph.Output -> {
                    drawCircle(c, size.width * 0.14f, Offset(size.width * 0.5f, size.height * 0.78f))
                    drawLine(c, Offset(size.width * 0.5f, size.height * 0.64f), Offset(size.width * 0.5f, size.height * 0.22f), strokeWidth = size.width * 0.10f)
                    drawArc(c, 205f, 130f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(size.width * 0.085f), topLeft = Offset(size.width * 0.18f, size.height * 0.02f), size = Size(size.width * 0.64f, size.height * 0.64f))
                    drawArc(c, 220f, 100f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(size.width * 0.085f), topLeft = Offset(size.width * 0.30f, size.height * 0.14f), size = Size(size.width * 0.40f, size.height * 0.40f))
                }
                PlayerGlyph.Queue -> {
                    val dotX = size.width * 0.16f
                    val lineStart = size.width * 0.34f
                    for (i in 0..2) {
                        val y = size.height * (0.25f + i * 0.25f)
                        drawCircle(c, size.width * 0.055f, Offset(dotX, y))
                        drawRoundRect(c, Offset(lineStart, y - size.width * 0.045f), Size(size.width * 0.52f, size.width * 0.09f), androidx.compose.ui.geometry.CornerRadius(size.width * 0.045f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerPlaybackControls(
    mainScreen: Boolean,
    compact: Boolean,
    song: Song,
    progress: Float,
    isProgressBarVisible: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLyricsEnabled: Boolean,
    showLyrics: Boolean,
    showQueue: Boolean,
    isTogetherConnected: Boolean,
    onSeek: (Float) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenTogether: () -> Unit,
    onOpenQueue: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Progress Bar
    AnimatedVisibility(
        visible = isProgressBarVisible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        CustomProgressBar(
            mainScreen = mainScreen,
            progress = progress,
            songDurationMs = song.durationMs,
            onSeek = {
                onSeek(it)
                onInteraction()
            }
        )
    }

    Spacer(Modifier.height(if (mainScreen && compact) 8.dp else 16.dp))

    // ── Baris Kontrol Utama ala BitChord: hanya prev / play / next, glyph polos ──
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (mainScreen) Arrangement.spacedBy(44.dp, Alignment.CenterHorizontally)
            else Arrangement.SpaceEvenly
    ) {
        BouncyIconButton(
            icon = if (mainScreen) IkonPemutar.Sebelumnya else AppIcons.SkipPrevious,
            contentDescription = "Sebelumnya",
            tint = if (mainScreen) PlayerForeground else Color.White.copy(alpha = 0.9f),
            iconSize = if (mainScreen) 34.dp else 36.dp,
            minTouchSize = if (mainScreen) 48.dp else 56.dp,
            modifier = if (mainScreen) Modifier else Modifier.weight(1f),
            onClick = onPrevious
        )

        BigPlayPauseButton(
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            onClick = onTogglePlayPause,
            modifier = if (mainScreen) Modifier else Modifier.weight(1f),
            mainScreen = mainScreen
        )

        BouncyIconButton(
            icon = if (mainScreen) IkonPemutar.Berikutnya else AppIcons.SkipNext,
            contentDescription = "Berikutnya",
            tint = if (mainScreen) PlayerForeground else Color.White.copy(alpha = 0.9f),
            iconSize = if (mainScreen) 34.dp else 36.dp,
            minTouchSize = if (mainScreen) 48.dp else 56.dp,
            modifier = if (mainScreen) Modifier else Modifier.weight(1f),
            onClick = onNext
        )
    }

    if (mainScreen) {
        Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
        PlayerActionPill(isLyricsEnabled, isTogetherConnected, onToggleLyrics, onOpenTogether, onOpenQueue)
        return
    }

    Spacer(modifier = Modifier.height(18.dp))

    // ── Volume perangkat (mengikuti BitChord) ──
    DeviceVolumeRow()

    Spacer(modifier = Modifier.height(14.dp))

    // ── Baris ikon sekunder: glyph putih tipis, sebaris rata ──
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        if (isLyricsEnabled) {
            PlayerGlyphButton(
                kind = PlayerGlyph.Lyrics,
                contentDescription = "Lirik",
                active = showLyrics,
                onClick = onToggleLyrics
            )
        }

        PlayerGlyphButton(
            kind = PlayerGlyph.Output,
            contentDescription = "Output audio",
            active = false,
            onClick = {}
        )

        PlayerGlyphButton(
            kind = PlayerGlyph.Queue,
            contentDescription = "Antrean",
            active = showQueue,
            onClick = onOpenQueue
        )
    }

    Spacer(modifier = Modifier.height(4.dp))

    Text(
        text = "Di ponsel ini",
        fontSize = 12.sp,
        color = Color.White.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun PlayerSheet(
    song: Song,
    topInset: Dp,
    isPlaying: Boolean,
    isBuffering: Boolean,
    showLyrics: Boolean,
    showQueue: Boolean,
    isLyricsEnabled: Boolean,
    isTogetherConnected: Boolean,
    controlsVisible: Boolean,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenTogether: () -> Unit,
    onToggleQueue: () -> Unit,
    onNavigateToArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(300.dp)) {
            AlbumArt(song, Modifier.fillMaxSize(), RoundedCornerShape(0.dp), sizeDp = 300.dp)
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                listOf(PlayerBackground.copy(alpha = 0.5f), PlayerBackground)
            )))
        }
        val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        Column(
            Modifier.fillMaxSize().padding(top = topInset)
                .shadow(12.dp, shape, clip = false).clip(shape).navigationBarsPadding()
                .background(PlayerBackground).border(1.dp, PlayerOutline, shape)
        ) {
            Box(
                Modifier.align(Alignment.CenterHorizontally).size(width = 72.dp, height = 32.dp)
                    .pointerInput(onClose) {
                        var drag = 0f
                        detectVerticalDragGestures(
                            onDragStart = { drag = 0f },
                            onVerticalDrag = { change, delta -> change.consume(); drag += delta },
                            onDragEnd = { if (drag >= 24.dp.toPx()) onClose() }
                        )
                    }
                    .clickable(role = Role.Button, onClickLabel = "Tutup panel", onClick = onClose)
                    .semantics { contentDescription = "Tutup panel" }
                    .padding(top = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(Modifier.size(width = 44.dp, height = 5.dp).background(PlayerForeground, CircleShape))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                AlbumArt(song, Modifier.size(56.dp), RoundedCornerShape(12.dp), sizeDp = 56.dp)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(song.title, color = PlayerForeground, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artist, color = PlayerSecondary, fontSize = 14.sp,
                        fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(enabled = song.artistBrowseId != null) {
                            song.artistBrowseId?.let(onNavigateToArtist)
                        })
                }
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(44.dp).background(PlayerForeground, CircleShape))
                    IconButton(onClick = onTogglePlayPause) {
                        if (isBuffering) {
                            CircularProgressIndicator(Modifier.size(22.dp), color = PlayerBackground, strokeWidth = 2.dp)
                        } else {
                            Icon(if (isPlaying) IkonPemutar.Jeda else IkonPemutar.Putar,
                                contentDescription = if (isPlaying) "Jeda" else "Putar",
                                tint = PlayerBackground, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp).clipToBounds()) {
                content()
                if (showQueue) Box(Modifier.matchParentSize().panelContentFade())
            }
            AnimatedVisibility(visible = controlsVisible, enter = fadeIn(), exit = fadeOut()) {
                PlayerActionPill(isLyricsEnabled, isTogetherConnected, onToggleLyrics, onOpenTogether,
                    onToggleQueue, Modifier.fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 28.dp),
                    lyricsSelected = showLyrics, queueSelected = showQueue)
            }
        }
    }
}

@Composable
private fun PlayerActionPill(
    isLyricsEnabled: Boolean,
    isTogetherConnected: Boolean,
    onToggleLyrics: () -> Unit,
    onOpenTogether: () -> Unit,
    onToggleQueue: () -> Unit,
    modifier: Modifier = Modifier,
    lyricsSelected: Boolean = false,
    queueSelected: Boolean = false
) {
    val pill = RoundedCornerShape(34.dp)
    Row(modifier.fillMaxWidth().height(64.dp).clip(pill)
        .background(PlayerSurface).border(1.dp, PlayerOutline, pill)
        .padding(if (lyricsSelected || queueSelected) 8.dp else 0.dp)) {
        PlayerPanelAction("Lirik", IkonPemutar.Lirik, Modifier.weight(1f),
            enabled = isLyricsEnabled, selected = lyricsSelected, onClick = onToggleLyrics)
        PlayerPanelAction("Bareng", IkonPemutar.Bareng, Modifier.weight(1f),
            active = isTogetherConnected, onClick = onOpenTogether)
        PlayerPanelAction("Antrean", IkonPemutar.Antrean, Modifier.weight(1f),
            selected = queueSelected, onClick = onToggleQueue)
    }
}

@Composable
private fun PlayerPanelAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val tint = when {
        selected -> PlayerBackground
        !enabled -> PlayerSecondary.copy(alpha = 0.55f)
        active -> PlayerForeground
        else -> PlayerSecondary
    }
    Column(
        modifier = modifier.fillMaxHeight()
            .then(if (selected) Modifier.background(PlayerForeground, RoundedCornerShape(26.dp)) else Modifier)
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, color = tint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

private const val LYRIC_ANCHOR_FRACTION = 0.35f

private fun calculateLineProgress(globalProgress: Float, index: Int): Float {
    if (index >= 12) return 1f
    val startFrac = index * 0.05f
    val durationFrac = 0.45f
    val raw = ((globalProgress - startFrac) / durationFrac).coerceIn(0f, 1f)
    return FastOutSlowInEasing.transform(raw)
}

@Composable
private fun LyricsArea(
    song: Song,
    lyricsState: LyricsUiState,
    currentPositionMs: Long,
    showLyrics: Boolean,
    animationsEnabled: Boolean,
    onToggleControls: () -> Unit,
    onSeekToPosition: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LyricsContent(
        song = song,
        lyricsState = lyricsState,
        currentPositionMs = currentPositionMs,
        showLyrics = showLyrics,
        animationsEnabled = animationsEnabled,
        onToggleControls = onToggleControls,
        onSeekToPosition = onSeekToPosition,
        modifier = modifier
    )
}

@Composable
private fun LyricsContent(
    song: Song,
    lyricsState: LyricsUiState,
    currentPositionMs: Long,
    showLyrics: Boolean,
    animationsEnabled: Boolean,
    onToggleControls: () -> Unit,
    onSeekToPosition: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val animProgress = remember { Animatable(0f) }
    var isAnimationFinished by remember { mutableStateOf(!animationsEnabled) }
    val hasLyrics = lyricsState is LyricsUiState.Synced || lyricsState is LyricsUiState.Plain
    val view = LocalView.current
    DisposableEffect(showLyrics) {
        view.keepScreenOn = showLyrics
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(showLyrics, song.id, hasLyrics, animationsEnabled) {
        if (!showLyrics || !animationsEnabled || !hasLyrics) {
            animProgress.snapTo(1f)
            isAnimationFinished = true
        } else {
            isAnimationFinished = false
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )
            isAnimationFinished = true
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onToggleControls() }
                )
            }
    ) {
        when (lyricsState) {
            is LyricsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = Accent,
                        strokeWidth = 2.5.dp
                    )
                }
            }
            is LyricsUiState.NotFound -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Lirik tidak ditemukan",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                color = TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sudah dicari di semua sumber lirik",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                color = TextSecondary.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
            is LyricsUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Text(
                            text = "Lirik gagal dimuat",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                color = TextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lyricsState.message + " Putar ulang lagu untuk mencoba lagi.",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                color = TextSecondary.copy(alpha = 0.7f)
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            is LyricsUiState.Instrumental -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Lagu instrumental",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            color = TextSecondary
                        )
                    )
                }
            }
            is LyricsUiState.Plain -> {
                val scrollState = rememberScrollState()
                val plainLines = remember(lyricsState.text) { lyricsState.text.lines() }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val bottomPadding = (maxHeight * 0.4f).coerceAtLeast(64.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .panelContentFade()
                            .verticalScroll(scrollState)
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = 28.dp,
                                bottom = bottomPadding
                            ),
                        verticalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        plainLines.forEachIndexed { index, lineText ->
                            val lineModifier = if (!isAnimationFinished && index < 12) {
                                val lineProgress = calculateLineProgress(animProgress.value, index)
                                Modifier.graphicsLayer {
                                    translationY = 36.dp.toPx() * (1f - lineProgress)
                                    alpha = lineProgress
                                }
                            } else {
                                Modifier
                            }
                            Text(
                                text = if (lineText.isEmpty()) " " else lineText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 22.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PlayerForeground
                                ),
                                modifier = lineModifier.fillMaxWidth()
                            )
                        }
                    }
                    LyricsSourcePill(
                        text = if (lyricsState.source.isNotBlank()) {
                            "Sumber: ${lyricsState.source} · Lirik biasa (tidak tersinkron)"
                        } else {
                            "Lirik tidak tersinkron"
                        },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }
            }
            is LyricsUiState.Synced -> {
                val lines = lyricsState.lines
                val listState = rememberLazyListState()

                val activeIndex = remember(currentPositionMs, lines) {
                    val idx = lines.indexOfLast { it.timeMs <= currentPositionMs }
                    if (idx == -1) 0 else idx
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val anchorOffsetDp = maxHeight * LYRIC_ANCHOR_FRACTION
                    val bottomPaddingDp = maxHeight - anchorOffsetDp

                    // FIX: Hapus scrollOffset karena contentPadding sudah menggeser posisi awal
                    LaunchedEffect(activeIndex) {
                        if (lines.isNotEmpty() && activeIndex in lines.indices) {
                            listState.animateScrollToItem(
                                index = activeIndex
                            )
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().panelContentFade(),
                        contentPadding = PaddingValues(
                            top = anchorOffsetDp,
                            bottom = bottomPaddingDp,
                            start = 24.dp,
                            end = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        itemsIndexed(lines) { index, line ->
                            val lineModifier = if (!isAnimationFinished && index < 12) {
                                val lineProgress = calculateLineProgress(animProgress.value, index)
                                Modifier.graphicsLayer {
                                    translationY = 36.dp.toPx() * (1f - lineProgress)
                                    alpha = lineProgress
                                }
                            } else {
                                Modifier
                            }
                            LyricLine(
                                line = line,
                                distance = kotlin.math.abs(index - activeIndex),
                                index = index,
                                onClick = { onSeekToPosition(line.timeMs) },
                                modifier = lineModifier
                            )
                        }
                    }

                    LyricsSourcePill(
                        text = if (lyricsState.source.isNotBlank()) {
                            "Sumber: ${lyricsState.source} • Tersinkron"
                        } else {
                            "Tersinkron"
                        },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }
            }
        }
    }
}

private fun Modifier.panelContentFade() = drawWithContent {
    drawContent()
    val top = 60.dp.toPx().coerceAtMost(size.height / 2f)
    val bottom = 80.dp.toPx().coerceAtMost(size.height / 2f)
    if (top > 0f) {
        drawRect(
            Brush.verticalGradient(listOf(PlayerBackground, Color.Transparent), endY = top),
            size = Size(size.width, top)
        )
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, PlayerBackground), startY = size.height - bottom),
            topLeft = Offset(0f, size.height - bottom),
            size = Size(size.width, bottom)
        )
    }
}

@Composable
private fun LyricsSourcePill(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = PlayerSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
            .background(PlayerSurface, CircleShape).border(1.dp, PlayerOutline, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
private fun LyricLine(
    line: LyricLine,
    distance: Int,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor by animateColorAsState(
        targetValue = when (distance) {
            0 -> PlayerForeground
            1 -> Color(0xFF6B6B73)
            2 -> Color(0xFF3F3F46)
            else -> PlayerOutline
        },
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 400f
        ),
        label = "lyric_color_$index"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = line.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.SansSerif,
                fontSize = if (distance == 0) 30.sp else 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                color = textColor,
                lineHeight = if (distance == 0) 39.sp else 28.sp
            )
        )
        line.background?.takeIf { it.isNotBlank() }?.let { background ->
            Text(
                text = background,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor.copy(alpha = 0.65f),
                    lineHeight = 24.sp
                )
            )
        }
    }
}