package com.example.whisper.utils

import com.example.whisper.viewmodels.JenisGagalUpdate
import com.example.whisper.viewmodels.StatusUpdate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class UpdatePolicyTest {
    private val repo = "https://github.com/Andikafirdaus/Whisper/"
    private val page = "${repo}releases/latest"
    private val apk = "${repo}releases/download/v2/Whisper.apk"
    private val hash = "ab".repeat(32)
    private val data = UpdateData(10, "2", 5, page, apk, hash, "Baru")
    private fun json() = JSONObject().put("versionCode", 10).put("versionName", "2")
        .put("minVersionCode", 5).put("url", page).put("apkUrl", apk).put("sha256", hash).put("catatan", "Baru")
    private fun JSONObject.parse() = parseUpdate(toString())

    @Test fun parsingValid() = assertEquals(data, json().parse())
    @Test fun fieldHilang() { listOf("versionCode", "versionName", "url").forEach { assertNull(json().apply { remove(it) }.parse()) } }
    @Test fun versiBukanAngka() = assertNull(json().put("versionCode", "10").parse())
    @Test fun versiPecahan() = assertNull(json().put("versionCode", 10.5).parse())
    @Test fun versiNol() = assertNull(json().put("versionCode", 0).parse())
    @Test fun namaKosong() = assertNull(json().put("versionName", " ").parse())
    @Test fun minimumHilang() = assertEquals(data.copy(minVersionCode = 0), json().apply { remove("minVersionCode") }.parse())
    @Test fun minimumSalahTipe() = assertNull(json().put("minVersionCode", "5").parse())
    @Test fun urlTidakValidMembatalkanParsing() = assertNull(json().put("url", "http://github.com").parse())
    @Test fun apkTidakValidDibuang() = assertEquals(data.copy(apkUrl = null), json().put("apkUrl", page).parse())
    @Test fun hashTidakValidDibuang() = assertEquals(data.copy(sha256 = null), json().put("sha256", "z".repeat(64)).parse())
    @Test fun catatanDipotong() = assertEquals("a".repeat(300), json().put("catatan", "a".repeat(400)).parse()?.catatan)
    @Test fun jsonRusak() = assertNull(parseUpdate("{\"versionCode\":"))
    @Test fun jsonAdaEkor() = assertNull(parseUpdate(json().toString() + "{}"))
    @Test fun jsonKutipTunggalDitolak() = assertNull(parseUpdate(json().toString().replace('"', '\'')))
    @Test fun jsonKomaAkhirDitolak() = assertNull(parseUpdate(json().toString().dropLast(1) + ",}"))
    @Test fun jsonCatatanDenganEscape() {
        val catatan = "Baris satu\nBaris \"dua\" dan \\"
        assertEquals(catatan, json().put("catatan", catatan).parse()?.catatan)
    }
    @Test fun urlBenar() = assertTrue(urlUpdateValid(page))
    @Test fun urlHttp() = assertFalse(urlUpdateValid(page.replace("https:", "http:")))
    @Test fun urlDomainLain() = assertFalse(urlUpdateValid(page.replace("github.com", "example.org")))
    @Test fun urlAwalanMirip() = assertFalse(urlUpdateValid(page.replace("Whisper/", "WhisperCopy/")))
    @Test fun apkBenar() = assertTrue(apkUrlValid(apk))
    @Test fun apkHttp() = assertFalse(apkUrlValid(apk.replace("https:", "http:")))
    @Test fun apkDomainLain() = assertFalse(apkUrlValid(apk.replace("github.com", "github.com.example.org")))
    @Test fun apkAwalanMirip() = assertFalse(apkUrlValid(apk.replace("download/", "downloads/")))
    @Test fun apkTidakBolehKeluarJalur() = assertFalse(apkUrlValid(apk.replace("v2/", "%2E%2E/")))
    @Test fun versiLebihBaru() = assertEquals(KeputusanUpdate.Tidak, keputusanUpdate(11, data))
    @Test fun versiTepatSama() = assertEquals(KeputusanUpdate.Tidak, keputusanUpdate(10, data))
    @Test fun versiOpsional() = assertEquals(KeputusanUpdate.Opsional, keputusanUpdate(5, data))
    @Test fun versiPaksa() = assertEquals(KeputusanUpdate.Paksa, keputusanUpdate(4, data))
    @Test fun minimumDiAtasVersiTerbaru() = assertEquals(KeputusanUpdate.Paksa, keputusanUpdate(10, data.copy(minVersionCode = 11)))
    @Test fun penolakanVersiSama() = assertFalse(tampilkanUpdate(KeputusanUpdate.Opsional, 10, 10))
    @Test fun penolakanVersiLain() = assertTrue(tampilkanUpdate(KeputusanUpdate.Opsional, 10, 9))
    @Test fun paksaAbaikanPenolakan() = assertTrue(tampilkanUpdate(KeputusanUpdate.Paksa, 10, 10))
    @Test fun tanpaUpdateTidakTampil() = assertFalse(tampilkanUpdate(KeputusanUpdate.Tidak, 10, null))
    @Test fun totalTidakDiketahui() { assertNull(persenUnduh(4, -1)); assertNull(persenUnduh(0, 0)) }
    @Test fun progresNol() = assertEquals(0, persenUnduh(0, 10))
    @Test fun progresNormal() = assertEquals(25, persenUnduh(1, 4))
    @Test fun progresDibatasi() = assertEquals(100, persenUnduh(Long.MAX_VALUE, 9))
    @Test fun hashKosong() { assertTrue(cocokSha256(hash, null)); assertTrue(cocokSha256(hash, "")) }
    @Test fun hashSama() = assertTrue(cocokSha256(hash, hash))
    @Test fun hashBedaKapital() = assertTrue(cocokSha256(hash, hash.uppercase()))
    @Test fun hashBeda() = assertFalse(cocokSha256(hash, "cd".repeat(32)))
    @Test fun arsipCocok() { assertTrue(arsipValid("app", 10, "app", 10)); assertTrue(arsipValid("app", 11, "app", 10)) }
    @Test fun arsipPaketBeda() = assertFalse(arsipValid("other", 10, "app", 10))
    @Test fun arsipVersiRendah() = assertFalse(arsipValid("app", 9, "app", 10))
    @Test fun arsipNull() { assertFalse(arsipValid(null, 10, "app", 10)); assertFalse(arsipValid("app", null, "app", 10)) }

    @Test fun cekOtomatisPertamaBolehDimulai() =
        assertTrue(bolehMulaiCekUpdate(false, false, false, null, 0))

    @Test fun cekOtomatisSebelum30DetikDilewati() =
        assertFalse(bolehMulaiCekUpdate(false, false, false, 1_000, 30_999))

    @Test fun cekOtomatisTepat30DetikBolehDimulai() =
        assertTrue(bolehMulaiCekUpdate(false, false, false, 1_000, 31_000))

    @Test fun cekManualAbaikanThrottle() =
        assertTrue(bolehMulaiCekUpdate(true, false, false, 1_000, 1_001))

    @Test fun cekBerikutnyaDilewatiJikaCekMasihBerjalan() {
        for (manual in listOf(false, true)) {
            assertFalse(bolehMulaiCekUpdate(manual, true, false, null, 0))
        }
    }

    @Test fun cekDilewatiSelamaUnduhIzinAtauPasang() {
        val aktif = listOf(StatusUpdate.Mengunduh(null), StatusUpdate.PerluIzin, StatusUpdate.SiapPasang)
        for (status in aktif) {
            for (manual in listOf(false, true)) {
                assertFalse(bolehMulaiCekUpdate(manual, false, status.berjalan, null, 0))
            }
        }
    }

    @Test fun cekDiizinkanSaatAwalAtauSetelahGagalUnduh() {
        for (status in listOf(StatusUpdate.Awal, StatusUpdate.Gagal(JenisGagalUpdate.Unduh))) {
            assertTrue(bolehMulaiCekUpdate(false, false, status.berjalan, null, 0))
        }
    }

    @Test fun pesanManualMembedakanGagalDanSudahTerbaru() {
        assertEquals("Gagal memeriksa pembaruan. Periksa koneksi internet.", pesanCekManual(HasilCekUpdate.Gagal))
        val terbaru = HasilCekUpdate.Berhasil(data, keputusanUpdate(data.versionCode, data))
        assertEquals(KeputusanUpdate.Tidak, terbaru.keputusan)
        assertEquals("Aplikasi sudah versi terbaru.", pesanCekManual(terbaru))
        assertFalse(tampilkanHasilUpdate(terbaru, ditolakSesi = null, manual = true))
    }

    @Test fun hasilOpsionalDanPaksaTidakMemunculkanToast() {
        assertNull(pesanCekManual(HasilCekUpdate.Berhasil(data, KeputusanUpdate.Opsional)))
        assertNull(pesanCekManual(HasilCekUpdate.Berhasil(data, KeputusanUpdate.Paksa)))
    }

    @Test fun opsionalTampilLagiSetelahPenolakanSesiDireset() {
        val hasil = HasilCekUpdate.Berhasil(data, KeputusanUpdate.Opsional)
        assertFalse(tampilkanHasilUpdate(hasil, ditolakSesi = data.versionCode, manual = false))
        assertTrue(tampilkanHasilUpdate(hasil, ditolakSesi = null, manual = false))
    }

    @Test fun cekManualAbaikanPenolakanSesi() {
        val hasil = HasilCekUpdate.Berhasil(data, KeputusanUpdate.Opsional)
        assertTrue(tampilkanHasilUpdate(hasil, ditolakSesi = data.versionCode, manual = true))
    }

    @Test fun updatePaksaTidakTundukPadaPenolakanSesi() {
        val hasil = HasilCekUpdate.Berhasil(data, KeputusanUpdate.Paksa)
        assertTrue(tampilkanHasilUpdate(hasil, ditolakSesi = data.versionCode, manual = false))
    }
}
