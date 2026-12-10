package com.example.hotdog.core.data.sync

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.remote.OrdenRemoteDataSource
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.database.dao.DevolucionDao
import com.example.hotdog.core.database.dao.ItemStockDao
import com.example.hotdog.core.database.dao.MesaDao
import com.example.hotdog.core.database.dao.MetodoPagoDao
import com.example.hotdog.core.database.dao.OrdenDao
import com.example.hotdog.core.database.dao.OrdenItemDao
import com.example.hotdog.core.database.dao.PagoDao
import com.example.hotdog.core.database.dao.ProductoDao
import com.example.hotdog.core.database.dao.UsuarioDao
import com.example.hotdog.core.model.Devolucion
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class EscuchaOrdenes(
    private val negocioId: String,
    private val ordenDao: OrdenDao,
    private val ordenItemDao: OrdenItemDao,
    private val pagoDao: PagoDao,
    private val devolucionDao: DevolucionDao,
    private val usuarioDao: UsuarioDao,
    private val mesaDao: MesaDao,
    private val productoDao: ProductoDao,
    private val itemStockDao: ItemStockDao,
    private val metodoPagoDao: MetodoPagoDao,
    private val remoto: OrdenRemoteDataSource,
    private val usuarioRemoto: UsuarioRemoteDataSource,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tareas = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val registros = mutableListOf<ListenerRegistration>()
    private val registrosDeItems = ConcurrentHashMap<String, ListenerRegistration>()
    private var pagos = emptyList<Pago>()
    private var devoluciones = emptyList<Devolucion>()

    fun iniciar(): Suscripcion {
        scope.launch {
            for (tarea in tareas) {
                runCatching { tarea() }
            }
        }
        registros += remoto.escucharOrdenes(negocioId) { lista ->
            tareas.trySend { alRecibirOrdenes(lista) }
        }
        registros += remoto.escucharPagos(negocioId) { lista ->
            tareas.trySend {
                pagos = lista
                aplicarPagos()
                aplicarDevoluciones()
            }
        }
        registros += remoto.escucharDevoluciones(negocioId) { lista ->
            tareas.trySend {
                devoluciones = lista
                aplicarDevoluciones()
            }
        }
        return Suscripcion { detener() }
    }

    private fun detener() {
        registros.forEach { it.remove() }
        registros.clear()
        registrosDeItems.values.forEach { it.remove() }
        registrosDeItems.clear()
        tareas.close()
        scope.cancel()
    }

    private suspend fun alRecibirOrdenes(lista: List<Orden>) {
        lista.map { it.usuarioId }.distinct()
            .filter { usuarioDao.obtener(it) == null }
            .forEach { id -> runCatching { usuarioRemoto.obtener(id) }.getOrNull()?.let { usuarioDao.guardar(it) } }
        val idsMesas = mesaDao.idsDeNegocio(negocioId).toSet()
        val validas = lista
            .filter { usuarioDao.obtener(it.usuarioId) != null }
            .map { it.copy(mesaId = it.mesaId?.takeIf { id -> id in idsMesas }) }
        ordenDao.guardarTodos(validas.map { it.toEntity() })

        val desde = System.currentTimeMillis() - DOS_DIAS
        val vigentes = validas.filter { it.estado == EstadoOrden.ABIERTA || it.creadaEn >= desde }.map { it.id }.toSet()
        registrosDeItems.keys.filter { it !in vigentes }.forEach { registrosDeItems.remove(it)?.remove() }
        vigentes.filter { !registrosDeItems.containsKey(it) }.forEach { ordenId ->
            registrosDeItems[ordenId] = remoto.escucharItems(negocioId, ordenId) { items ->
                tareas.trySend { alRecibirItems(ordenId, items) }
            }
        }
        aplicarPagos()
        aplicarDevoluciones()
    }

    private suspend fun alRecibirItems(ordenId: String, items: List<OrdenItem>) {
        if (ordenDao.obtener(ordenId) == null) return
        val idsProductos = productoDao.idsDeNegocio(negocioId).toSet()
        val idsStock = itemStockDao.idsDeNegocio(negocioId).toSet()
        val limpios = items.map {
            it.copy(
                productoId = it.productoId?.takeIf { id -> id in idsProductos },
                itemStockId = it.itemStockId?.takeIf { id -> id in idsStock },
            )
        }
        ordenItemDao.guardarTodos(limpios.map { it.toEntity() })
    }

    private suspend fun aplicarPagos() {
        val validos = pagos.filter {
            ordenDao.obtener(it.ordenId) != null && metodoPagoDao.obtener(it.metodoPagoId) != null
        }
        pagoDao.guardarTodos(validos.map { it.toEntity() })
    }

    private suspend fun aplicarDevoluciones() {
        val validas = devoluciones
            .filter { pagoDao.obtener(it.pagoId) != null }
            .map { it.copy(ordenItemId = it.ordenItemId?.takeIf { id -> ordenItemDao.obtener(id) != null }) }
        devolucionDao.guardarTodos(validas.map { it.toEntity() })
    }

    private companion object {
        const val DOS_DIAS = 172_800_000L
    }
}
