package com.example.hotdog.feature.productos

import java.util.Locale
import kotlin.math.abs

object FormatoPrecioProductos {

    private val patronCentavos = Regex("^\\d+(?:[.,]\\d{1,2})?$")
    private val patronDecimal = Regex("^\\d+(?:[.,]\\d+)?$")

    fun formatearCentavos(valor: Long): String {
        val signo = if (valor < 0) "-" else ""
        val absoluto = abs(valor)
        return String.format(Locale.US, "%s$%d.%02d", signo, absoluto / 100, absoluto % 100)
    }

    fun parsearCentavos(texto: String): Long? {
        val limpio = texto.trim().removePrefix("$").trim()
        if (!patronCentavos.matches(limpio)) return null
        val partes = limpio.replace(',', '.').split('.')
        val entero = partes[0].toLongOrNull() ?: return null
        if (entero > (Long.MAX_VALUE - 99) / 100) return null
        val decimales = partes.getOrNull(1).orEmpty().padEnd(2, '0')
        val fraccion = if (decimales.isBlank()) 0L else decimales.toLongOrNull() ?: return null
        return entero * 100 + fraccion
    }

    fun parsearDecimal(texto: String): Double? {
        val limpio = texto.trim()
        if (!patronDecimal.matches(limpio)) return null
        val valor = limpio.replace(',', '.').toDoubleOrNull() ?: return null
        return valor.takeIf { it.isFinite() }
    }

    fun formatearCantidad(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString().replace('.', ',')
}
