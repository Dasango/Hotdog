package com.example.hotdog.feature.menu

import java.util.Locale

object FormatoDinero {

    fun centavos(valor: Long): String =
        String.format(Locale.US, "$%d.%02d", valor / 100, valor % 100)
}
