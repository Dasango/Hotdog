package com.example.hotdog.feature.caja

data class EstadoLocal(
    val busqueda: String = "",
    val modoCategorias: Boolean = false,
    val lineas: List<LineaCarrito> = emptyList(),
    val ultimoProductoId: String? = null,
    val abiertas: Set<String> = emptySet(),
)
