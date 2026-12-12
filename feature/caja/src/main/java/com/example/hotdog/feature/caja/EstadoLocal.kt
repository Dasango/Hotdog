package com.example.hotdog.feature.caja

data class EstadoLocal(
    val busqueda: String = "",
    val lineas: List<LineaCarrito> = emptyList(),
    val ultimoProductoId: String? = null,
    val categoriaSeleccionadaId: String? = null,
)
