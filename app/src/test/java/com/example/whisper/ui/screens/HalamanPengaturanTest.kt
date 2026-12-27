package com.example.whisper.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HalamanPengaturanTest {
    @Test fun menuMempertahankanUrutanGrupDanHalaman() {
        assertEquals(
            listOf(
                listOf(HalamanPengaturan.AKUN),
                listOf(HalamanPengaturan.PEMUTARAN, HalamanPengaturan.AUDIO, HalamanPengaturan.TAMPILAN),
                listOf(HalamanPengaturan.PENYIMPANAN, HalamanPengaturan.TENTANG)
            ),
            daftarMenuPengaturan()
        )
    }

    @Test fun semuaSubhalamanKembaliKeMenu() {
        HalamanPengaturan.entries.filter { it != HalamanPengaturan.MENU }.forEach { halaman ->
            assertEquals(halaman.name, HalamanPengaturan.MENU, halamanSebelumnya(halaman))
        }
    }

    @Test fun kembaliDariMenuKeluarDariPengaturan() {
        assertNull(halamanSebelumnya(HalamanPengaturan.MENU))
    }
}
