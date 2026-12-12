package com.example.hotdog.core.model

data class ItemStock(
    val id: String,
    val negocioId: String,
    val nombre: String,
    val unidad: String = "",
    val cantidad: Double = 0.0,
    val alertaMinima: Double = 0.0,
    val vendibleComoExtra: Boolean = false,
    val precioExtraCentavos: Long? = null,
    val foto: String? = null,
    val activo: Boolean = true,
)
