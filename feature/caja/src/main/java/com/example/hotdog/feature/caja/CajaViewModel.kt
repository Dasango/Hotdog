package com.example.hotdog.feature.caja

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.Producto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class CajaViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as CajaDependencias

    private val local = MutableStateFlow(EstadoLocal())

    private val negocioActivo = dependencias.sesion.negocioActivo

    private val productos = negocioActivo.flatMapLatest { negocioId ->
        if (negocioId == null) {
            flowOf(emptyList())
        } else {
            dependencias.catalogoRepository.observarMenu(negocioId)
        }
    }

    private val categorias = negocioActivo.flatMapLatest { negocioId ->
        if (negocioId == null) {
            flowOf(emptyList())
        } else {
            dependencias.catalogoRepository.observarCategorias(negocioId)
        }
    }

    val estado: StateFlow<CajaEstado> =
        combine(productos, categorias, local, negocioActivo) { menu, lista, estadoLocal, negocioId ->
            construir(menu, lista, estadoLocal, negocioId != null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CajaEstado())

    fun buscar(texto: String) {
        local.update { it.copy(busqueda = texto) }
    }

    fun cambiarModo(categorias: Boolean) {
        local.update { it.copy(modoCategorias = categorias) }
    }

    fun alternarCategoria(categoriaId: String) {
        local.update { actual ->
            val abiertas = if (categoriaId in actual.abiertas) {
                actual.abiertas - categoriaId
            } else {
                actual.abiertas + categoriaId
            }
            actual.copy(abiertas = abiertas)
        }
    }

    fun agregar(producto: Producto) {
        local.update { actual ->
            val existe = actual.lineas.any { it.productoId == producto.id }
            val lineas = if (existe) {
                actual.lineas.map {
                    if (it.productoId == producto.id) it.copy(cantidad = it.cantidad + 1) else it
                }
            } else {
                actual.lineas + LineaCarrito(producto.id, 1)
            }
            actual.copy(lineas = lineas, ultimoProductoId = producto.id)
        }
    }

    private fun construir(
        menu: List<Producto>,
        categorias: List<Categoria>,
        estadoLocal: EstadoLocal,
        hayNegocio: Boolean,
    ): CajaEstado {
        val texto = estadoLocal.busqueda.trim()
        val coincide = { producto: Producto ->
            texto.isEmpty() || producto.nombre.contains(texto, ignoreCase = true)
        }
        val porId = menu.associateBy { it.id }
        val porCategoria = menu.groupBy { it.categoriaId }
        val categoriasMenu = categorias.sortedBy { it.orden }.mapNotNull { categoria ->
            val lista = porCategoria[categoria.id].orEmpty().filter(coincide)
            if (lista.isEmpty()) {
                null
            } else {
                CategoriaMenu(
                    categoria = categoria,
                    productos = lista,
                    abierta = texto.isNotEmpty() || categoria.id in estadoLocal.abiertas,
                )
            }
        }
        val lineas = estadoLocal.lineas.mapNotNull { linea ->
            porId[linea.productoId]?.let { LineaCarritoUi(it, linea.cantidad) }
        }
        return CajaEstado(
            hayNegocio = hayNegocio,
            busqueda = estadoLocal.busqueda,
            modoCategorias = estadoLocal.modoCategorias,
            productos = menu.filter(coincide),
            categorias = categoriasMenu,
            lineas = lineas,
            ultimoProducto = estadoLocal.ultimoProductoId?.let { porId[it] },
            cantidad = lineas.sumOf { it.cantidad },
            totalCentavos = lineas.sumOf { it.subtotalCentavos },
        )
    }
}
