package com.example.whisper.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.whisper.data.local.MoodCoverCache
import com.example.whisper.data.local.getSongKey
import com.example.whisper.data.model.Song
import com.example.whisper.ui.components.AddToPlaylistSheet
import com.example.whisper.ui.components.DokWhisper
import com.example.whisper.ui.components.JarakBawahDok
import com.example.whisper.ui.components.KeadaanDok
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.TinggiMinimumBarisPemutarDok
import com.example.whisper.ui.components.tinggiDokTerbuka
import com.example.whisper.ui.components.PelacakGulirDok
import com.example.whisper.ui.components.SongOptionsSheet
import com.example.whisper.ui.navigation.Screen
import com.example.whisper.ui.screens.AlbumScreen
import com.example.whisper.ui.screens.ArtistReleasesScreen
import com.example.whisper.ui.screens.ArtistScreen
import com.example.whisper.ui.screens.ArtistSongsScreen
import com.example.whisper.ui.screens.FavoritesListScreen
import com.example.whisper.ui.screens.HistoryListScreen
import com.example.whisper.ui.screens.HomeScreen
import com.example.whisper.ui.screens.CreditScreen
import com.example.whisper.ui.screens.LibraryScreen
import com.example.whisper.ui.screens.LocalDeviceSongsScreen
import com.example.whisper.ui.screens.MoodScreen
import com.example.whisper.ui.screens.OnlinePlaylistScreen
import com.example.whisper.ui.screens.PlayerScreen
import com.example.whisper.ui.screens.PlaylistScreen
import com.example.whisper.ui.screens.PlaylistsListScreen
import com.example.whisper.ui.screens.SearchScreen
import com.example.whisper.ui.screens.SettingsScreen
import com.example.whisper.ui.screens.TogetherScreen
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.LocalAppColors
import androidx.compose.ui.graphics.Color
import com.example.whisper.ui.theme.Surface
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.ui.theme.OnAccent
import com.example.whisper.utils.formatDurasi
import com.example.whisper.utils.UpdateHelper
import com.example.whisper.viewmodels.HomeViewModel
import com.example.whisper.viewmodels.LibraryViewModel
import com.example.whisper.viewmodels.PlayerViewModel
import com.example.whisper.viewmodels.PlaylistViewModel
import com.example.whisper.viewmodels.QueueSource
import kotlin.math.roundToInt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import com.example.whisper.akun.StatusAkun
import com.example.whisper.teman.TemanViewModel
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherStatus
import com.example.whisper.together.UndanganMasuk
import com.example.whisper.together.UndanganViewModel
import com.example.whisper.together.adaUndanganBelumDijawab
import com.example.whisper.together.kodeAktif
import com.example.whisper.together.kunci
import com.example.whisper.together.perluTampilkanBanner
import com.example.whisper.together.undanganBaru
import com.example.whisper.ui.components.BannerUndangan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    playerViewModel: PlayerViewModel = viewModel(),
    libraryViewModel: LibraryViewModel = viewModel(),
    playlistViewModel: PlaylistViewModel = viewModel()
) {
    val homeViewModel: HomeViewModel = viewModel()
    val context = LocalContext.current
    val sampulSuasana by produceState(emptyMap(), context) {
        value = MoodCoverCache.loadAll(context)
    }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Beranda.route

    val isMainTab = currentRoute in listOf(
        Screen.Beranda.route,
        Screen.Pustaka.route,
        Screen.Together.route,
        Screen.Cari.route
    )

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, playerViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> playerViewModel.matikanVideo(true)
                Lifecycle.Event.ON_START -> playerViewModel.matikanVideo(false)
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val lyricsState by playerViewModel.lyricsState.collectAsStateWithLifecycle()
    val undanganViewModel: UndanganViewModel = viewModel()
    val temanViewModel: TemanViewModel = viewModel()
    val statusAkun by undanganViewModel.statusAkun.collectAsStateWithLifecycle()
    val undangan by undanganViewModel.masuk.collectAsStateWithLifecycle()
    val sibukUndangan by undanganViewModel.sibuk.collectAsStateWithLifecycle()
    val statusRuang by ListenTogetherManager.uiState.collectAsStateWithLifecycle()
    val sudahLogin = statusAkun is StatusAkun.Masuk
    val daftarUndangan = if (sudahLogin) undangan.daftar else emptyList()
    val diBersama = currentRoute == Screen.Together.route
    val diRuang = statusRuang.status == TogetherStatus.Terhubung
    val bolehTampil = !diBersama && !diRuang && sudahLogin

    var daftarSebelumnya by remember { mutableStateOf(emptyList<UndanganMasuk>()) }
    var banner by remember { mutableStateOf<UndanganMasuk?>(null) }
    var bannerTerbuka by remember { mutableStateOf(false) }
    var konfirmasiUndangan by remember(statusAkun) { mutableStateOf<Pair<UndanganMasuk, String>?>(null) }
    val bannerAktif = banner?.let { aktif -> daftarUndangan.any { undanganMasuk -> undanganMasuk.kunci() == aktif.kunci() } } == true

    LaunchedEffect(daftarUndangan, bolehTampil, bannerAktif) {
        if (!bolehTampil || !bannerAktif) bannerTerbuka = false
        val baru = undanganBaru(daftarSebelumnya, daftarUndangan)
        daftarSebelumnya = daftarUndangan
        val belumDitampilkan = undanganViewModel.catatUndanganUntukBanner(baru)
        val terbaru = baru.firstOrNull()
        if (!bannerTerbuka && perluTampilkanBanner(undanganBaru = terbaru != null, sedangDiBersama = diBersama, sedangDiRuang = diRuang, sudahLogin = sudahLogin, sudahDitampilkan = terbaru != null && terbaru !in belumDitampilkan)) {
            banner = terbaru
            bannerTerbuka = true
        }
    }

    val gabungUndangan: (UndanganMasuk) -> Unit = { ajakan ->
        val kodeKini = ListenTogetherManager.uiState.value.kodeAktif()
        if (kodeKini != null && kodeKini != ajakan.kodeRuang) konfirmasiUndangan = ajakan to kodeKini
        else undanganViewModel.gabung(ajakan)
    }

    val sleepTimerState by playerViewModel.sleepTimerState.collectAsStateWithLifecycle()
    val isAutoRadioEnabled by playerViewModel.isAutoRadioEnabled.collectAsStateWithLifecycle()
    val crossfadeSeconds by playerViewModel.crossfadeSeconds.collectAsStateWithLifecycle()
    val autoMixEnabled by playerViewModel.autoMixEnabled.collectAsStateWithLifecycle()
    val autoMixMode by playerViewModel.autoMixMode.collectAsStateWithLifecycle()
    val autoMixPenuh by playerViewModel.autoMixPenuh.collectAsStateWithLifecycle()
    val isLyricsEnabled by playerViewModel.isLyricsEnabled.collectAsStateWithLifecycle()
    val animationsEnabled by playerViewModel.animationsEnabled.collectAsStateWithLifecycle()
    val equalizerPreset by playerViewModel.equalizerPreset.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()

    // Fungsi helper: apakah animasi harus aktif?
    val shouldAnimate = animationsEnabled

    val favoriteSong = playerState.currentSong ?: Song(id = "", title = "", artist = "")
    val favoriteFlow = remember(playerViewModel, favoriteSong.getSongKey()) {
        playerViewModel.isFavorite(favoriteSong)
    }
    val isFavorite by favoriteFlow.collectAsStateWithLifecycle(initialValue = false)

    val historyFlow = remember(playerViewModel) { playerViewModel.historyRepository.getRecent(50) }
    val rawRecentHistory by historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val recentlyPlayed = remember(rawRecentHistory) {
        rawRecentHistory.distinctBy { it.getSongKey() }.take(10)
    }

    // Pemutar: isPlayerExpanded = tujuan (penuh/mini); expansion = posisi visual 0f (mini) .. 1f (penuh)
    var isPlayerExpanded by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val expansion = remember { Animatable(if (isPlayerExpanded) 1f else 0f) }
    var rootHeightPx by remember { mutableIntStateOf(0) }

    // State untuk Bottom Sheets
    var songForOptions by remember { mutableStateOf<Song?>(null) }
    var isFromPlayerOptions by remember { mutableStateOf(false) }
    var songForAddToPlaylist by remember { mutableStateOf<Song?>(null) }
    var showTimerSheet by remember { mutableStateOf(false) }


    var hasRequestedNotificationPermission by rememberSaveable { mutableStateOf(false) }

    var showUpdateSuccessDialog by remember { mutableStateOf(false) }
    var updateSuccessVersion by remember { mutableStateOf("") }
    var updateSuccessNotes by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val updateResult = UpdateHelper.checkUpdateSuccess(context)
        if (updateResult != null) {
            updateSuccessVersion = updateResult.first
            updateSuccessNotes = updateResult.second.ifBlank { "Perbaikan dan peningkatan." }
            showUpdateSuccessDialog = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val requestNotificationPermissionIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasRequestedNotificationPermission) {
            hasRequestedNotificationPermission = true
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!isGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val handlePlaySong: (Song, List<Song>) -> Unit = { song, list ->
        requestNotificationPermissionIfNeeded()
        playerViewModel.putar(song, list)
    }

    val openSettings: () -> Unit = {
        if (currentRoute != Screen.Pengaturan.route) {
            navController.navigate(Screen.Pengaturan.route) {
                launchSingleTop = true
            }
        }
    }

    val hasSong = playerState.currentSong != null
    val playerCoversDock by remember { derivedStateOf { expansion.value > 0.5f } }
    val showDock = !playerCoversDock && (isMainTab || hasSong)
    var cardHeightPx by remember { mutableIntStateOf(0) }
    var playerRowHeightPx by remember(density) { mutableIntStateOf(0) }
    val playerRowHeight = if (playerRowHeightPx > 0) {
        with(density) { playerRowHeightPx.toDp() }
    } else TinggiMinimumBarisPemutarDok
    val expandedDockHeight = tinggiDokTerbuka(playerRowHeight, hasSong, isMainTab)
    val dockBottomPadding = if (showDock) expandedDockHeight + JarakBawahDok else 0.dp
    val appColors = LocalAppColors.current
    val mainTabColors = remember(appColors, isMainTab) {
        if (isMainTab && appColors.isDark) appColors.copy(background = Color(0xFF0B0B0F)) else appColors
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainTabColors.background)
            .onSizeChanged { rootHeightPx = it.height }
    ) {
        var keadaanDok by remember(currentRoute, hasSong) { mutableStateOf(KeadaanDok.TERBUKA) }
        val scrollDock = isMainTab && !playerCoversDock && hasSong
        val pelacak = remember(currentRoute, hasSong) { PelacakGulirDok() }
        val bukaDok: () -> Unit = {
            pelacak.reset()
            keadaanDok = KeadaanDok.TERBUKA
        }
        val navBarScrollConnection = remember(pelacak, density, scrollDock) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (scrollDock && (consumed.y != 0f || available.y > 0f)) {
                        // Sisa gerak ke bawah menandakan daftar sudah mencapai awal.
                        val palingAtas = available.y > 0.5f
                        if (palingAtas || source == NestedScrollSource.UserInput) {
                            keadaanDok = pelacak.onGulir(-consumed.y / density.density, palingAtas, adaLagu = hasSong)
                        }
                    }
                    return Offset.Zero
                }
            }
        }

        CompositionLocalProvider(LocalTinggiDok provides dockBottomPadding, LocalAppColors provides mainTabColors) {
            NavHost(
                navController = navController,
                startDestination = Screen.Beranda.route,
                enterTransition = { fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.98f, animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
                popEnterTransition = { fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.98f, animationSpec = tween(180)) },
                popExitTransition = { fadeOut(animationSpec = tween(180)) },
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(navBarScrollConnection)
            ) {
                composable(Screen.Beranda.route) {
                    HomeScreen(
                        homeViewModel = homeViewModel,
                        sampulSuasana = sampulSuasana,
                        recentlyPlayed = recentlyPlayed,
                        onPlaySong = handlePlaySong,
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onOpenSearch = {
                            navController.navigate(Screen.Cari.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onSelectMood = { mood ->
                            navController.navigate(Screen.Mood.createRoute(mood))
                        },
                        onOpenSettings = openSettings,
                        onNavigateToPlaylist = { browseId ->
                            navController.navigate(Screen.OnlinePlaylist.createRoute(browseId))
                        }
                    )
                }

                composable(Screen.Pustaka.route) {
                    LibraryScreen(
                        libraryState = libraryState,
                        playerViewModel = playerViewModel,
                        playlistViewModel = playlistViewModel,
                        requiredPermission = libraryViewModel.getRequiredPermission(),
                        onPermissionGranted = libraryViewModel::muat,
                        currentSongId = playerState.currentSong?.id,
                        onPlaySong = handlePlaySong,
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onNavigateToPlaylist = { playlistId ->
                            navController.navigate(Screen.DaftarPutar.createRoute(playlistId))
                        },
                        onOpenSettings = openSettings
                    )
                }

                composable(Screen.LaguDiHP.route) {
                    LocalDeviceSongsScreen(
                        libraryState = libraryState,
                        requiredPermission = libraryViewModel.getRequiredPermission(),
                        onPermissionGranted = libraryViewModel::muat,
                        onPlaySong = handlePlaySong,
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.DaftarPutarList.route) {
                    PlaylistsListScreen(
                        playlistViewModel = playlistViewModel,
                        onNavigateToPlaylist = { playlistId ->
                            navController.navigate(Screen.DaftarPutar.createRoute(playlistId))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.LaguDisukai.route) {
                    FavoritesListScreen(
                        playerViewModel = playerViewModel,
                        onPlaySong = handlePlaySong,
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.RiwayatPutar.route) {
                    HistoryListScreen(
                        playerViewModel = playerViewModel,
                        onPlaySong = handlePlaySong,
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Together.route) {
                    TogetherScreen(
                        laguRuang = playerState.currentSong,
                        temanViewModel = temanViewModel,
                        undanganViewModel = undanganViewModel,
                        undangan = undangan,
                        onGabungUndangan = gabungUndangan,
                        onTolakUndangan = undanganViewModel::tolak
                    )
                }

                composable(Screen.Cari.route) {
                    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
                    SearchScreen(
                        rekomendasi = homeState.forYouSongs,
                        sampulSuasana = sampulSuasana,
                        laguDiputar = playerState.currentSong.takeIf { playerState.isPlaying },
                        onPlaySong = handlePlaySong,
                        onNavigateToArtist = { browseId ->
                            navController.navigate(Screen.Artis.createRoute(browseId))
                        },
                        onNavigateToAlbum = { browseId ->
                            navController.navigate(Screen.Album.createRoute(browseId))
                        },
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onMoodSelected = { moodName ->
                            navController.navigate(Screen.Mood.createRoute(moodName))
                        }
                    )
                }

                composable(Screen.Mood.route) { backStackEntry ->
                    val moodName = backStackEntry.arguments?.getString("moodName") ?: return@composable
                    MoodScreen(
                        moodName = moodName,
                        animationsEnabled = shouldAnimate,
                        onBack = { navController.popBackStack() },
                        onNavigateToPlaylist = { browseId ->
                            navController.navigate(Screen.OnlinePlaylist.createRoute(browseId))
                        }
                    )
                }

                composable(Screen.OnlinePlaylist.route) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: return@composable
                    OnlinePlaylistScreen(
                        browseId = browseId,
                        onBack = { navController.popBackStack() },
                        onPlaySongs = { songs, index ->
                            if (songs.isNotEmpty()) {
                                requestNotificationPermissionIfNeeded()
                                val targetSong = songs[index.coerceIn(0, songs.lastIndex)]
                                playerViewModel.putar(targetSong, songs, QueueSource.LIST)
                            }
                        },
                        onOpenAddToPlaylist = { song ->
                            isFromPlayerOptions = false
                            songForOptions = song
                        }
                    )
                }

                composable(Screen.Pengaturan.route) {
                    SettingsScreen(
                        isAutoRadioEnabled = isAutoRadioEnabled,
                        onAutoRadioChanged = playerViewModel::setAutoRadioEnabled,
                        // crossfadeSeconds tetap dikoleksi di atas untuk kompatibilitas,
                        // tetapi pengaturannya sudah tidak ditampilkan atau dipakai lagi.
                        autoMixEnabled = autoMixEnabled,
                        onAutoMixChanged = playerViewModel::setAutoMixEnabled,
                        autoMixMode = autoMixMode,
                        onAutoMixModeChanged = playerViewModel::setAutoMixMode,
                        autoMixPenuh = autoMixPenuh,
                        onAutoMixPenuhChanged = playerViewModel::setAutoMixPenuh,
                        isLyricsEnabled = isLyricsEnabled,
                        onLyricsEnabledChanged = playerViewModel::setLyricsEnabled,
                        animationsEnabled = animationsEnabled,
                        onAnimationsEnabledChanged = playerViewModel::setAnimationsEnabled,
                        sleepTimerState = sleepTimerState,
                        onOpenTimer = { showTimerSheet = true },
                        playerViewModel = playerViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenCredit = { navController.navigate(Screen.Credit.route) }
                    )
                }

                composable(Screen.Credit.route) {
                    CreditScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Artis.route) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: return@composable
                    ArtistScreen(
                        browseId = browseId,
                        onBack = { navController.popBackStack() },
                        onPlaySong = { song, list ->
                            requestNotificationPermissionIfNeeded()
                            playerViewModel.putar(song, list, QueueSource.LIST)
                        },
                        onPlayRadio = { song ->
                            requestNotificationPermissionIfNeeded()
                            playerViewModel.putar(song, listOf(song), QueueSource.RADIO)
                        },
                        onNavigateToAlbum = { albumBrowseId ->
                            navController.navigate(Screen.Album.createRoute(albumBrowseId))
                        },
                        onNavigateToArtistSongs = { artistBrowseId, artistName ->
                            val encodedName = Uri.encode(artistName)
                            navController.navigate("artist/$artistBrowseId/songs?artistName=$encodedName")
                        },
                        onNavigateToArtistReleases = { artistBrowseId, artistName, isSingle ->
                            val encodedName = Uri.encode(artistName)
                            navController.navigate("artist/$artistBrowseId/releases?artistName=$encodedName&isSingle=$isSingle")
                        },
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        },
                        onNavigateToArtist = { artistBrowseId ->
                            navController.navigate(Screen.Artis.createRoute(artistBrowseId))
                        }
                    )
                }

                // ── RUTE BARU: Semua Rilisan Artis (Album / Single & EP) ──
                composable(
                    route = "artist/{browseId}/releases?artistName={artistName}&isSingle={isSingle}",
                    arguments = listOf(
                        navArgument("browseId") { type = NavType.StringType },
                        navArgument("artistName") { type = NavType.StringType; defaultValue = "" },
                        navArgument("isSingle") { type = NavType.BoolType; defaultValue = false }
                    )
                ) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: return@composable
                    val artistName = backStackEntry.arguments?.getString("artistName") ?: ""
                    val isSingle = backStackEntry.arguments?.getBoolean("isSingle") ?: false

                    ArtistReleasesScreen(
                        artistBrowseId = browseId,
                        artistName = artistName,
                        isSingle = isSingle,
                        onBack = { navController.popBackStack() },
                        onNavigateToAlbum = { albumBrowseId ->
                            navController.navigate(Screen.Album.createRoute(albumBrowseId))
                        }
                    )
                }

                // ── RUTE BARU: Semua Lagu Artis ──
                composable(
                    route = "artist/{browseId}/songs?artistName={artistName}",
                    arguments = listOf(
                        navArgument("browseId") { type = NavType.StringType },
                        navArgument("artistName") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: return@composable
                    val artistName = backStackEntry.arguments?.getString("artistName") ?: ""

                    ArtistSongsScreen(
                        browseId = browseId,
                        artistName = artistName,
                        onBack = { navController.popBackStack() },
                        onPlaySong = { song, list ->
                            requestNotificationPermissionIfNeeded()
                            playerViewModel.putar(song, list, QueueSource.LIST)
                        },
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        }
                    )
                }

                composable(Screen.Album.route) { backStackEntry ->
                    val browseId = backStackEntry.arguments?.getString("browseId") ?: return@composable
                    AlbumScreen(
                        browseId = browseId,
                        onBack = { navController.popBackStack() },
                        onPlaySongs = { songs, index ->
                            if (songs.isNotEmpty()) {
                                requestNotificationPermissionIfNeeded()
                                val targetSong = songs[index.coerceIn(0, songs.lastIndex)]
                                playerViewModel.putar(targetSong, songs, QueueSource.LIST)
                            }
                        },
                        onNavigateToArtist = { artistBrowseId ->
                            navController.navigate(Screen.Artis.createRoute(artistBrowseId))
                        },
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        }
                    )
                }

                composable(Screen.DaftarPutar.route) { backStackEntry ->
                    val idStr = backStackEntry.arguments?.getString("id")
                    val playlistId = idStr?.toLongOrNull() ?: return@composable
                    PlaylistScreen(
                        playlistId = playlistId,
                        playlistViewModel = playlistViewModel,
                        onBack = { navController.popBackStack() },
                        onPlaySong = { song, list ->
                            requestNotificationPermissionIfNeeded()
                            playerViewModel.putar(song, list, QueueSource.LIST)
                        },
                        onOpenAddToPlaylist = {
                            isFromPlayerOptions = false
                            songForOptions = it
                        }
                    )
                }
            }
        }

        // Geometri transisi mengikuti tepi atas kartu dok yang terukur.
        val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
        val dockTopFromBottomPx = with(density) { JarakBawahDok.toPx() } + cardHeightPx
        val travelPx = (rootHeightPx - navBarBottomPx - dockTopFromBottomPx).coerceAtLeast(1f)
        // ── Kendali ekspansi pemutar ──
        val animateExpansionTo: (Boolean, Float) -> Unit = { expand, velocity ->
            isPlayerExpanded = expand
            scope.launch {
                val target = if (expand) 1f else 0f
                if (shouldAnimate) {
                    expansion.animateTo(
                        targetValue = target,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialVelocity = velocity
                    )
                } else {
                    expansion.snapTo(target)
                }
            }
        }
        val dragExpansionTo: (Float) -> Unit = { value ->
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                expansion.snapTo(value.coerceIn(0f, 1f))
            }
        }
        // Lepas jari: fling ke bawah/atas menentukan arah; selain itu ambang 35% jarak turun
        val settleExpansion: (Float) -> Unit = { velocityY ->
            val expand = when {
                velocityY > 1500f -> false
                velocityY < -1500f -> true
                else -> expansion.value > 0.65f
            }
            animateExpansionTo(expand, -velocityY / travelPx)
        }

        // Gulir bersarang: daftar lirik yang sudah di posisi atas meneruskan geser ke bawah ke kartu
        val playerNestedScroll = remember(travelPx, shouldAnimate) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput && available.y < 0f && expansion.value < 1f) {
                        val before = expansion.value
                        val after = (before - available.y / travelPx).coerceIn(0f, 1f)
                        dragExpansionTo(after)
                        return Offset(0f, -(after - before) * travelPx)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (source == NestedScrollSource.UserInput && available.y > 0f) {
                        val before = expansion.value
                        val after = (before - available.y / travelPx).coerceIn(0f, 1f)
                        dragExpansionTo(after)
                        return Offset(0f, (before - after) * travelPx)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (expansion.value > 0.001f && expansion.value < 0.999f) {
                        settleExpansion(available.y)
                        return available
                    }
                    return Velocity.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (expansion.value > 0.001f && expansion.value < 0.999f) {
                        settleExpansion(available.y)
                        return available
                    }
                    return Velocity.Zero
                }
            }
        }

        // Tanpa lagu: pemutar tidak boleh terbuka
        LaunchedEffect(hasSong) {
            if (!hasSong) {
                isPlayerExpanded = false
                expansion.snapTo(0f)
            }
        }

        val showPlayerLayer by remember {
            derivedStateOf { isPlayerExpanded || expansion.value > 0.001f }
        }
        if (showDock) {
            DokWhisper(
                keadaan = keadaanDok,
                tampilkanNavigasi = isMainTab,
                currentRoute = currentRoute,
                song = playerState.currentSong,
                isPlaying = playerState.isPlaying,
                isBuffering = playerState.isBuffering,
                playbackProgress = playerViewModel.playbackProgress,
                shouldAnimate = shouldAnimate,
                onOpenPlayer = { animateExpansionTo(true, 0f) },
                onTogglePlayPause = {
                    requestNotificationPermissionIfNeeded()
                    playerViewModel.togglePlayPause()
                },
                onNext = {
                    requestNotificationPermissionIfNeeded()
                    playerViewModel.berikutnya()
                },
                onExpandDock = bukaDok,
                onPlayerRowHeightChanged = { playerRowHeightPx = it },
                adaUndangan = adaUndanganBelumDijawab(daftarUndangan),
                onNavigate = { screen ->
                    bukaDok()
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = JarakBawahDok)
                    .onSizeChanged { cardHeightPx = it.height }
                    .graphicsLayer { alpha = (1f - expansion.value / 0.5f).coerceIn(0f, 1f) }
            )
        }
        // Kartu pemutar penuh: mengikuti jari, turun ke posisi mini player, naik lagi saat diketuk.
        // Pointer/nestedScroll dipasang SEBELUM graphicsLayer supaya koordinatnya tidak ikut bergeser.
        if (showPlayerLayer && hasSong) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(playerNestedScroll)
                    .pointerInput(travelPx, shouldAnimate) {
                        val tracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = { tracker.resetTracking() },
                            onVerticalDrag = { change, dragAmount ->
                                tracker.addPosition(change.uptimeMillis, change.position)
                                change.consume()
                                dragExpansionTo(expansion.value - dragAmount / travelPx)
                            },
                            onDragEnd = { settleExpansion(tracker.calculateVelocity().y) },
                            onDragCancel = { settleExpansion(0f) }
                        )
                    }
                    .graphicsLayer {
                        val e = expansion.value
                        translationY = (1f - e) * travelPx
                        val cornerPx = (1f - e) * 28.dp.toPx()
                        shape = RoundedCornerShape(
                            topStart = cornerPx,
                            topEnd = cornerPx,
                            bottomEnd = 0f,
                            bottomStart = 0f
                        )
                        clip = true
                    }
            ) {
                PlayerScreenContents(
                    isAutoRadioEnabled = isAutoRadioEnabled,
                    autoMixEnabled = autoMixEnabled,
                    playerState = playerState,
                    lyricsState = lyricsState,
                    isLyricsEnabled = isLyricsEnabled,
                    isFavorite = isFavorite,
                    animationsEnabled = animationsEnabled,
                    expansion = { expansion.value },
                    requestNotificationPermissionIfNeeded = requestNotificationPermissionIfNeeded,
                    playerViewModel = playerViewModel,
                    temanViewModel = temanViewModel,
                    undanganViewModel = undanganViewModel,
                    onPlayerClose = { animateExpansionTo(false, 0f) },
                    onOpenSettings = {
                        animateExpansionTo(false, 0f)
                        openSettings()
                    },
                    onOpenAddToPlaylist = {
                        isFromPlayerOptions = true
                        songForOptions = playerState.currentSong
                    },
                    onNavigateToArtist = { browseId ->
                        animateExpansionTo(false, 0f)
                        navController.navigate(Screen.Artis.createRoute(browseId))
                    },
                    onNavigateToAlbum = { browseId ->
                        animateExpansionTo(false, 0f)
                        navController.navigate(Screen.Album.createRoute(browseId))
                    }
                )
            }
        }


        songForOptions?.let { targetSong ->
            SongOptionsSheet(
                song = targetSong,
                playerViewModel = playerViewModel,
                onDismissRequest = { songForOptions = null },
                onAddToPlaylistClick = { song ->
                    songForOptions = null
                    songForAddToPlaylist = song
                },
                onNavigateToArtist = { browseId ->
                    songForOptions = null
                    navController.navigate(Screen.Artis.createRoute(browseId))
                },
                onNavigateToAlbum = { browseId ->
                    songForOptions = null
                    navController.navigate(Screen.Album.createRoute(browseId))
                },
                onOpenTimer = {
                    showTimerSheet = true
                },
                fromPlayer = isFromPlayerOptions
            )
        }

        songForAddToPlaylist?.let { targetSong ->
            AddToPlaylistSheet(
                song = targetSong,
                playlistViewModel = playlistViewModel,
                onDismissRequest = { songForAddToPlaylist = null }
            )
        }

        if (showTimerSheet) {
            ModalBottomSheet(
                onDismissRequest = { showTimerSheet = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = Surface,
                contentColor = TextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "Timer Tidur",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (sleepTimerState.isActive) {
                        Text(
                            text = if (sleepTimerState.isUntilEndOfSong) "Berhenti setelah lagu ini selesai"
                            else "Sisa waktu: ${formatDurasi(sleepTimerState.remainingMs)}",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                                color = Accent,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                playerViewModel.cancelSleepTimer()
                                showTimerSheet = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceHigh)
                        ) {
                            Text("Matikan timer", color = TextPrimary)
                        }
                    } else {
                        val options = listOf(15, 30, 45, 60, 120)
                        options.forEach { mins ->
                            Text(
                                text = if (mins >= 60) "${mins / 60} jam" else "$mins menit",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, color = TextPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        playerViewModel.setSleepTimer(mins)
                                        showTimerSheet = false
                                    }
                                    .padding(vertical = 14.dp)
                            )
                        }
                        Text(
                            text = "Sampai lagu ini selesai",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, color = TextPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playerViewModel.setSleepTimerUntilEnd()
                                    showTimerSheet = false
                                }
                                .padding(vertical = 14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showUpdateSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showUpdateSuccessDialog = false
                    UpdateHelper.clearPendingUpdate(context)
                },
                containerColor = Surface,
                title = {
                    Text(
                        text = "Pembaruan berhasil",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Whisper kini versi $updateSuccessVersion",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Yang baru",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = updateSuccessNotes,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showUpdateSuccessDialog = false
                            UpdateHelper.clearPendingUpdate(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) {
                        Text("Tutup", color = OnAccent)
                    }
                }
            )
        }

        banner?.let { undanganAktif ->
            BannerUndangan(
                undangan = undanganAktif,
                terlihat = bannerTerbuka && bolehTampil && bannerAktif,
                animasi = shouldAnimate,
                aksiAktif = !sibukUndangan && statusRuang.status != TogetherStatus.Menghubungkan,
                onHabis = { bannerTerbuka = false },
                onGabung = {
                    bannerTerbuka = false
                    gabungUndangan(undanganAktif)
                },
                onTolak = {
                    bannerTerbuka = false
                    undanganViewModel.tolak(undanganAktif)
                },
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
            )
        }
        konfirmasiUndangan?.let { (undanganAktif, kodeKini) ->
            AlertDialog(
                onDismissRequest = { konfirmasiUndangan = null },
                title = { Text("Keluar dari ruang sekarang?") },
                text = { Text("Kamu akan pindah ke ruang bersama teman lain.") },
                confirmButton = {
                    Button(onClick = {
                        konfirmasiUndangan = null
                        undanganViewModel.gabung(undanganAktif, kodeKini)
                    }) { Text("Keluar & Gabung") }
                },
                dismissButton = { TextButton(onClick = { konfirmasiUndangan = null }) { Text("Batal") } }
            )
        }
    }
}

@Composable
internal fun PlayerScreenContents(
    isAutoRadioEnabled: Boolean,
    autoMixEnabled: Boolean,
    playerState: com.example.whisper.viewmodels.PlayerUiState,
    lyricsState: com.example.whisper.data.model.LyricsUiState,
    isLyricsEnabled: Boolean,
    isFavorite: Boolean,
    animationsEnabled: Boolean,
    expansion: () -> Float = { 1f },
    requestNotificationPermissionIfNeeded: () -> Unit,
    playerViewModel: PlayerViewModel,
    temanViewModel: TemanViewModel,
    undanganViewModel: UndanganViewModel,
    onPlayerClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAddToPlaylist: () -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onNavigateToAlbum: (String) -> Unit
) {
    val song = playerState.currentSong
    if (song != null) {
        val tinggiVideoDipilih by playerViewModel.tinggiVideoDipilih.collectAsStateWithLifecycle()
        PlayerScreen(
            song = song,
            isPlaying = playerState.isPlaying,
            playbackProgress = playerViewModel.playbackProgress,
            lyricsState = lyricsState,
            isBuffering = playerState.isBuffering,
            isLyricsEnabled = isLyricsEnabled,
            isShuffle = playerState.isShuffle,
            repeatMode = playerState.repeatMode,
            isFavorite = isFavorite,
            queue = playerState.queue,
            isRadioQueue = playerState.isRadioQueue,
            queueIndex = playerState.indeksAktifAntrean,
            isAutoRadioEnabled = isAutoRadioEnabled,
            autoMixEnabled = autoMixEnabled,
            onToggleAutoRadio = { playerViewModel.setAutoRadioEnabled(!playerViewModel.isAutoRadioEnabled.value) },
            onToggleAutoMix = { playerViewModel.setAutoMixEnabled(!playerViewModel.autoMixEnabled.value) },
            animationsEnabled = animationsEnabled,
            itemVideo = playerState.itemVideo,
            punyaTrackVideo = playerState.punyaTrackVideo,
            lebarVideo = playerState.lebarVideo,
            tinggiVideo = playerState.tinggiVideo,
            tinggiVideoDipilih = tinggiVideoDipilih,
            onPilihKualitasVideo = playerViewModel::setTinggiVideo,
            onPasangLayarVideo = playerViewModel::pasangLayarVideo,
            onLepasLayarVideo = playerViewModel::lepasLayarVideo,
            expansion = expansion,
            onClose = onPlayerClose,
            onTogglePlayPause = {
                requestNotificationPermissionIfNeeded()
                playerViewModel.togglePlayPause()
            },
            onNext = playerViewModel::berikutnya,
            onPrevious = playerViewModel::sebelumnya,
            onSeek = playerViewModel::geserProgres,
            onSeekToPosition = playerViewModel::seekToPosition,
            onToggleShuffle = playerViewModel::toggleAcak,
            onChangeRepeatMode = playerViewModel::gantiModeUlang,
            onToggleFavorite = { playerViewModel.toggleFavorite(song) },
            onJumpToQueue = playerViewModel::lompatKeAntrean,
            onRemoveFromQueue = playerViewModel::hapusDariAntrean,
            onMoveInQueue = playerViewModel::pindahLaguAntrean,
            onClearQueue = playerViewModel::bersihkanAntrean,
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onNavigateToArtist = onNavigateToArtist,
            onNavigateToAlbum = onNavigateToAlbum,
            temanViewModel = temanViewModel,
            undanganViewModel = undanganViewModel,
            onOpenSettings = onOpenSettings
        )
    }
}
