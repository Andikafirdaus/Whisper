package com.example.whisper.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.view.WindowInsetsControllerCompat
import com.example.whisper.R
import com.example.whisper.data.model.LyricsUiState
import com.example.whisper.data.model.Song
import com.example.whisper.data.remote.DAFTAR_TINGGI_VIDEO
import com.example.whisper.data.remote.labelKualitas
import com.example.whisper.data.remote.labelKualitasAktual
import com.example.whisper.teman.TemanViewModel
import com.example.whisper.together.UndanganViewModel
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherStatus
import com.example.whisper.ui.components.AlbumArt
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.IkonPemutar
import com.example.whisper.ui.components.QueueContent
import com.example.whisper.ui.components.TogetherContent
import com.example.whisper.ui.player.PlayerPanel
import com.example.whisper.ui.player.activeLyricIndex
import com.example.whisper.ui.player.rasioVideo
import com.example.whisper.ui.player.tampilkanVideo
import com.example.whisper.ui.theme.DarkAppColors
import com.example.whisper.ui.theme.LocalAppColors
import com.example.whisper.utils.formatDurasi
import com.example.whisper.viewmodels.PlayerProgressState
import com.example.whisper.viewmodels.RepeatMode
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val PlayerBackground = Color(0xFF0B0B0F)
private val PlayerForeground = Color(0xFFF5F5F7)
private val PlayerSecondary = Color(0xFFA1A1A9)
private val PlayerSurface = Color(0xFF1C1C21)
private val PlayerOutline = Color(0xFF2C2C32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerScreen(
    song: Song,
    isPlaying: Boolean,
    playbackProgress: StateFlow<PlayerProgressState>,
    lyricsState: LyricsUiState = LyricsUiState.Loading,
    isBuffering: Boolean = false,
    isLyricsEnabled: Boolean = true,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    isFavorite: Boolean = false,
    queue: List<Song> = emptyList(),
    isRadioQueue: Boolean = false,
    queueIndex: Int,
    isAutoRadioEnabled: Boolean,
    autoMixEnabled: Boolean,
    onToggleAutoRadio: () -> Unit,
    onToggleAutoMix: () -> Unit,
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
    onRemoveFromQueue: (Int, Song) -> Boolean,
    onMoveInQueue: (Int, List<Song>, Int, Int, (Boolean) -> Unit) -> Unit,
    onClearQueue: () -> Unit = {},
    onOpenAddToPlaylist: () -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    temanViewModel: TemanViewModel,
    undanganViewModel: UndanganViewModel,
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

        var panel by rememberSaveable { mutableStateOf(PlayerPanel.Cover) }
        fun select(next: PlayerPanel) {
            panel = panel.toggle(next)
        }
        fun back() {
            when {
                layarPenuh -> layarPenuh = false
                panel != PlayerPanel.Cover -> panel = PlayerPanel.Cover
                else -> onClose()
            }
        }
        BackHandler { back() }
        LaunchedEffect(isLyricsEnabled) {
            if (!isLyricsEnabled && panel == PlayerPanel.Lyrics) panel = PlayerPanel.Cover
        }
        val together by ListenTogetherManager.uiState.collectAsState()
        val compactHeader = panel != PlayerPanel.Cover
        val morph by animateFloatAsState(
            if (compactHeader) 1f else 0f,
            animationSpec = if (animationsEnabled) tween(520, easing = FastOutSlowInEasing) else snap(),
            label = "ArtworkToHeader"
        )
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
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

        BoxWithConstraints(modifier.fillMaxSize().graphicsLayer {
            alpha = (expansion() * 2f).coerceIn(0f, 1f)
        }.background(PlayerBackground)) {
            val compact = maxHeight <= 640.dp
            // Hanya area di atas bilah progres yang berganti saat memilih tab.
            Column(Modifier.fillMaxSize().navigationBarsPadding()) {
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                    val headerTop = statusTop + 32.dp
                    val density = LocalDensity.current
                    var titleHeight by remember { mutableIntStateOf(0) }
                    val titleDp = with(density) { titleHeight.toDp() }.coerceAtLeast(52.dp)
                    val titleTop = (maxHeight - titleDp - 26.dp).coerceIn(0.dp, maxWidth + 120.dp)
                    val headerHeight = with(density) { 38.sp.toDp().coerceAtLeast(48.dp) }
                    val headerBottom = headerTop + headerHeight
                    val expanded = expansion() >= 0.99f
                    val showVideo = videoTampil && !layarPenuh && !compactHeader && morph == 0f

                    if (showVideo && expanded) {
                        Box(
                            Modifier.fillMaxWidth().height(titleTop).padding(top = headerTop),
                            contentAlignment = Alignment.Center
                        ) {
                            PermukaanVideo(rasio, onPasangLayarVideo, onLepasLayarVideo)
                            Row(Modifier.align(Alignment.TopEnd).padding(end = 12.dp)
                                .background(PlayerBackground, CircleShape)) {
                                MenuKualitasVideo(tinggiVideoDipilih, tinggiVideo, onPilihKualitasVideo)
                                IkonLayarPenuh(keluar = false, onClick = { layarPenuh = true })
                            }
                        }
                    } else if (!layarPenuh) {
                        val fullWidth = maxWidth
                        val fullHeight = minOf(fullWidth, titleTop + 8.dp)
                        val thumbnailTop = headerTop + (headerHeight - 48.dp) / 2
                        val coverSong = remember(song) { song.copy(thumbnailUrl = urlSampulPemutar(song.thumbnailUrl)) }
                        AlbumArt(
                            song = coverSong,
                            fallbackColor = PlayerOutline,
                            sizeDp = 600.dp,
                            customSizePx = 1200,
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.offset {
                                val e = expansion()
                                IntOffset(
                                    lerp(32.dp.toPx(), 24.dp.toPx() * morph, e).roundToInt(),
                                    lerp(12.dp.toPx(), thumbnailTop.toPx() * morph, e).roundToInt()
                                )
                            }.layout { measurable, _ ->
                                val e = expansion()
                                fun side(full: Dp) = lerp(44.dp.toPx(),
                                    lerp(full.toPx(), 48.dp.toPx(), morph), e).roundToInt().coerceAtLeast(1)
                                val art = measurable.measure(Constraints.fixed(side(fullWidth), side(fullHeight)))
                                layout(art.width, art.height) { art.place(0, 0) }
                            }.graphicsLayer {
                                shape = RoundedCornerShape(10.dp.toPx() * (1f - expansion() * (1f - morph)))
                                clip = true
                            }.drawWithContent {
                                drawContent()
                                val alpha = expansion() * (1f - morph)
                                if (alpha > 0f) {
                                    drawRect(Brush.verticalGradient(listOf(
                                        Color.Black.copy(alpha = alpha * 0.4f), Color.Transparent
                                    ), endY = size.height * 0.18f))
                                    drawRect(Brush.verticalGradient(listOf(
                                        Color.Transparent, PlayerBackground.copy(alpha = alpha)
                                    ), startY = size.height * 0.55f))
                                }
                            }
                        )
                        if (itemVideo && expanded && !compactHeader && morph == 0f) {
                            Box(Modifier.align(Alignment.TopEnd).padding(top = headerTop, end = 12.dp)) {
                                MenuKualitasVideo(tinggiVideoDipilih, tinggiVideo, onPilihKualitasVideo)
                            }
                        }
                    }

                    Box(Modifier.align(Alignment.TopCenter).padding(top = statusTop)
                        .size(72.dp, 32.dp).clickable(role = Role.Button, onClickLabel = "Kembali") { back() },
                        contentAlignment = Alignment.Center) {
                        Box(Modifier.size(44.dp, 5.dp).background(PlayerForeground, CircleShape))
                    }

                    // Judul panjang tumbuh ke atas tanpa menggeser kontrol.
                    Box(Modifier.fillMaxWidth().offset {
                        IntOffset(0, lerp(titleTop.toPx(), headerTop.toPx(), morph).roundToInt())
                    }.padding(horizontal = 24.dp).onSizeChanged {
                        if (morph == 0f) titleHeight = it.height
                    }) {
                        MainPlayerTitle(
                            song, isFavorite, isShuffle, repeatMode, onToggleFavorite,
                            onToggleShuffle, onChangeRepeatMode, onOpenAddToPlaylist,
                            onNavigateToArtist, morph
                        )
                    }
                    // Pudarkan konten sebelum judul turun kembali.
                    val panelAlpha = ((morph - 0.87f) / 0.13f).coerceIn(0f, 1f)
                    if (panelAlpha > 0f) {
                        var last by remember { mutableStateOf(panel) }
                        LaunchedEffect(panel) { if (panel != PlayerPanel.Cover) last = panel }
                        Crossfade(
                            targetState = if (compactHeader) panel else last,
                            animationSpec = if (animationsEnabled) tween(200) else snap(),
                            modifier = Modifier.fillMaxSize().padding(top = headerBottom + 8.dp)
                                .graphicsLayer { alpha = panelAlpha },
                            label = "PlayerContent"
                        ) { page ->
                            when (page) {
                                PlayerPanel.Lyrics -> key(song.id) {
                                    LyricsArea(lyricsState, playbackProgress,
                                        animationsEnabled, onSeekToPosition)
                                }
                                PlayerPanel.Together -> TogetherContent(temanViewModel, undanganViewModel, onOpenSettings)
                                PlayerPanel.Queue -> QueueContent(
                                    currentIndex = queueIndex, queue = queue, isRadioQueue = isRadioQueue,
                                    isShuffle = isShuffle, repeatMode = repeatMode,
                                    isAutoRadioEnabled = isAutoRadioEnabled, autoMixEnabled = autoMixEnabled,
                                    onToggleShuffle = onToggleShuffle, onChangeRepeatMode = onChangeRepeatMode,
                                    onToggleAutoRadio = onToggleAutoRadio, onToggleAutoMix = onToggleAutoMix,
                                    onJumpTo = onJumpToQueue, onRemove = onRemoveFromQueue, onClearQueue = onClearQueue,
                                    bolehPindah = together.status == TogetherStatus.TidakTerhubung,
                                    onMove = onMoveInQueue
                                )
                                PlayerPanel.Cover -> Unit
                            }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)) {
                    CustomProgressBar(playbackProgress, onSeek)
                    Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 28.dp else 26.dp, Alignment.CenterHorizontally)) {
                        val skipTarget = if (compact) Modifier else Modifier.size(64.dp)
                        val skipIcon = Modifier.size(if (compact) 34.dp else 44.dp)
                        IconButton(onClick = onPrevious, modifier = skipTarget) {
                            Icon(IkonPemutar.Sebelumnya, "Sebelumnya", skipIcon, tint = PlayerForeground)
                        }
                        BigPlayPauseButton(isPlaying = isPlaying, isBuffering = isBuffering,
                            onClick = onTogglePlayPause, compact = compact)
                        IconButton(onClick = onNext, modifier = skipTarget) {
                            Icon(IkonPemutar.Berikutnya, "Berikutnya", skipIcon, tint = PlayerForeground)
                        }
                    }
                    Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                    PlayerActions(panel, isLyricsEnabled, together.status == TogetherStatus.Terhubung,
                        animationsEnabled, ::select)
                }
            }
        }

        if (overlayVideoAktif) {
            VideoLayarPenuh(
                rasio = rasio,
                isPlaying = isPlaying,
                playbackProgress = playbackProgress,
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
    playbackProgress: StateFlow<PlayerProgressState>,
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
                    SliderProgresVideo(
                        playbackProgress = playbackProgress,
                        progresGeser = progresGeser,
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
private fun SliderProgresVideo(
    playbackProgress: StateFlow<PlayerProgressState>,
    progresGeser: Float?,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier
) {
    val progress by playbackProgress.collectAsStateWithLifecycle()
    Slider(
        value = progresGeser ?: progress.fraction.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier
    )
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
private fun MainPlayerTitle(
    song: Song,
    isFavorite: Boolean,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onChangeRepeatMode: () -> Unit,
    onOpenMenu: () -> Unit,
    onNavigateToArtist: (String) -> Unit,
    morph: Float
) {
    Row(Modifier.padding(start = 60.dp * morph), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = song.title,
                color = PlayerForeground,
                fontSize = lerp(28f, 16f, morph).sp,
                lineHeight = lerp(32f, 20f, morph).sp,
                fontWeight = FontWeight.Bold,
                maxLines = if (morph > 0.5f) 1 else 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = PlayerSecondary,
                fontSize = lerp(16f, 14f, morph).sp,
                lineHeight = lerp(20f, 18f, morph).sp,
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
    playbackProgress: StateFlow<PlayerProgressState>,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    val progress by playbackProgress.collectAsStateWithLifecycle()
    val songDurationMs = progress.durationMs
    val activeProgress = if (isDragging) dragProgress else progress.fraction.coerceIn(0f, 1f)

    val trackHeight = 7.dp

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .semantics {
                    contentDescription = "Progres pemutaran"
                    progressBarRangeInfo = ProgressBarRangeInfo(activeProgress, 0f..1f)
                    setProgress { onSeek(it.coerceIn(0f, 1f)); true }
                }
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
                    .background(PlayerOutline)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth(activeProgress)
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(PlayerForeground)
            )

            val thumbSize = if (isDragging) 22.dp else 18.dp
            Box(
                modifier = Modifier
                    .offset { IntOffset((widthPx * activeProgress - thumbSize.toPx() / 2).roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(PlayerForeground)
            )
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
                    color = PlayerSecondary,
                    fontFeatureSettings = "tnum"
                )
            )
            Text(
                text = "-" + formatDurasi((songDurationMs - currentMs).coerceAtLeast(0L)),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = PlayerSecondary,
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}

@Composable
private fun BigPlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean = false,
    onClick: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier.size(if (compact) 76.dp else 88.dp)
        .background(PlayerForeground, CircleShape)) {
        if (isBuffering) {
            CircularProgressIndicator(Modifier.size(34.dp), color = PlayerBackground, strokeWidth = 2.5.dp)
        } else {
            Icon(if (isPlaying) IkonPemutar.Jeda else IkonPemutar.Putar,
                if (isPlaying) "Jeda" else "Putar", Modifier.size(if (compact) 38.dp else 44.dp), tint = PlayerBackground)
        }
    }
}

@Composable
private fun PlayerActions(
    panel: PlayerPanel,
    lyricsEnabled: Boolean,
    connected: Boolean,
    animate: Boolean,
    select: (PlayerPanel) -> Unit
) {
    var previous by remember { mutableStateOf(PlayerPanel.Cover) }
    LaunchedEffect(panel) { previous = panel }
    val target = when (panel) {
        PlayerPanel.Cover, PlayerPanel.Lyrics -> 0
        PlayerPanel.Together -> 1
        PlayerPanel.Queue -> 2
    }
    val moving = animate && panel != PlayerPanel.Cover && previous != PlayerPanel.Cover
    val position by animateFloatAsState(target.toFloat(),
        if (moving) tween(260) else snap(), label = "SelectedTab")
    val shape = RoundedCornerShape(34.dp)
    BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp).clip(shape)
        .background(PlayerSurface).border(1.dp, PlayerOutline, shape).padding(8.dp)) {
        val width = maxWidth / 3
        if (panel != PlayerPanel.Cover) {
            Box(Modifier.offset { IntOffset((width.toPx() * position).roundToInt(), 0) }
                .width(width).fillMaxHeight().background(PlayerForeground, CircleShape))
        }
        Row(Modifier.fillMaxSize()) {
            @Composable
            fun action(page: PlayerPanel, label: String, icon: ImageVector, enabled: Boolean = true) {
                val chosen = panel == page
                val underPill = panel != PlayerPanel.Cover &&
                    kotlin.math.abs(position - (page.ordinal - 1)) < 0.5f
                val tint = when {
                    underPill -> PlayerBackground
                    !enabled -> PlayerSecondary.copy(alpha = 0.55f)
                    page == PlayerPanel.Together && connected -> PlayerForeground
                    else -> PlayerSecondary
                }
                Column(
                    Modifier.width(width).fillMaxHeight().clip(CircleShape)
                        .semantics { selected = chosen }
                        .clickable(enabled = enabled, role = Role.Tab) { select(page) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(icon, null, Modifier.size(22.dp), tint = tint)
                    Text(label, color = tint, fontSize = 11.sp, lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            action(PlayerPanel.Lyrics, "Lirik", IkonPemutar.Lirik, lyricsEnabled)
            action(PlayerPanel.Together, "Bareng", IkonPemutar.Bareng)
            action(PlayerPanel.Queue, "Antrean", IkonPemutar.Antrean)
        }
    }
}

private val lyricStyle = androidx.compose.ui.text.TextStyle(
    fontFamily = FontFamily(Font(R.font.inter_bold, FontWeight.Bold)),
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 38.sp,
    letterSpacing = (-0.7).sp,
    color = PlayerForeground
)

@Composable
private fun LyricsArea(
    state: LyricsUiState,
    playbackProgress: StateFlow<PlayerProgressState>,
    animate: Boolean,
    seek: (Long) -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        val previous = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = previous }
    }
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).clipToBounds(),
            contentAlignment = Alignment.Center) {
            when (state) {
                LyricsUiState.Loading -> CircularProgressIndicator(color = PlayerForeground)
                LyricsUiState.Instrumental -> Text("Lagu instrumental", color = PlayerSecondary)
                LyricsUiState.NotFound -> Text("Lirik tidak ditemukan", color = PlayerSecondary)
                is LyricsUiState.Error -> Text("Lirik gagal dimuat. " + state.message,
                    Modifier.padding(24.dp), color = PlayerSecondary)
                is LyricsUiState.Plain -> {
                    val lines = remember(state.text) { state.text.lines().filter { it.isNotBlank() } }
                    LazyColumn(Modifier.fillMaxSize().panelContentFade(),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 42.dp),
                        verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        items(lines.size) { i -> Text(lines[i], style = lyricStyle) }
                    }
                }
                is LyricsUiState.Synced -> {
                    val progress by playbackProgress.collectAsStateWithLifecycle()
                    val position = progress.positionMs
                    val lines = state.lines
                    val active = remember(position, lines) { activeLyricIndex(lines, position) }
                    val target = active.coerceAtLeast(0)
                    val list = rememberLazyListState(initialFirstVisibleItemIndex = target)
                    val anchor = maxHeight * 0.4f
                    var follow by rememberSaveable { mutableStateOf(true) }
                    val dragged by list.interactionSource.collectIsDraggedAsState()
                    LaunchedEffect(dragged) { if (dragged) follow = false }
                    LaunchedEffect(target, follow, animate) {
                        if (follow && target in lines.indices) {
                            if (animate) list.animateScrollToItem(target) else list.scrollToItem(target)
                        }
                    }
                    LazyColumn(Modifier.fillMaxSize().panelContentFade(), state = list,
                        contentPadding = PaddingValues(start = 28.dp, end = 28.dp,
                            top = anchor, bottom = maxHeight - anchor),
                        verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        itemsIndexed(lines) { i, line ->
                            val distance = kotlin.math.abs(i - active)
                            val opacity by animateFloatAsState(
                                if (!follow) 0.85f else when (distance) {
                                    0 -> 1f
                                    1 -> 0.6f
                                    else -> 0.4f
                                },
                                if (animate) tween(300) else snap(), label = "LyricFocus"
                            )
                            val enter = remember { Animatable(if (animate && follow) 0f else 1f) }
                            LaunchedEffect(animate, follow) {
                                if (animate && follow) {
                                    val order = (i - target).coerceIn(0, 5)
                                    enter.animateTo(1f, tween(320, delayMillis = order * 35))
                                } else enter.snapTo(1f)
                            }
                            val wave = remember { Animatable(0f) }
                            var previousCue by remember { mutableIntStateOf(active) }
                            LaunchedEffect(active, animate, follow) {
                                val step = active - previousCue
                                previousCue = active
                                if (follow && animate && step == 1 && i > active) {
                                    wave.animateTo(1f, tween(70 + distance.coerceAtMost(4) * 24))
                                    wave.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = 280f))
                                } else wave.snapTo(0f)
                            }
                            val density = LocalDensity.current
                            val softBlur = remember(animate, follow, distance >= 2, density) {
                                if (animate && follow && distance >= 2 &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    val radius = with(density) { 0.65.dp.toPx() }
                                    BlurEffect(radius, radius, TileMode.Decal)
                                } else null
                            }
                            Column(Modifier.fillMaxWidth().clickable {
                                seek(line.timeMs)
                                follow = true
                            }.graphicsLayer {
                                alpha = opacity * enter.value
                                translationY = 14.dp.toPx() * (1f - enter.value) + 7.dp.toPx() * wave.value
                                renderEffect = softBlur
                            }) {
                                Text(line.text, style = lyricStyle)
                                line.background?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = lyricStyle)
                                }
                            }
                        }
                    }
                    if (active < 0 && follow) {
                        IntroDots(animate, Modifier.align(Alignment.TopStart)
                            .padding(start = 24.dp, top = anchor / 2))
                    }
                    if (!follow) {
                        TextButton(onClick = { follow = true },
                            modifier = Modifier.align(Alignment.BottomCenter).background(PlayerSurface, CircleShape)) {
                            Text("Ikuti lagu", color = PlayerForeground)
                        }
                    }
                }
            }
        }
        val source = when (state) {
            is LyricsUiState.Synced -> listOf(state.source, "Tersinkron")
            is LyricsUiState.Plain -> listOf(state.source, "Lirik biasa")
            else -> emptyList()
        }
        if (source.isNotEmpty()) {
            Text(source.filter(String::isNotBlank).joinToString(" · "),
                Modifier.align(Alignment.End).padding(horizontal = 24.dp, vertical = 4.dp),
                color = PlayerSecondary, fontSize = 11.sp, maxLines = 1)
        }
    }
}
private fun Modifier.panelContentFade() = drawWithContent {
    drawContent()
    val top = 32.dp.toPx().coerceAtMost(size.height / 2f)
    val bottom = 36.dp.toPx().coerceAtMost(size.height / 2f)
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
private fun IntroDots(animate: Boolean, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val transition = if (animate) rememberInfiniteTransition(label = "Intro") else null
        repeat(3) { index ->
            val pulse = transition?.animateFloat(
                initialValue = 0.35f, targetValue = 0.35f,
                animationSpec = infiniteRepeatable(keyframes {
                    durationMillis = 1400
                    0.35f at (index * 180)
                    1f at (300 + index * 180)
                    0.35f at (600 + index * 180)
                }), label = "Dot"
            )
            Box(Modifier.size(9.dp).graphicsLayer { alpha = pulse?.value ?: 0.6f }
                .background(PlayerForeground, CircleShape))
        }
    }
}
