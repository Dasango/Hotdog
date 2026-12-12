package com.example.hotdog.core.model

data class OrdenItem(
    val id: String,
    val ordenId: String,
    val productoId: String? = null,
    val itemStockId: String? = null,
    val nombre: String,
    val cantidad: Int,
    val precioUnitarioCentavos: Long,
    val nota: String? = null,
    val estado: String = EstadoItem.PENDIENTE,
)
