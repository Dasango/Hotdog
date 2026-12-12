package com.example.hotdog.core.model

object MetodoPagoEspecial {
    const val EFECTIVO = "Efectivo"
    const val FIADO = "Fiado"
    const val REGALO = "Regalo"

    val BASE = listOf(EFECTIVO, FIADO, REGALO)

    fun esFiado(nombre: String?): Boolean = nombre == FIADO

    fun esRegalo(nombre: String?): Boolean = nombre == REGALO
}
