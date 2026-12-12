package com.example.hotdog.feature.caja

import com.example.hotdog.core.model.Producto

data class CajaEstado(
    val hayNegocio: Boolean = false,
    val busqueda: String = "",
    val productos: List<Producto> = emptyList(),
    val categorias: List<CategoriaMenu> = emptyList(),
    val cantidades: Map<String, Int> = emptyMap(),
    val ultimoProducto: Producto? = null,
    val cantidad: Int = 0,
)
