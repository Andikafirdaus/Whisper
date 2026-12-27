package com.example.whisper.ui.screens

internal enum class HalamanPengaturan {
    MENU, AKUN, PEMUTARAN, AUDIO, TAMPILAN, PENYIMPANAN, TENTANG
}

internal fun daftarMenuPengaturan(): List<List<HalamanPengaturan>> = listOf(
    listOf(HalamanPengaturan.AKUN),
    listOf(HalamanPengaturan.PEMUTARAN, HalamanPengaturan.AUDIO, HalamanPengaturan.TAMPILAN),
    listOf(HalamanPengaturan.PENYIMPANAN, HalamanPengaturan.TENTANG)
)

internal fun halamanSebelumnya(halaman: HalamanPengaturan): HalamanPengaturan? = when (halaman) {
    HalamanPengaturan.MENU -> null
    else -> HalamanPengaturan.MENU
}
