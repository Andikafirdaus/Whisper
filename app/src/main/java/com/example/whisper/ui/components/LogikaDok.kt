package com.example.whisper.ui.components

internal const val AmbangMenciutDok = 32f
internal const val AmbangBukaDok = 16f

internal data class HasilDok(val collapsed: Boolean, val akumulasi: Float)

/** Delta negatif berarti gulir menuju bawah daftar; positif berarti kembali ke atas. */
internal fun keputusanDok(
    akumulasi: Float,
    delta: Float,
    sedangCollapsed: Boolean,
    adaLagu: Boolean,
    ambang: Float = 40f,
    ambangBuka: Float = ambang
): HasilDok {
    if (!adaLagu) return HasilDok(collapsed = false, akumulasi = 0f)
    if (delta == 0f) return HasilDok(sedangCollapsed, akumulasi)

    val berbalik = (akumulasi < 0f && delta > 0f) || (akumulasi > 0f && delta < 0f)
    val total = if (berbalik) delta else akumulasi + delta
    return when {
        !sedangCollapsed && total <= -ambang -> HasilDok(collapsed = true, akumulasi = 0f)
        sedangCollapsed && total >= ambangBuka -> HasilDok(collapsed = false, akumulasi = 0f)
        else -> HasilDok(sedangCollapsed, total)
    }
}
