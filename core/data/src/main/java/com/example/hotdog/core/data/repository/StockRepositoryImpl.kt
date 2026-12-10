package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.StockRemoteDataSource
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.database.dao.ItemStockDao
import com.example.hotdog.core.model.ItemStock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StockRepositoryImpl(
    private val itemStockDao: ItemStockDao,
    private val remoto: StockRemoteDataSource,
) : StockRepository {

    override fun observarItems(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarAlertas(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarEnAlerta(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarExtras(negocioId: String): Flow<List<ItemStock>> =
        itemStockDao.observarExtras(negocioId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtener(id: String): ItemStock? = itemStockDao.obtener(id)?.toModel()

    override suspend fun guardar(item: ItemStock) {
        itemStockDao.guardar(item.toEntity())
        remoto.guardar(item)
    }

    override suspend fun ajustarCantidad(id: String, delta: Double) {
        itemStockDao.ajustarCantidad(id, delta)
        itemStockDao.obtener(id)?.let { remoto.guardar(it.toModel()) }
    }

    override suspend fun borrar(negocioId: String, id: String) {
        itemStockDao.borrar(id)
        remoto.borrar(negocioId, id)
    }

    override fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion =
        remoto.escucharCambios(negocioId, alCambiar)

    override suspend fun sincronizar(negocioId: String) {
        itemStockDao.guardarTodos(remoto.obtenerTodos(negocioId).map { it.toEntity() })
    }
}
