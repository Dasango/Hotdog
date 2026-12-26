package com.example.hotdog.feature.inventario

import com.example.hotdog.core.model.Producto

data class InventarioEstado(
    val cargando: Boolean = true,
    val hayNegocio: Boolean = false,
    val esDueno: Boolean = false,
    val items: List<ItemStockGestion> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val productosCargados: Boolean = false,
) {
    val sinNegocio: Boolean
        get() = !cargando && !hayNegocio

    val accesoDenegado: Boolean
        get() = !cargando && hayNegocio && !esDueno

    val puedeGestionar: Boolean
        get() = !cargando && hayNegocio && esDueno
}
