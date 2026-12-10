package com.example.hotdog.core.model

data class Orden(
    val id: String,
    val negocioId: String,
    val usuarioId: String,
    val mesaId: String? = null,
    val numero: Int,
    val estado: String = "abierta",
    val descuentoCentavos: Long = 0,
    val totalCentavos: Long,
    val creadaEn: Long,
)
