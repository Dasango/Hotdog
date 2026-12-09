package com.example.hotdog.core.model

data class Devolucion(
    val id: String,
    val pagoId: String,
    val ordenItemId: String? = null,
    val cantidad: Int,
    val montoCentavos: Long,
    val motivo: String,
    val creadaEn: Long,
)
