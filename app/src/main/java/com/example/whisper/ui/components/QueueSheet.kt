package com.example.whisper.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import com.example.whisper.viewmodels.indeksAbsolutAntrean
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.example.whisper.viewmodels.RepeatMode
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whisper.data.model.Song
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.Surface
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextMuted
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary
import com.example.whisper.utils.formatDurasi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(
    currentSong: Song?,
    queue: List<Song>,
    isRadioQueue: Boolean,
    onJumpTo: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentIndex = if (currentSong != null) {
        queue.indexOfFirst {
            (it.id == currentSong.id && it.id.isNotBlank()) ||
                (!it.videoId.isNullOrBlank() && it.videoId == currentSong.videoId)
        }.takeIf { it != -1 } ?: 0
    } else {
        0
    }

    // Lagu-lagu berikutnya setelah currentIndex
    val upcomingItems = if (currentIndex in queue.indices && currentIndex + 1 < queue.size) {
        queue.subList(currentIndex + 1, queue.size).mapIndexed { offset, song ->
            val actualIndex = currentIndex + 1 + offset
            actualIndex to song
        }
    } else {
        emptyList()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Surface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header: Judul "Antrean", badge "Radio", tombol "Bersihkan antrean"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Antrean",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (isRadioQueue) {
                        Box(
                            modifier = Modifier
                                .background(SurfaceHigh, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Radio",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Accent
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onClearQueue,
                    enabled = upcomingItems.isNotEmpty()
                ) {
                    Text(
                        text = "Bersihkan antrean",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (upcomingItems.isNotEmpty()) Accent else TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bagian Sedang Diputar

            if (currentSong != null) {
                Text(
                    text = "Sedang diputar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                QueueSongRow(
                    song = currentSong,
                    isCurrent = true,
                    onItemClick = {},
                    onRemove = null
                )

                Spacer(modifier = Modifier.height(18.dp))
            }

            // AutoPlay seperti pada player referensi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceHigh.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "∞",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Accent
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AutoPlay",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Musik serupa akan dipilih setelah antrean selesai",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (isRadioQueue) "Aktif" else "Otomatis",
                    fontSize = 11.sp,
                    color = Accent,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bagian Berikutnya
            Text(
                text = "Berikutnya (${upcomingItems.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            if (upcomingItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada lagu berikutnya dalam antrean",
                        fontSize = 14.sp,
                        color = TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(upcomingItems, key = { _, (actualIndex, song) ->
                        song.id.ifBlank { song.videoId ?: "$actualIndex" } + "_$actualIndex"
                    }) { _, (actualIndex, song) ->
                        QueueSongRow(
                            song = song,
                            isCurrent = false,
                            onItemClick = { onJumpTo(actualIndex) },
                            onRemove = { onRemove(actualIndex) }
                        )
                    }
                }
            }
        }
    }
}

private val QueueBackground = Color(0xFF0B0B0F)
private val QueueSurface = Color(0xFF1C1C21)
private val QueueOutline = Color(0xFF2C2C32)
private val QueueText = Color(0xFFF5F5F7)
private val QueueSecondary = Color(0xFFA1A1A9)
private val QueueDestructive = Color(0xFFFF6B6B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QueueContent(
    currentIndex: Int,
    queue: List<Song>,
    isRadioQueue: Boolean,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    isAutoRadioEnabled: Boolean,
    autoMixEnabled: Boolean,
    onToggleShuffle: () -> Unit,
    onChangeRepeatMode: () -> Unit,
    onToggleAutoRadio: () -> Unit,
    onToggleAutoMix: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onRemove: (Int, Song) -> Boolean,
    onClearQueue: () -> Unit,
    bolehPindah: Boolean,
    onMove: (Int, List<Song>, Int, Int, (Boolean) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val upcoming = remember(queue, currentIndex) {
        if (currentIndex in queue.indices) queue.subList(currentIndex + 1, queue.size) else emptyList()
    }
    val keys = remember(upcoming) {
        val kemunculan = mutableMapOf<Pair<String, String?>, Int>()
        upcoming.map { lagu ->
            val identitas = lagu.id to lagu.videoId
            val nomor = kemunculan.getOrDefault(identitas, 0)
            kemunculan[identitas] = nomor + 1
            "${lagu.id.length}:${lagu.id}:${lagu.videoId.orEmpty()}:$nomor"
        }
    }
    val list = rememberLazyListState()
    val drag = remember(queue, currentIndex, bolehPindah) { TarikAntrean() }
    var menunggu by remember { mutableStateOf(false) }
    var gagalPindah by remember(queue, currentIndex, bolehPindah) { mutableStateOf(false) }
    val density = LocalDensity.current
    val areaTepi = with(density) { 64.dp.toPx() }
    val lajuMaks = with(density) { 700.dp.toPx() }
    LaunchedEffect(drag, drag.asal != -1, drag.dilepas) {
        if (drag.asal == -1 || drag.dilepas) return@LaunchedEffect
        var waktuLalu = withFrameNanos { it }
        while (drag.asal != -1 && !drag.dilepas) {
            val waktu = withFrameNanos { it }
            val detik = ((waktu - waktuLalu) / 1_000_000_000f).coerceAtMost(0.05f)
            waktuLalu = waktu
            val layout = list.layoutInfo
            val zona = areaTepi.coerceAtMost((layout.viewportEndOffset - layout.viewportStartOffset) / 2f)
            if (zona <= 0f || drag.asal == -1) continue
            val atas = (layout.viewportStartOffset + zona - drag.jari) / zona
            val bawah = (drag.jari - layout.viewportEndOffset + zona) / zona
            val arah = bawah.coerceIn(0f, 1f) - atas.coerceIn(0f, 1f)
            if (arah != 0f) {
                list.dispatchRawDelta(arah * lajuMaks * detik)
                drag.perbaruiTujuan(list)
            }
        }
    }
    LazyColumn(modifier.fillMaxSize(), state = list, userScrollEnabled = drag.asal == -1,
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QueueToggle(Icons.Filled.Shuffle, "Acak", isShuffle, Modifier.weight(1f), onToggleShuffle)
                QueueToggle(if (repeatMode == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    if (repeatMode == RepeatMode.ONE) "Ulangi satu" else "Ulangi", repeatMode != RepeatMode.OFF,
                    Modifier.weight(1f), onChangeRepeatMode)
                QueueToggle(Icons.Filled.Radio, "Radio / lanjut otomatis", isAutoRadioEnabled, Modifier.weight(1f), onToggleAutoRadio)
                QueueToggle(Icons.Filled.GraphicEq, "AutoMix", autoMixEnabled, Modifier.weight(1f), onToggleAutoMix)
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Lanjut Diputar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = QueueText)
                    Text(if (isRadioQueue) "Dari Radio" else "Dari Antrean", fontSize = 16.sp, color = QueueSecondary)
                }
                TextButton(onClick = onClearQueue, enabled = upcoming.isNotEmpty() && !menunggu && drag.asal == -1) {
                    Text("Bersihkan", fontSize = 14.sp, color = if (upcoming.isNotEmpty()) QueueText else QueueSecondary)
                }
            }
            if (!bolehPindah || gagalPindah) {
                Text(if (!bolehPindah) "Urutan tidak bisa diubah saat Bareng."
                    else "Urutan belum bisa diubah. Coba lagi.", color = QueueSecondary, fontSize = 13.sp)
            }
        }
        if (upcoming.isEmpty()) {
            item { Text("Tidak ada lagu berikutnya dalam antrean", fontSize = 14.sp, color = QueueSecondary) }
        }
        val slotAwal = 1 // Header menempati slot pertama LazyColumn.
        itemsIndexed(upcoming, key = { offset, _ -> keys[offset] }) { offset, lagu ->
            val index = indeksAbsolutAntrean(currentIndex, queue.size, offset) ?: return@itemsIndexed
            val slot = slotAwal + offset
            val digeser = drag.asal == slot
            val bisaTarik = bolehPindah && upcoming.size > 1
            val hapusTerbaru by rememberUpdatedState(onRemove)
            val indeksHapusTerbaru by rememberUpdatedState(index)
            val laguHapusTerbaru by rememberUpdatedState(lagu)
            val moveTerbaru by rememberUpdatedState(onMove)
            val sedangMenunggu by rememberUpdatedState(menunggu)
            val blokirHapus by rememberUpdatedState(menunggu || drag.asal != -1)
            val pinnable = LocalPinnableContainer.current
            val jarakBaris = with(density) { 4.dp.toPx() }
            val dismiss = rememberSwipeToDismissBoxState(confirmValueChange = { nilai ->
                when (nilai) {
                    SwipeToDismissBoxValue.Settled -> true
                    SwipeToDismissBoxValue.StartToEnd -> false
                    SwipeToDismissBoxValue.EndToStart -> !blokirHapus && hapusTerbaru(indeksHapusTerbaru, laguHapusTerbaru)
                }
            })
            SwipeToDismissBox(
                state = dismiss,
                enableDismissFromStartToEnd = false,
                gesturesEnabled = drag.asal == -1 && !menunggu,
                modifier = Modifier.zIndex(if (digeser) 1f else 0f).offset {
                    IntOffset(0, drag.offsetBaris(list, slot).roundToInt())
                }.clip(RoundedCornerShape(10.dp)),
                backgroundContent = {
                    if (dismiss.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                        Box(Modifier.fillMaxSize().background(QueueDestructive).padding(end = 14.dp),
                            contentAlignment = Alignment.CenterEnd) {
                            Icon(AppIcons.Delete, null, tint = QueueBackground)
                        }
                    }
                }
            ) {
                Row(Modifier.fillMaxWidth().background(QueueBackground)
                    .clickable(enabled = !menunggu && drag.asal == -1) { onJumpTo(index) }
                    .semantics {
                        customActions = if (menunggu || drag.asal != -1) emptyList() else
                            listOf(CustomAccessibilityAction("Hapus dari antrean") { onRemove(index, lagu) })
                    }.padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    AlbumArt(lagu, Modifier.size(56.dp), RoundedCornerShape(10.dp), sizeDp = 56.dp, fallbackColor = QueueOutline)
                    Column(Modifier.weight(1f)) {
                        Text(lagu.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = QueueText,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(lagu.artist, fontSize = 15.sp, color = QueueSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    val handle = if (bisaTarik) Modifier.pointerInput(drag, slot, pinnable) {
                        var pin: androidx.compose.ui.layout.PinnableContainer.PinnedHandle? = null
                        try {
                            detectVerticalDragGestures(
                                onDragStart = { sentuh ->
                                    if (!sedangMenunggu && drag.asal == -1 && dismiss.dismissDirection == SwipeToDismissBoxValue.Settled) {
                                        val baris = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == slot }
                                        if (baris != null) {
                                            pin = pinnable?.pin()
                                            drag.mulai(slot, slotAwal, baris.offset, baris.size, jarakBaris,
                                                baris.offset + (baris.size - size.height) / 2f + sentuh.y)
                                        }
                                    }
                                },
                                onVerticalDrag = { change, delta ->
                                    if (drag.asal == slot) {
                                        change.consume()
                                        drag.geser(delta, list)
                                    }
                                },
                                onDragCancel = {
                                    if (drag.asal == slot) drag.reset()
                                    pin?.release()
                                    pin = null
                                },
                                onDragEnd = {
                                    if (drag.asal == slot) {
                                        val tujuan = drag.tujuan - slotAwal
                                        if (tujuan == offset) drag.reset() else {
                                            drag.lepas()
                                            menunggu = true
                                            moveTerbaru(currentIndex, queue, offset, tujuan) { berhasil ->
                                                menunggu = false
                                                if (!berhasil) {
                                                    drag.reset()
                                                    gagalPindah = true
                                                }
                                            }
                                        }
                                    }
                                    pin?.release()
                                    pin = null
                                }
                            )
                        } finally {
                            pin?.release()
                            if (drag.asal == slot) drag.reset()
                        }
                    } else Modifier
                    Box(Modifier.width(48.dp).height(48.dp).then(handle)
                        .alpha(if (bisaTarik && (!menunggu || digeser)) 1f else 0.45f), contentAlignment = Alignment.Center) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(2) { Box(Modifier.width(16.dp).height(2.dp).background(QueueSecondary, CircleShape)) }
                        }
                    }
                }
            }
        }
    }
}

private class TarikAntrean {
    var asal by mutableIntStateOf(-1)
        private set
    var tujuan by mutableIntStateOf(-1)
        private set
    var jari by mutableFloatStateOf(0f)
        private set
    var dilepas by mutableStateOf(false)
        private set
    private var slotAwal = 1
    private var tinggi = 0
    private var langkah = 0f
    private var jarakJari = 0f

    fun mulai(slot: Int, awal: Int, atas: Int, tinggiBaris: Int, jarakBaris: Float, posisiJari: Float) {
        slotAwal = awal
        tinggi = tinggiBaris
        langkah = tinggiBaris + jarakBaris
        jarakJari = posisiJari - atas
        jari = posisiJari
        tujuan = slot
        asal = slot
    }

    fun geser(delta: Float, list: LazyListState) {
        jari += delta
        perbaruiTujuan(list)
    }

    fun perbaruiTujuan(list: LazyListState) {
        val tengah = jari - jarakJari + tinggi / 2f
        val baris = list.layoutInfo.visibleItemsInfo.filter { it.index >= slotAwal }
        val lewatBawah = baris.lastOrNull { it.index > asal && tengah >= it.offset + it.size / 2f }
        val lewatAtas = baris.firstOrNull { it.index < asal && tengah <= it.offset + it.size / 2f }
        tujuan = lewatBawah?.index ?: lewatAtas?.index ?: asal
    }

    fun offsetBaris(list: LazyListState, slot: Int): Float = when {
        asal == -1 -> 0f
        slot == asal -> if (dilepas) (tujuan - asal) * langkah else {
            val terlihat = list.layoutInfo.visibleItemsInfo
            val atas = terlihat.firstOrNull { it.index == asal }?.offset?.toFloat()
                ?: terlihat.firstOrNull { it.index >= slotAwal }?.let { it.offset + (asal - it.index) * langkah }
            if (atas != null) jari - jarakJari - atas else 0f
        }
        slot > asal && slot <= tujuan -> -langkah
        slot < asal && slot >= tujuan -> langkah
        else -> 0f
    }

    fun lepas() { dilepas = true }

    fun reset() {
        asal = -1
        tujuan = -1
        dilepas = false
    }
}

@Composable
private fun QueueToggle(icon: ImageVector, label: String, aktif: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.height(52.dp).clip(CircleShape).background(if (aktif) QueueText else QueueSurface)
        .then(if (aktif) Modifier else Modifier.border(1.dp, QueueOutline, CircleShape))
        .toggleable(value = aktif, role = Role.Button, onValueChange = { onClick() }), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = if (aktif) QueueBackground else QueueSecondary)
    }
}

@Composable
private fun QueueSongRow(
    song: Song,
    isCurrent: Boolean,
    onItemClick: () -> Unit,
    onRemove: (() -> Unit)?,
    showEqualizer: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isCurrent) SurfaceHigh else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onItemClick)
            .padding(horizontal = 10.dp, vertical = if (isCurrent) 10.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(song, Modifier.size(48.dp), RoundedCornerShape(10.dp), sizeDp = 48.dp)

        Spacer(modifier = Modifier.width(12.dp))

        // Judul & Artis
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = song.title,
                fontSize = if (isCurrent) 15.sp else 14.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (showEqualizer) {
            Text("≋", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent,
                modifier = Modifier.padding(horizontal = 8.dp))
        }

        // Durasi
        if (song.durationMs > 0L)
            Text(
                text = formatDurasi(song.durationMs),
                fontSize = 12.sp,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

        // Tombol Hapus per baris
        if (onRemove != null) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Delete,
                    contentDescription = "Hapus dari antrean",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
