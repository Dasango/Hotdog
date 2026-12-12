package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.StockRemoteDataSource
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.database.dao.CompraDao
import com.example.hotdog.core.database.dao.ItemStockDao
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.ItemStock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StockRepositoryImpl(
    private val itemStockDao: ItemStockDao,
    private val compraDao: CompraDao,
    private val remoto: StockRemoteDataSource,
) : StockRepository {

    override fun observarItems(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarAlertas(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarEnAlerta(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarExtras(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarExtras(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarCompras(negocioId: String): Flow<List<Compra>> =
        compraDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarComprasDeItem(itemStockId: String): Flow<List<Compra>> =
        compraDao.observarDeItemStock(itemStockId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtener(id: String): ItemStock? = itemStockDao.obtener(id)?.toModel()

    override suspend fun guardar(item: ItemStock) {
        itemStockDao.guardar(item.toEntity())
        remoto.guardar(item)
    }

    override suspend fun ajustarCantidad(id: String, delta: Double) {
        itemStockDao.ajustarCantidad(id, delta)
        itemStockDao.obtener(id)?.let { remoto.guardar(it.toModel()) }
    }

    override suspend fun desactivar(item: ItemStock) {
        guardar(item.copy(activo = false))
    }

    override suspend fun registrarCompra(compra: Compra) {
        compraDao.guardar(compra.toEntity())
        remoto.guardarCompra(compra)
        ajustarCantidad(compra.itemStockId, compra.cantidad)
    }

    override suspend fun anularCompra(id: String) {
        val compra = compraDao.obtener(id)?.toModel() ?: return
        if (!compra.activo) return
        val anulada = compra.copy(activo = false)
        compraDao.guardar(anulada.toEntity())
        remoto.guardarCompra(anulada)
        ajustarCantidad(compra.itemStockId, -compra.cantidad)
    }

    override suspend fun totalCompras(negocioId: String, desde: Long, hasta: Long): Long =
        compraDao.totalCostos(negocioId, desde, hasta)

    override fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion =
        remoto.escucharCambios(negocioId, alCambiar)

    override suspend fun sincronizar(negocioId: String) {
        val items = remoto.obtenerTodos(negocioId)
        itemStockDao.guardarTodos(items.map { it.toEntity() })
        val idsItems = items.map { it.id }.toSet()
        compraDao.guardarTodos(remoto.obtenerCompras(negocioId).filter { it.itemStockId in idsItems }.map { it.toEntity() })
    }
}
