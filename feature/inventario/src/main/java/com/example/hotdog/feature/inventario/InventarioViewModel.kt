package com.example.hotdog.feature.inventario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class InventarioViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as InventarioDependencias
    private val estadoLocal = MutableStateFlow(InventarioEstado())
    val estado: StateFlow<InventarioEstado> = estadoLocal

    private var trabajoDatos: Job? = null
    private var trabajoProductos: Job? = null
    private var trabajoListaProductos: Job? = null

    init {
        viewModelScope.launch {
            combine(
                dependencias.sesion.negocioActivo,
                dependencias.sesion.rolActivo,
            ) { negocioId, rol ->
                negocioId to rol
            }.collect { (negocioId, rol) ->
                actualizarSesion(negocioId, rol)
            }
        }
    }

    private fun actualizarSesion(negocioId: String?, rol: String?) {
        trabajoDatos?.cancel()
        trabajoDatos = null
        trabajoProductos?.cancel()
        trabajoProductos = null
        trabajoListaProductos?.cancel()
        trabajoListaProductos = null
        when {
            negocioId == null -> estadoLocal.value = InventarioEstado(
                cargando = false,
                hayNegocio = false,
                esDueno = false,
            )
            rol != Rol.DUENO -> estadoLocal.value = InventarioEstado(
                cargando = false,
                hayNegocio = true,
                esDueno = false,
            )
            else -> {
                estadoLocal.value = InventarioEstado(
                    cargando = true,
                    hayNegocio = true,
                    esDueno = true,
                )
                observarDatos(negocioId)
            }
        }
    }

    private fun observarDatos(negocioId: String) {
        trabajoDatos = viewModelScope.launch {
            dependencias.stockRepository.observarItems(negocioId).collect { items ->
                val gestion = items
                    .filter { it.activo }
                    .sortedBy { it.nombre.lowercase() }
                    .map { item ->
                        ItemStockGestion(
                            item = item,
                            enAlerta = item.cantidad <= item.alertaMinima,
                        )
                    }
                estadoLocal.update { actual ->
                    actual.copy(cargando = false, items = gestion)
                }
            }
        }
        trabajoProductos = viewModelScope.launch {
            dependencias.catalogoRepository.observarCategorias(negocioId).collect { categorias ->
                trabajoListaProductos?.cancel()
                trabajoListaProductos = null
                if (categorias.isEmpty()) {
                    estadoLocal.update { actual ->
                        actual.copy(productos = emptyList(), productosCargados = true)
                    }
                } else {
                    val flujos = categorias.map {
                        dependencias.catalogoRepository.observarProductosDeCategoria(it.id)
                    }
                    trabajoListaProductos = viewModelScope.launch {
                        combine(flujos) { listas ->
                            listas.flatMap { it.toList() }
                        }.collect { productos ->
                            val activos = productos
                                .filter { it.activo }
                                .sortedBy { it.nombre.lowercase() }
                            estadoLocal.update { actual ->
                                actual.copy(productos = activos, productosCargados = true)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun negocioDueno(): String? {
        val negocioId = dependencias.sesion.negocioActivo.value ?: return null
        if (dependencias.sesion.rolActivo.value != Rol.DUENO) return null
        return negocioId
    }

    fun cargarProductosAsociados(itemId: String, resultado: (Map<String, Double>?, Int?) -> Unit) {
        if (negocioDueno() == null) {
            resultado(null, R.string.inventario_error_sin_permiso)
            return
        }
        viewModelScope.launch {
            val asociados = try {
                dependencias.catalogoRepository.observarProductosQueUsan(itemId)
                    .first()
                    .filter { it.activo }
                    .associate { it.productoId to it.cantidad }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                null
            }
            if (asociados == null) {
                resultado(null, R.string.inventario_error_cargar_productos)
            } else {
                resultado(asociados, null)
            }
        }
    }

    fun guardarItem(datos: DatosItemStock, resultado: (Int?) -> Unit) {
        val negocioId = negocioDueno()
        if (negocioId == null) {
            resultado(R.string.inventario_error_sin_permiso)
            return
        }
        val nombre = datos.nombre.trim()
        if (nombre.isEmpty()) {
            resultado(R.string.inventario_error_nombre_vacio)
            return
        }
        if (datos.minimo.isNaN() || datos.minimo.isInfinite() || datos.minimo < 0.0) {
            resultado(R.string.inventario_error_minimo)
            return
        }
        val precioExtra = if (datos.esExtra) datos.precioExtraCentavos else null
        if (datos.esExtra && (precioExtra == null || precioExtra <= 0L)) {
            resultado(R.string.inventario_error_precio_extra)
            return
        }
        viewModelScope.launch {
            val error = try {
                val activos = dependencias.stockRepository.observarItems(negocioId).first()
                val duplicado = activos.any { item ->
                    item.id != datos.id && item.nombre.trim().equals(nombre, ignoreCase = true)
                }
                if (duplicado) {
                    R.string.inventario_error_nombre_duplicado
                } else {
                    val existente = if (datos.id != null) {
                        dependencias.stockRepository.obtener(datos.id)
                    } else {
                        null
                    }
                    if (datos.id != null && (existente == null || !existente.activo || existente.negocioId != negocioId)) {
                        R.string.inventario_error_no_encontrado
                    } else {
                        val item = if (existente != null) {
                            existente.copy(
                                nombre = nombre,
                                unidad = datos.unidad.trim(),
                                alertaMinima = datos.minimo,
                                vendibleComoExtra = datos.esExtra,
                                precioExtraCentavos = precioExtra,
                            )
                        } else {
                            ItemStock(
                                id = UUID.randomUUID().toString(),
                                negocioId = negocioId,
                                nombre = nombre,
                                unidad = datos.unidad.trim(),
                                cantidad = 0.0,
                                alertaMinima = datos.minimo,
                                vendibleComoExtra = datos.esExtra,
                                precioExtraCentavos = precioExtra,
                            )
                        }
                        dependencias.stockRepository.guardar(item)
                        val productosValidos = estadoLocal.value.productos.map { it.id }.toSet()
                        val seleccionados = datos.productosSeleccionados.filter { it in productosValidos }.toSet()
                        guardarAsociaciones(negocioId, item.id, seleccionados)
                        null
                    }
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.inventario_error_guardar
            }
            resultado(error)
        }
    }

    private suspend fun guardarAsociaciones(
        negocioId: String,
        itemId: String,
        seleccionados: Set<String>,
    ) {
        val actuales = dependencias.catalogoRepository.observarProductosQueUsan(itemId)
            .first()
            .filter { it.activo }
        actuales.filter { it.productoId !in seleccionados }.forEach { ingrediente ->
            dependencias.catalogoRepository.desactivarIngrediente(ingrediente)
        }
        seleccionados.forEach { productoId ->
            val actual = actuales.firstOrNull { it.productoId == productoId }
            val cantidad = actual?.cantidad ?: 1.0
            dependencias.catalogoRepository.guardarIngrediente(
                IngredienteProducto(
                    negocioId = negocioId,
                    productoId = productoId,
                    itemStockId = itemId,
                    cantidad = cantidad,
                    activo = true,
                )
            )
        }
    }

    fun registrarCompra(
        itemId: String,
        cantidad: Double,
        costoCentavos: Long,
        resultado: (Int?) -> Unit,
    ) {
        val negocioId = negocioDueno()
        if (negocioId == null) {
            resultado(R.string.inventario_error_sin_permiso)
            return
        }
        val usuarioId = dependencias.sesion.usuarioId
        if (usuarioId == null || usuarioId.isBlank()) {
            resultado(R.string.inventario_error_sin_permiso)
            return
        }
        if (cantidad.isNaN() || cantidad.isInfinite() || cantidad <= 0.0) {
            resultado(R.string.inventario_error_cantidad_compra)
            return
        }
        if (costoCentavos < 0L) {
            resultado(R.string.inventario_error_costo)
            return
        }
        viewModelScope.launch {
            val error = try {
                val item = dependencias.stockRepository.obtener(itemId)
                if (item == null || !item.activo || item.negocioId != negocioId) {
                    R.string.inventario_error_no_encontrado
                } else {
                    dependencias.stockRepository.registrarCompra(
                        Compra(
                            id = UUID.randomUUID().toString(),
                            negocioId = negocioId,
                            itemStockId = itemId,
                            cantidad = cantidad,
                            costoCentavos = costoCentavos,
                            usuarioId = usuarioId,
                            creadaEn = System.currentTimeMillis(),
                            activo = true,
                        )
                    )
                    null
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.inventario_error_guardar
            }
            resultado(error)
        }
    }

    fun ajustarCantidad(itemId: String, nuevaCantidad: Double, resultado: (Int?) -> Unit) {
        val negocioId = negocioDueno()
        if (negocioId == null) {
            resultado(R.string.inventario_error_sin_permiso)
            return
        }
        if (nuevaCantidad.isNaN() || nuevaCantidad.isInfinite()) {
            resultado(R.string.inventario_error_cantidad_ajuste)
            return
        }
        viewModelScope.launch {
            val error = try {
                val item = dependencias.stockRepository.obtener(itemId)
                if (item == null || !item.activo || item.negocioId != negocioId) {
                    R.string.inventario_error_no_encontrado
                } else {
                    dependencias.stockRepository.guardar(item.copy(cantidad = nuevaCantidad))
                    null
                }
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.inventario_error_guardar
            }
            resultado(error)
        }
    }
}
