package com.example.hotdog.feature.inventario

import com.example.hotdog.core.model.ItemStock

data class ItemStockGestion(
    val item: ItemStock,
    val enAlerta: Boolean,
)

data class DatosItemStock(
    val id: String?,
    val nombre: String,
    val unidad: String,
    val minimo: Double,
    val esExtra: Boolean,
    val precioExtraCentavos: Long?,
    val productosSeleccionados: Set<String>,
)
