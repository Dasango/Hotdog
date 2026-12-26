package com.example.hotdog.feature.inventario

import java.math.BigDecimal
import java.util.Locale

object FormatoInventario {

    fun centavos(valor: Long): String =
        String.format(Locale.US, "$%d.%02d", valor / 100, valor % 100)

    fun edicionMonto(valor: Long): String =
        String.format(Locale.US, "%d.%02d", valor / 100, valor % 100)

    fun cantidad(valor: Double): String =
        BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString()

    fun parsearDecimal(texto: String): Double? {
        val limpio = texto.trim().replace(',', '.')
        if (limpio.isEmpty()) return null
        var inicio = 0
        if (limpio.startsWith('-')) inicio = 1
        if (inicio == limpio.length) return null
        var puntos = 0
        for (posicion in inicio until limpio.length) {
            val caracter = limpio[posicion]
            if (caracter == '.') {
                puntos += 1
                if (puntos > 1) return null
            } else if (!caracter.isDigit()) {
                return null
            }
        }
        val valor = limpio.toDoubleOrNull() ?: return null
        if (valor.isNaN() || valor.isInfinite()) return null
        return valor
    }

    fun parsearCentavos(texto: String): Long? {
        val limpio = texto.trim().replace(',', '.')
        if (limpio.isEmpty()) return null
        val partes = limpio.split('.')
        if (partes.size > 2) return null
        val enteros = partes[0]
        if (enteros.isEmpty() || enteros.any { !it.isDigit() }) return null
        val decimales = partes.getOrNull(1).orEmpty()
        if (decimales.length > 2 || decimales.any { !it.isDigit() }) return null
        val pesos = enteros.toLongOrNull() ?: return null
        val centavos = decimales.padEnd(2, '0').toLongOrNull() ?: return null
        if (pesos > (Long.MAX_VALUE - centavos) / 100L) return null
        return pesos * 100L + centavos
    }
}
