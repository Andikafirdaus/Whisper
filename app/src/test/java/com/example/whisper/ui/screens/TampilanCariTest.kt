package com.example.whisper.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class TampilanCariTest {
    @Test fun awalMenampilkanJelajah() {
        assertEquals(TampilanCari.Jelajah, tentukanTampilanCari(false, "", false, false))
    }

    @Test fun fokusTanpaKueri() {
        assertEquals(TampilanCari.Fokus, tentukanTampilanCari(true, "", false, false))
    }

    @Test fun spasiSajaTetapFokus() {
        assertEquals(TampilanCari.Fokus, tentukanTampilanCari(true, " \t ", true, false))
    }

    @Test fun mengetikMenampilkanSaran() {
        assertEquals(TampilanCari.Saran, tentukanTampilanCari(true, "jazz", true, false))
    }

    @Test fun pencarianYangDikirimMenampilkanHasil() {
        assertEquals(TampilanCari.Hasil, tentukanTampilanCari(true, "jazz", false, true))
    }

    @Test fun batalDariFokus() {
        assertEquals(TampilanCari.Jelajah, tentukanTampilanCari(false, "", true, false))
    }

    @Test fun batalDariSaran() {
        assertEquals(TampilanCari.Jelajah, tentukanTampilanCari(false, "jazz", true, false))
    }

    @Test fun batalDariHasil() {
        assertEquals(TampilanCari.Jelajah, tentukanTampilanCari(false, "jazz", false, true))
    }
}
