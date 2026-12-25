package com.example.whisper.ui.components

enum class KeadaanDok { TERBUKA, MENCIUT }

class PelacakGulirDok(
    private val ambangMenciutDp: Float = 32f,
    private val ambangBukaDp: Float = 16f
) {
    private var keadaan = KeadaanDok.TERBUKA
    private var akumulasi = 0f

    fun onGulir(deltaDp: Float, diPalingAtas: Boolean): KeadaanDok {
        if (diPalingAtas) {
            reset()
            return keadaan
        }
        if (deltaDp == 0f) return keadaan
        if ((deltaDp > 0f && akumulasi < 0f) || (deltaDp < 0f && akumulasi > 0f)) {
            akumulasi = 0f
        }
        akumulasi += deltaDp
        when {
            keadaan == KeadaanDok.TERBUKA && akumulasi >= ambangMenciutDp -> {
                keadaan = KeadaanDok.MENCIUT
                akumulasi = 0f
            }
            keadaan == KeadaanDok.MENCIUT && akumulasi <= -ambangBukaDp -> {
                keadaan = KeadaanDok.TERBUKA
                akumulasi = 0f
            }
        }
        return keadaan
    }

    fun reset() {
        keadaan = KeadaanDok.TERBUKA
        akumulasi = 0f
    }
}
