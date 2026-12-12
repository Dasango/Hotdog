package com.example.hotdog.core.model

data class Compra(
    val id: String,
    val negocioId: String,
    val itemStockId: String,
    val cantidad: Double,
    val costoCentavos: Long,
    val usuarioId: String,
    val creadaEn: Long,
    val activo: Boolean = true,
)
