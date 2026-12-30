package com.example.whisper.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.whisper.data.model.MoodConfig
import com.example.whisper.data.model.OnlinePlaylistSearchResult
import com.example.whisper.ui.components.AppIcons
import com.example.whisper.ui.components.LocalTinggiDok
import com.example.whisper.ui.components.ThumbnailArt
import com.example.whisper.viewmodels.MoodViewModel

private val LatarMood = Color(0xFF0B0B0F)
private val KartuMood = Color(0xFF1C1C21)
internal val AbuSampulMood = Color(0xFF2C2C32)
private val TeksMood = Color(0xFFF5F5F7)
private val SekunderMood = Color(0xFFA1A1A9)
private val RedupMood = Color(0xFF6B6B73)
private val TinggiBilahMood = 60.dp
private val BentukSampulMood = RoundedCornerShape(12.dp)

@Composable
fun MoodScreen(
    moodName: String,
    onBack: () -> Unit,
    onNavigateToPlaylist: (String) -> Unit,
    animationsEnabled: Boolean = true,
    moodViewModel: MoodViewModel = viewModel()
) {
    val state by moodViewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val headerTerlewati by remember {
        derivedStateOf {
            val header = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "header" }
            if (header == null) listState.firstVisibleItemIndex > 0 else header.offset + header.size <= 0
        }
    }
    val paddingBawah = LocalTinggiDok.current + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LaunchedEffect(moodName) { moodViewModel.loadMood(moodName) }

    Box(Modifier.fillMaxSize().background(LatarMood).statusBarsPadding()) {
        val data = state
        val sections = data?.let { listOfNotNull(it.forYouSection) + it.sections }.orEmpty()
        when {
            data == null || data.isLoading -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = TinggiBilahMood, bottom = paddingBawah),
                userScrollEnabled = false
            ) {
                item { HeaderMood(null) }
                items(3) { KerangkaBagianMood() }
            }
            sections.isNotEmpty() -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = TinggiBilahMood, bottom = paddingBawah)
            ) {
                item(key = "header") { HeaderMood(data.mood) }
                items(sections, key = { it.playlists.first().browseId }) { bagian ->
                    JudulBagianMood(bagian.title)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(bagian.playlists, key = { it.browseId }) { playlist ->
                            KartuPlaylistMood(playlist) { onNavigateToPlaylist(playlist.browseId) }
                        }
                    }
                }
            }
            else -> Column(
                Modifier.fillMaxSize().padding(top = TinggiBilahMood, bottom = paddingBawah)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (data.isError) {
                    GalatMood { moodViewModel.loadMood(moodName, forceRefresh = true) }
                } else {
                    Icon(AppIcons.MusicNote, null, Modifier.size(56.dp), tint = RedupMood)
                    Spacer(Modifier.height(12.dp))
                    Text("Tidak ada daftar putar untuk suasana ini.", color = SekunderMood,
                        fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
        }
        AnimatedVisibility(
            visible = data != null && !data.isLoading && sections.isNotEmpty() && headerTerlewati,
            enter = if (animationsEnabled) fadeIn(tween(150)) else EnterTransition.None,
            exit = if (animationsEnabled) fadeOut(tween(150)) else ExitTransition.None
        ) {
            Box(Modifier.fillMaxWidth().height(TinggiBilahMood).background(LatarMood)) {
                Text(data?.mood?.title ?: moodName, Modifier.align(Alignment.CenterStart).padding(start = 72.dp, end = 16.dp),
                    color = TeksMood, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                HorizontalDivider(Modifier.align(Alignment.BottomCenter), color = AbuSampulMood)
            }
        }
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp).size(44.dp)
                .clip(CircleShape).background(KartuMood).border(1.dp, AbuSampulMood, CircleShape)
        ) {
            Icon(AppIcons.ArrowBack, "Kembali", Modifier.size(22.dp), tint = TeksMood)
        }
    }
}

@Composable
private fun HeaderMood(mood: MoodConfig?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(64.dp).background(mood?.solidColor ?: AbuSampulMood, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center) {
            if (mood != null) Icon(mood.icon, null, Modifier.size(32.dp), tint = TeksMood)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (mood == null) {
                BarKerangkaMood(Modifier.size(60.dp, 10.dp))
                BarKerangkaMood(Modifier.size(140.dp, 32.dp))
            } else {
                Text("SUASANA", color = SekunderMood, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.14.em)
                Text(mood.title, color = TeksMood, fontSize = 34.sp, lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = (-0.02).em)
            }
        }
    }
}

@Composable
private fun JudulBagianMood(title: String) {
    Text(title, Modifier.padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 12.dp),
        color = TeksMood, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun KartuPlaylistMood(playlist: OnlinePlaylistSearchResult, onClick: () -> Unit) {
    Column(Modifier.width(148.dp).clip(BentukSampulMood).clickable(role = Role.Button, onClick = onClick)) {
        ThumbnailArt(playlist.thumbnailUrl, "", Modifier.size(148.dp), BentukSampulMood, AbuSampulMood)
        Spacer(Modifier.height(8.dp))
        Text(playlist.title, color = TeksMood, fontSize = 14.sp, lineHeight = 19.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val sub = playlist.author?.takeIf { it.isNotBlank() } ?: playlist.songCount
        if (!sub.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(sub, color = SekunderMood, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun KerangkaBagianMood() {
    BarKerangkaMood(Modifier.padding(start = 20.dp, top = 28.dp, bottom = 12.dp).size(128.dp, 20.dp))
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), userScrollEnabled = false) {
        items(3) {
            Column(Modifier.width(148.dp)) {
                Box(Modifier.size(148.dp).background(KartuMood, BentukSampulMood))
                Spacer(Modifier.height(8.dp))
                BarKerangkaMood(Modifier.size(116.dp, 12.dp))
                Spacer(Modifier.height(6.dp))
                BarKerangkaMood(Modifier.size(72.dp, 10.dp))
            }
        }
    }
}

@Composable
private fun BarKerangkaMood(modifier: Modifier) {
    Spacer(modifier.background(AbuSampulMood, RoundedCornerShape(4.dp)))
}

@Composable
private fun GalatMood(onRetry: () -> Unit) {
    Box(Modifier.size(64.dp).background(KartuMood, CircleShape).border(1.dp, AbuSampulMood, CircleShape),
        contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.PriorityHigh, null, Modifier.size(32.dp), tint = TeksMood)
    }
    Spacer(Modifier.height(16.dp))
    Text("Gagal memuat", color = TeksMood, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("Periksa koneksi internet kamu dan coba lagi.", color = SekunderMood,
        fontSize = 14.sp, textAlign = TextAlign.Center)
    Spacer(Modifier.height(20.dp))
    Box(Modifier.height(44.dp).clip(CircleShape).background(TeksMood)
        .clickable(role = Role.Button, onClick = onRetry).padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center) {
        Text("Coba lagi", color = LatarMood, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
