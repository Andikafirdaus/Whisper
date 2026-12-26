package com.example.whisper.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.whisper.akun.AkunRepository
import com.example.whisper.akun.StatusAkun
import com.example.whisper.together.ListenTogetherManager
import com.example.whisper.together.TogetherPreferences
import com.example.whisper.together.TogetherStatus
import com.example.whisper.ui.theme.Accent
import com.example.whisper.ui.theme.Border
import com.example.whisper.ui.theme.ErrorBorder
import com.example.whisper.ui.theme.ErrorContainer
import com.example.whisper.ui.theme.OnAccent
import com.example.whisper.ui.theme.OnErrorContainer
import com.example.whisper.ui.theme.Surface
import com.example.whisper.ui.theme.SurfaceHigh
import com.example.whisper.ui.theme.TextMuted
import com.example.whisper.ui.theme.TextPrimary
import com.example.whisper.ui.theme.TextSecondary

/** Status ruang dan pengaturan nama panggilan untuk Dengar Bareng. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListenTogetherSheet(
    onDismiss: () -> Unit,
    onOpenTogether: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val uiState by ListenTogetherManager.uiState.collectAsStateWithLifecycle()
    val akun = remember(context) { AkunRepository.getInstance(context) }
    val statusAkun by akun.status.collectAsStateWithLifecycle()
    val prefs = remember(context) { TogetherPreferences(context) }

    var nicknameInput by remember { mutableStateOf(prefs.nickname) }
    var settingsSuccess by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceHigh,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Border)
            )
        },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (statusAkun !is StatusAkun.Masuk) {
                Text("Masuk dengan Google untuk memakai Bersama", color = TextPrimary)
                Button(onClick = { onDismiss(); onOpenSettings() }) { Text("Pengaturan") }
                return@Column
            }
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Group,
                        contentDescription = "Ikon dengar bareng",
                        tint = Accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Dengar Bareng",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }

                if (uiState.status == TogetherStatus.Terhubung) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Accent)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Terhubung",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnAccent
                            )
                        )
                    }
                }
            }

            // Pesan Galat Global
            if (uiState.pesanGalat != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ErrorContainer)
                        .border(1.dp, ErrorBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = uiState.pesanGalat ?: "Terjadi kesalahan",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OnErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            // Catatan lagu lokal
            if (uiState.localOnlyNote != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface)
                        .border(1.dp, Border, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = uiState.localOnlyNote ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary
                        )
                    )
                }
            }

            when (uiState.status) {
                TogetherStatus.Menghubungkan -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Accent,
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                            Text(
                                text = "Menghubungkan ke ruang...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextSecondary
                                )
                            )
                        }
                    }
                }

                TogetherStatus.Terhubung -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface)
                            .border(1.dp, Border, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Status pasangan online
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (uiState.isPartnerOnline) Color(0xFF4CAF50) else TextMuted)
                            )
                            val statusText = if (uiState.isPartnerOnline) {
                                val name = uiState.partnerName?.takeIf { it.isNotBlank() } ?: "Teman"
                                "$name terhubung"
                            } else {
                                "Menunggu pasangan"
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    color = if (uiState.isPartnerOnline) TextPrimary else TextSecondary,
                                    fontWeight = if (uiState.isPartnerOnline) FontWeight.SemiBold else FontWeight.Normal
                                )
                            )
                        }

                    }

                    // Tombol Keluar dari Ruang
                    OutlinedButton(
                        onClick = {
                            ListenTogetherManager.leaveRoom(context)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OnErrorContainer
                        ),
                        border = BorderStroke(1.dp, ErrorBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Keluar dari ruang",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                TogetherStatus.TidakTerhubung -> {
                    Button(onClick = { onDismiss(); onOpenTogether() }) { Text("Buka Bersama") }

                    // ── Bagian Nama Panggilan ─────────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface)
                            .border(1.dp, Border, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Nama panggilan",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceHigh)
                                .border(1.dp, Border, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (nicknameInput.isEmpty()) {
                                Text(
                                    text = "Aku",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                            BasicTextField(
                                value = nicknameInput,
                                onValueChange = {
                                    nicknameInput = it
                                    settingsSuccess = false
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                ),
                                cursorBrush = SolidColor(TextPrimary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (settingsSuccess) {
                            Text(
                                text = "Nama panggilan berhasil disimpan",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF81C784),
                                    fontSize = 12.sp
                                )
                            )
                        }

                        Button(
                            onClick = {
                                prefs.nickname = nicknameInput.ifBlank { "Aku" }
                                settingsSuccess = true
                                keyboardController?.hide()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceHigh,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Simpan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
