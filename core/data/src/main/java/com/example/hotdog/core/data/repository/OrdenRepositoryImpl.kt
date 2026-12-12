package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.OrdenRemoteDataSource
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.data.sync.EscuchaOrdenes
import com.example.hotdog.core.data.sync.Suscripcion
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
import com.example.hotdog.core.model.EstadoItem
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.MetodoPagoEspecial
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrdenRepositoryImpl(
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
) : OrdenRepository {

    override fun observarOrdenes(negocioId: String): Flow<List<Orden>> =
        ordenDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarOrdenesDeMesa(mesaId: String): Flow<List<Orden>> =
        ordenDao.observarDeMesa(mesaId).map { lista -> lista.map { it.toModel() } }

    override fun observarItems(ordenId: String): Flow<List<OrdenItem>> =
        ordenItemDao.observarDeOrden(ordenId).map { lista -> lista.map { it.toModel() } }

    override fun observarItemsPorEstado(negocioId: String, estado: String): Flow<List<OrdenItem>> =
        ordenItemDao.observarDeNegocioPorEstado(negocioId, estado).map { lista -> lista.map { it.toModel() } }

    override fun observarPagos(negocioId: String): Flow<List<Pago>> =
        pagoDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarDevoluciones(pagoId: String): Flow<List<Devolucion>> =
        devolucionDao.observarDePago(pagoId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtenerOrden(id: String): Orden? = ordenDao.obtener(id)?.toModel()

    override suspend fun obtenerItems(ordenId: String): List<OrdenItem> =
        ordenItemDao.obtenerDeOrden(ordenId).map { it.toModel() }

    override suspend fun obtenerPago(id: String): Pago? = pagoDao.obtener(id)?.toModel()

    override suspend fun obtenerPagosDeOrden(ordenId: String): List<Pago> =
        pagoDao.obtenerDeOrden(ordenId).map { it.toModel() }

    override suspend fun obtenerDevoluciones(pagoId: String): List<Devolucion> =
        devolucionDao.obtenerDePago(pagoId).map { it.toModel() }

    override suspend fun siguienteNumero(negocioId: String): Int = ordenDao.siguienteNumero(negocioId)

    override suspend fun totalVendido(negocioId: String, desde: Long, hasta: Long): Long =
        ordenDao.totalVendido(negocioId, desde, hasta)

    override suspend fun crearOrden(orden: Orden, items: List<OrdenItem>) {
        ordenDao.guardar(orden.toEntity())
        ordenItemDao.guardarTodos(items.map { it.toEntity() })
        remoto.guardarOrden(orden)
        items.forEach { remoto.guardarItem(orden.negocioId, it) }
    }

    override suspend fun guardarOrden(orden: Orden) {
        ordenDao.guardar(orden.toEntity())
        remoto.guardarOrden(orden)
    }

    override suspend fun cambiarEstadoOrden(id: String, estado: String) {
        ordenDao.cambiarEstado(id, estado)
        ordenDao.obtener(id)?.let { remoto.guardarOrden(it.toModel()) }
    }

    override suspend fun cambiarEstadoItem(id: String, estado: String) {
        ordenItemDao.cambiarEstado(id, estado)
        val item = ordenItemDao.obtener(id) ?: return
        val orden = ordenDao.obtener(item.ordenId) ?: return
        remoto.guardarItem(orden.negocioId, item.toModel())
    }

    override suspend fun registrarPago(pago: Pago) {
        pagoDao.insertar(pago.toEntity())
        val orden = ordenDao.obtener(pago.ordenId) ?: return
        remoto.guardarPago(orden.negocioId, pago)
    }

    override suspend fun registrarDevoluciones(devoluciones: List<Devolucion>) {
        if (devoluciones.isEmpty()) return
        devolucionDao.insertar(devoluciones.map { it.toEntity() })
        val pago = pagoDao.obtener(devoluciones.first().pagoId) ?: return
        val orden = ordenDao.obtener(pago.ordenId) ?: return
        devoluciones.forEach { remoto.guardarDevolucion(orden.negocioId, it) }
    }

    override fun observarFiadosPendientes(negocioId: String): Flow<List<Pago>> =
        pagoDao.observarFiadosPendientes(negocioId, MetodoPagoEspecial.FIADO).map { lista -> lista.map { it.toModel() } }

    override suspend fun saldarFiado(pagoId: String, metodoPagoId: String) {
        pagoDao.saldar(pagoId, metodoPagoId, System.currentTimeMillis())
        val pago = pagoDao.obtener(pagoId) ?: return
        val orden = ordenDao.obtener(pago.ordenId) ?: return
        remoto.guardarPago(orden.negocioId, pago.toModel())
    }

    override suspend fun anularOrden(id: String) {
        cambiarEstadoOrden(id, EstadoOrden.ANULADA)
    }

    override suspend fun anularItem(id: String) {
        cambiarEstadoItem(id, EstadoItem.ANULADO)
    }

    override fun escucharCambios(negocioId: String): Suscripcion =
        EscuchaOrdenes(
            negocioId = negocioId,
            ordenDao = ordenDao,
            ordenItemDao = ordenItemDao,
            pagoDao = pagoDao,
            devolucionDao = devolucionDao,
            usuarioDao = usuarioDao,
            mesaDao = mesaDao,
            productoDao = productoDao,
            itemStockDao = itemStockDao,
            metodoPagoDao = metodoPagoDao,
            remoto = remoto,
            usuarioRemoto = usuarioRemoto,
        ).iniciar()

    override suspend fun sincronizar(negocioId: String) {
        val ordenesRemotas = remoto.ordenes(negocioId)
        ordenesRemotas.map { it.usuarioId }.distinct()
            .filter { usuarioDao.obtener(it) == null }
            .forEach { id -> usuarioRemoto.obtener(id)?.let { usuarioDao.guardar(it) } }
        val idsMesas = mesaDao.idsDeNegocio(negocioId).toSet()
        val ordenes = ordenesRemotas
            .filter { usuarioDao.obtener(it.usuarioId) != null }
            .map { it.copy(mesaId = it.mesaId?.takeIf { id -> id in idsMesas }) }
        ordenDao.guardarTodos(ordenes.map { it.toEntity() })

        val idsProductos = productoDao.idsDeNegocio(negocioId).toSet()
        val idsStock = itemStockDao.idsDeNegocio(negocioId).toSet()
        val items = ordenes.flatMap { remoto.itemsDeOrden(negocioId, it.id) }.map {
            it.copy(
                productoId = it.productoId?.takeIf { id -> id in idsProductos },
                itemStockId = it.itemStockId?.takeIf { id -> id in idsStock },
            )
        }
        ordenItemDao.guardarTodos(items.map { it.toEntity() })

        val idsOrdenes = ordenes.map { it.id }.toSet()
        val pagos = remoto.pagos(negocioId)
            .filter { it.ordenId in idsOrdenes && metodoPagoDao.obtener(it.metodoPagoId) != null }
        pagoDao.guardarTodos(pagos.map { it.toEntity() })

        val idsPagos = pagos.map { it.id }.toSet()
        val idsItems = items.map { it.id }.toSet()
        val devoluciones = remoto.devoluciones(negocioId)
            .filter { it.pagoId in idsPagos }
            .map { it.copy(ordenItemId = it.ordenItemId?.takeIf { id -> id in idsItems }) }
        devolucionDao.guardarTodos(devoluciones.map { it.toEntity() })
    }
}
