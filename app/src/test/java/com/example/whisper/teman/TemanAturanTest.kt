package com.example.whisper.teman

import org.junit.Assert.assertEquals
import org.junit.Test

class TemanAturanTest {
    private val kodeSaya = "ABCD2345"
    private val kodeLain = "WXYZ6789"
    private val uidSaya = "uid-saya"
    private val uidLain = "uid-lain"

    @Test fun kodeTidakValidKarenaTerlaluPendek() {
        val hasil = putuskanTambahTeman(
            kodeInput = "ABCD",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KodeTidakValid, hasil)
    }

    @Test fun kodeTidakValidKarenaKarakterAmbigu() {
        val hasil = putuskanTambahTeman(
            kodeInput = "ABCD0OIL",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KodeTidakValid, hasil)
    }

    @Test fun kodeSendiriDikenaliDenganSpasiStripDanHurufKecil() {
        val hasil = putuskanTambahTeman(
            kodeInput = "ab-cd 23 45",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidSaya,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KodeSendiri, hasil)
    }

    @Test fun kodeSendiriDikenaliDariUidPemilik() {
        val hasil = putuskanTambahTeman(
            kodeInput = kodeLain,
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidSaya,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KodeSendiri, hasil)
    }

    @Test fun kodeTidakDitemukanJikaPemilikNull() {
        val hasil = putuskanTambahTeman(
            kodeInput = "wx-yz 6789",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = null,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KodeTidakDitemukan, hasil)
    }

    @Test fun sudahBertemanPrioritasDiAtasPermintaan() {
        val hasil = putuskanTambahTeman(
            kodeInput = kodeLain,
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = true,
            adaPermintaanDariDia = true,
            sudahMengirimKeDia = true
        )
        assertEquals(HasilTambahTeman.SudahBerteman, hasil)
    }

    @Test fun diaSudahMengirimKeSayaMenjadiTerimaSaja() {
        val hasil = putuskanTambahTeman(
            kodeInput = "wx yz-6789",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = false,
            adaPermintaanDariDia = true,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.TerimaSaja, hasil)
    }

    @Test fun sudahMengirimKeDiaMenjadiSudahMengirim() {
        val hasil = putuskanTambahTeman(
            kodeInput = kodeLain,
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = true
        )
        assertEquals(HasilTambahTeman.SudahMengirim, hasil)
    }

    @Test fun kirimPermintaanDenganNormalisasiSpasiStripHurufKecil() {
        val hasil = putuskanTambahTeman(
            kodeInput = "  wx-yz 67-89  ",
            kodeSendiri = kodeSaya,
            uidSaya = uidSaya,
            uidPemilik = uidLain,
            sudahBerteman = false,
            adaPermintaanDariDia = false,
            sudahMengirimKeDia = false
        )
        assertEquals(HasilTambahTeman.KirimPermintaan, hasil)
    }
}
