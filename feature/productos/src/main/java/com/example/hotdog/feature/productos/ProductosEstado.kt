package com.example.hotdog.feature.productos

import androidx.annotation.StringRes
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Producto

object AccesoProductos {
    const val CARGANDO = "cargando"
    const val SIN_NEGOCIO = "sin_negocio"
    const val ACCESO_DENEGADO = "acceso_denegado"
    const val LISTO = "listo"
}

object VistaProductos {
    const val PRODUCTOS = "productos"
    const val CATEGORIAS = "categorias"
}

data class IngredienteSeleccionado(
    val itemStockId: String,
    val cantidad: String,
)

data class IngredienteResumenUi(
    val itemStockId: String,
    val nombre: String?,
    val cantidad: Double,
)

data class ProductoUi(
    val producto: Producto,
    val nombreCategoria: String,
    val ingredientes: List<IngredienteResumenUi> = emptyList(),
)

data class ProductosEstado(
    val acceso: String = AccesoProductos.CARGANDO,
    val vista: String = VistaProductos.PRODUCTOS,
    val busqueda: String = "",
    val categoriaSeleccionadaId: String? = null,
    val categorias: List<Categoria> = emptyList(),
    val categoriasFiltradas: List<Categoria> = emptyList(),
    val productos: List<ProductoUi> = emptyList(),
    val itemsStock: List<ItemStock> = emptyList(),
    val ingredientesPorProducto: Map<String, List<IngredienteProducto>> = emptyMap(),
    val sinCategorias: Boolean = false,
    val sinProductos: Boolean = false,
    val sinResultados: Boolean = false,
    val categoriasSinResultados: Boolean = false,
    val evento: ProductosEvento? = null,
)

sealed interface ProductosEvento {
    data class Error(@StringRes val mensaje: Int) : ProductosEvento
    data class CategoriaGuardada(val categoria: Categoria) : ProductosEvento
    data object ProductoGuardado : ProductosEvento
    data class ItemStockCreado(val item: ItemStock) : ProductosEvento
    data object ProductoDesactivado : ProductosEvento
    data object CategoriaDesactivada : ProductosEvento
}
