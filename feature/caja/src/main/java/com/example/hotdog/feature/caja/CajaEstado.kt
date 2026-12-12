package com.example.hotdog.feature.caja

import com.example.hotdog.core.model.Producto

data class CajaEstado(
    val hayNegocio: Boolean = false,
    val busqueda: String = "",
    val modoCategorias: Boolean = false,
    val productos: List<Producto> = emptyList(),
    val categorias: List<CategoriaMenu> = emptyList(),
    val lineas: List<LineaCarritoUi> = emptyList(),
    val ultimoProducto: Producto? = null,
    val cantidad: Int = 0,
    val totalCentavos: Long = 0,
)
