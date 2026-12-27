package com.example.whisper.ui.components

enum class KeadaanDok { TERBUKA, MENCIUT }

class PelacakGulirDok(
    private val ambangMenciutDp: Float = AmbangMenciutDok,
    private val ambangBukaDp: Float = AmbangBukaDok
) {
    private var hasil = HasilDok(collapsed = false, akumulasi = 0f)

    fun onGulir(deltaDp: Float, diPalingAtas: Boolean, adaLagu: Boolean = true): KeadaanDok {
        if (diPalingAtas) {
            reset()
        } else {
            // Konvensi lama pelacak: delta positif berarti menuju bawah daftar.
            hasil = keputusanDok(hasil.akumulasi, -deltaDp, hasil.collapsed, adaLagu,
                ambang = ambangMenciutDp, ambangBuka = ambangBukaDp)
        }
        return if (hasil.collapsed) KeadaanDok.MENCIUT else KeadaanDok.TERBUKA
    }

    fun reset() {
        hasil = HasilDok(collapsed = false, akumulasi = 0f)
    }
}
