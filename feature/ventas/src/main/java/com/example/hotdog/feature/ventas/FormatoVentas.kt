package com.example.hotdog.feature.ventas

import com.example.hotdog.core.model.EstadoOrden
import java.util.Locale

object FormatoVentas {

    fun moneda(centavos: Long): String {
        val signo = if (centavos < 0) "-" else ""
        val absoluto = if (centavos < 0) -centavos else centavos
        return signo + String.format(
            Locale.US,
            "$%d.%02d",
            absoluto / 100,
            absoluto % 100,
        )
    }

    fun estado(estado: String): String = when (estado) {
        EstadoOrden.ABIERTA -> "Abierta"
        EstadoOrden.PAGADA -> "Pagada"
        EstadoOrden.DEVUELTA_PARCIAL -> "Devuelta parcial"
        EstadoOrden.ANULADA -> "Anulada"
        else -> estado.replaceFirstChar { it.uppercase() }
    }
}
