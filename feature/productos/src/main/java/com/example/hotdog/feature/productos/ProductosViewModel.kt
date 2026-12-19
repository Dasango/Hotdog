package com.example.hotdog.feature.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Producto
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as ProductosDependencias

    private val filtros = MutableStateFlow(FiltrosProductos())

    private val evento = MutableStateFlow<ProductosEvento?>(null)

    val estado: StateFlow<ProductosEstado> = combine(
        dependencias.sesion.negocioActivo,
        dependencias.sesion.rolActivo,
    ) { negocioId, rol ->
        negocioId to rol
    }.flatMapLatest { (negocioId, rol) ->
        when {
            negocioId == null -> flowOf(ProductosEstado(acceso = AccesoProductos.SIN_NEGOCIO))
            rol != Rol.DUENO -> flowOf(ProductosEstado(acceso = AccesoProductos.ACCESO_DENEGADO))
            else -> observarGestion(negocioId)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProductosEstado(acceso = AccesoProductos.CARGANDO),
    )

    fun buscar(texto: String) {
        filtros.update { it.copy(busqueda = texto) }
    }

    fun filtrarPorCategoria(categoriaId: String?) {
        filtros.update { actual ->
            actual.copy(
                categoriaSeleccionadaId = when {
                    categoriaId == null -> null
                    actual.categoriaSeleccionadaId == categoriaId -> null
                    else -> categoriaId
                },
            )
        }
    }

    fun limpiarFiltros() {
        filtros.update { it.copy(busqueda = "", categoriaSeleccionadaId = null) }
    }

    fun cambiarVista(vista: String) {
        if (vista != VistaProductos.PRODUCTOS && vista != VistaProductos.CATEGORIAS) return
        filtros.update { it.copy(vista = vista) }
    }

    fun consumirEvento() {
        evento.value = null
    }

    fun guardarCategoria(id: String?, nombre: String) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            emitir(ProductosEvento.Error(R.string.productos_error_categoria_nombre))
            return
        }
        val categorias = estado.value.categorias
        val duplicada = categorias.any {
            it.id != id && it.nombre.trim().equals(nombreLimpio, ignoreCase = true)
        }
        if (duplicada) {
            emitir(ProductosEvento.Error(R.string.productos_error_categoria_duplicada))
            return
        }
        val negocioId = dependencias.sesion.negocioActivoId
        if (negocioId == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_generico))
            return
        }
        val categoria = if (id == null) {
            Categoria(
                id = UUID.randomUUID().toString(),
                negocioId = negocioId,
                nombre = nombreLimpio,
                orden = (categorias.maxOfOrNull { it.orden } ?: 0) + 1,
                activo = true,
            )
        } else {
            val actual = categorias.firstOrNull { it.id == id }
            if (actual == null) {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
                return
            }
            actual.copy(nombre = nombreLimpio)
        }
        viewModelScope.launch {
            runCatching {
                dependencias.catalogoRepository.guardarCategoria(categoria)
            }.onSuccess {
                emitir(ProductosEvento.CategoriaGuardada(categoria))
            }.onFailure {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
            }
        }
    }

    fun desactivarCategoria(id: String) {
        val categoria = estado.value.categorias.firstOrNull { it.id == id }
        if (categoria == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_generico))
            return
        }
        viewModelScope.launch {
            runCatching {
                dependencias.catalogoRepository.desactivarCategoria(categoria)
            }.onSuccess {
                emitir(ProductosEvento.CategoriaDesactivada)
            }.onFailure {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
            }
        }
    }

    fun guardarProducto(
        id: String?,
        nombre: String,
        precioTexto: String,
        categoriaId: String?,
        ingredientes: List<IngredienteSeleccionado>,
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            emitir(ProductosEvento.Error(R.string.productos_error_producto_nombre))
            return
        }
        val categoria = estado.value.categorias.firstOrNull { it.id == categoriaId }
        if (categoria == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_producto_categoria))
            return
        }
        val precioCentavos = FormatoPrecioProductos.parsearCentavos(precioTexto)
        if (precioCentavos == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_producto_precio))
            return
        }
        val itemsStock = estado.value.itemsStock.associateBy { it.id }
        val vistos = mutableSetOf<String>()
        val seleccionados = mutableListOf<Pair<ItemStock, Double>>()
        for (ingrediente in ingredientes) {
            if (!vistos.add(ingrediente.itemStockId)) {
                emitir(ProductosEvento.Error(R.string.productos_error_ingrediente_repetido))
                return
            }
            val item = itemsStock[ingrediente.itemStockId]
            if (item == null) {
                emitir(ProductosEvento.Error(R.string.productos_error_ingrediente_no_disponible))
                return
            }
            val cantidad = FormatoPrecioProductos.parsearDecimal(ingrediente.cantidad)
            if (cantidad == null || cantidad <= 0.0) {
                emitir(ProductosEvento.Error(R.string.productos_error_ingrediente_cantidad))
                return
            }
            seleccionados += item to cantidad
        }
        val negocioId = dependencias.sesion.negocioActivoId
        if (negocioId == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_generico))
            return
        }
        viewModelScope.launch {
            runCatching {
                val producto = if (id == null) {
                    Producto(
                        id = UUID.randomUUID().toString(),
                        categoriaId = categoria.id,
                        nombre = nombreLimpio,
                        precioCentavos = precioCentavos,
                        activo = true,
                        visibleEnMenu = true,
                    )
                } else {
                    val actual = estado.value.productos.firstOrNull { it.producto.id == id }?.producto
                        ?: dependencias.catalogoRepository.obtenerProducto(id)
                    val encontrado = actual ?: error("Producto no encontrado")
                    encontrado.copy(
                        categoriaId = categoria.id,
                        nombre = nombreLimpio,
                        precioCentavos = precioCentavos,
                        activo = true,
                    )
                }
                dependencias.catalogoRepository.guardarProducto(negocioId, producto)
                val anteriores = dependencias.catalogoRepository.obtenerIngredientes(producto.id)
                val nuevos = seleccionados.map { (item, cantidad) ->
                    IngredienteProducto(
                        negocioId = negocioId,
                        productoId = producto.id,
                        itemStockId = item.id,
                        cantidad = cantidad,
                        activo = true,
                    )
                }
                nuevos.forEach { dependencias.catalogoRepository.guardarIngrediente(it) }
                val seleccionadosIds = seleccionados.map { it.first.id }.toSet()
                anteriores.filter { it.itemStockId !in seleccionadosIds }
                    .forEach { dependencias.catalogoRepository.desactivarIngrediente(it) }
            }.onSuccess {
                emitir(ProductosEvento.ProductoGuardado)
            }.onFailure {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
            }
        }
    }

    fun desactivarProducto(id: String) {
        val negocioId = dependencias.sesion.negocioActivoId
        if (negocioId == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_generico))
            return
        }
        viewModelScope.launch {
            runCatching {
                val producto = estado.value.productos.firstOrNull { it.producto.id == id }?.producto
                    ?: dependencias.catalogoRepository.obtenerProducto(id)
                val encontrado = producto ?: error("Producto no encontrado")
                dependencias.catalogoRepository.desactivarProducto(negocioId, encontrado)
            }.onSuccess {
                emitir(ProductosEvento.ProductoDesactivado)
            }.onFailure {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
            }
        }
    }

    fun crearItemStockRapido(
        nombre: String,
        unidad: String,
        alertaMinimaTexto: String,
        vendibleComoExtra: Boolean,
        precioExtraTexto: String,
    ) {
        val nombreLimpio = nombre.trim()
        if (nombreLimpio.isEmpty()) {
            emitir(ProductosEvento.Error(R.string.productos_error_item_nombre))
            return
        }
        val unidadLimpia = unidad.trim()
        if (unidadLimpia.isEmpty()) {
            emitir(ProductosEvento.Error(R.string.productos_error_item_unidad))
            return
        }
        val alertaTexto = alertaMinimaTexto.trim()
        val alertaMinima = if (alertaTexto.isEmpty()) {
            0.0
        } else {
            FormatoPrecioProductos.parsearDecimal(alertaTexto)
        }
        if (alertaMinima == null || alertaMinima < 0.0) {
            emitir(ProductosEvento.Error(R.string.productos_error_item_alerta))
            return
        }
        val precioExtraCentavos = if (vendibleComoExtra) {
            val precio = FormatoPrecioProductos.parsearCentavos(precioExtraTexto)
            if (precio == null) {
                emitir(ProductosEvento.Error(R.string.productos_error_item_extra))
                return
            }
            precio
        } else {
            null
        }
        val negocioId = dependencias.sesion.negocioActivoId
        if (negocioId == null) {
            emitir(ProductosEvento.Error(R.string.productos_error_generico))
            return
        }
        val item = ItemStock(
            id = UUID.randomUUID().toString(),
            negocioId = negocioId,
            nombre = nombreLimpio,
            unidad = unidadLimpia,
            cantidad = 0.0,
            alertaMinima = alertaMinima,
            vendibleComoExtra = vendibleComoExtra,
            precioExtraCentavos = precioExtraCentavos,
            activo = true,
        )
        viewModelScope.launch {
            runCatching {
                dependencias.stockRepository.guardar(item)
            }.onSuccess {
                emitir(ProductosEvento.ItemStockCreado(item))
            }.onFailure {
                emitir(ProductosEvento.Error(R.string.productos_error_generico))
            }
        }
    }

    private fun observarGestion(negocioId: String): Flow<ProductosEstado> {
        val categorias = dependencias.catalogoRepository.observarCategorias(negocioId)
        val productos = dependencias.catalogoRepository.observarMenu(negocioId)
        val itemsStock = dependencias.stockRepository.observarItems(negocioId)
        val ingredientes = productos.flatMapLatest { lista ->
            if (lista.isEmpty()) {
                flowOf(emptyMap())
            } else {
                combine(
                    lista.map { producto ->
                        dependencias.catalogoRepository.observarIngredientes(producto.id)
                            .map { ingredientesProducto -> producto.id to ingredientesProducto }
                    },
                ) { pares -> pares.toMap() }
            }
        }
        val datos = combine(categorias, productos, itemsStock, ingredientes) { cats, prods, items, ing ->
            DatosGestion(cats, prods, items, ing)
        }
        return combine(datos, filtros, evento) { actuales, filtrosActuales, eventoActual ->
            construirEstado(actuales, filtrosActuales, eventoActual)
        }
    }

    private fun construirEstado(
        datos: DatosGestion,
        filtrosActuales: FiltrosProductos,
        eventoActual: ProductosEvento?,
    ): ProductosEstado {
        val categorias = datos.categorias.sortedWith(
            compareBy<Categoria> { it.orden }.thenBy { it.nombre },
        )
        val texto = filtrosActuales.busqueda.trim()
        val categoriaSeleccionada = filtrosActuales.categoriaSeleccionadaId
            ?.takeIf { id -> categorias.any { it.id == id } }
        val nombresCategorias = categorias.associate { it.id to it.nombre }
        val itemsPorId = datos.itemsStock.associateBy { it.id }
        val categoriasFiltradas = categorias.filter { categoria ->
            texto.isEmpty() || categoria.nombre.contains(texto, ignoreCase = true)
        }
        val productos = datos.productos.filter { producto ->
            val nombreCategoria = nombresCategorias[producto.categoriaId].orEmpty()
            val coincideCategoria = categoriaSeleccionada == null || producto.categoriaId == categoriaSeleccionada
            val coincideTexto = texto.isEmpty() ||
                producto.nombre.contains(texto, ignoreCase = true) ||
                nombreCategoria.contains(texto, ignoreCase = true)
            coincideCategoria && coincideTexto
        }.map { producto ->
            val ingredientes = datos.ingredientesPorProducto[producto.id].orEmpty().map { ingrediente ->
                IngredienteResumenUi(
                    itemStockId = ingrediente.itemStockId,
                    nombre = itemsPorId[ingrediente.itemStockId]?.nombre,
                    cantidad = ingrediente.cantidad,
                )
            }
            ProductoUi(
                producto = producto,
                nombreCategoria = nombresCategorias[producto.categoriaId].orEmpty(),
                ingredientes = ingredientes,
            )
        }
        return ProductosEstado(
            acceso = AccesoProductos.LISTO,
            vista = filtrosActuales.vista,
            busqueda = filtrosActuales.busqueda,
            categoriaSeleccionadaId = categoriaSeleccionada,
            categorias = categorias,
            categoriasFiltradas = categoriasFiltradas,
            productos = productos,
            itemsStock = datos.itemsStock,
            ingredientesPorProducto = datos.ingredientesPorProducto,
            sinCategorias = categorias.isEmpty(),
            sinProductos = categorias.isNotEmpty() && datos.productos.isEmpty(),
            sinResultados = datos.productos.isNotEmpty() && productos.isEmpty(),
            categoriasSinResultados = categorias.isNotEmpty() && categoriasFiltradas.isEmpty(),
            evento = eventoActual,
        )
    }

    private fun emitir(eventoNuevo: ProductosEvento) {
        evento.value = eventoNuevo
    }

    private data class FiltrosProductos(
        val vista: String = VistaProductos.PRODUCTOS,
        val busqueda: String = "",
        val categoriaSeleccionadaId: String? = null,
    )

    private data class DatosGestion(
        val categorias: List<Categoria>,
        val productos: List<Producto>,
        val itemsStock: List<ItemStock>,
        val ingredientesPorProducto: Map<String, List<IngredienteProducto>>,
    )
}
