package com.example.hotdog.core.model

data class IngredienteProducto(
    val negocioId: String,
    val productoId: String,
    val itemStockId: String,
    val cantidad: Double = 1.0,
    val activo: Boolean = true,
)
