package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.ItemStock
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observarItems(negocioId: String): Flow<List<ItemStock>>
    fun observarAlertas(negocioId: String): Flow<List<ItemStock>>
    fun observarExtras(negocioId: String): Flow<List<ItemStock>>
    fun observarCompras(negocioId: String): Flow<List<Compra>>
    fun observarComprasDeItem(itemStockId: String): Flow<List<Compra>>
    suspend fun obtener(id: String): ItemStock?
    suspend fun guardar(item: ItemStock)
    suspend fun ajustarCantidad(id: String, delta: Double)
    suspend fun desactivar(item: ItemStock)
    suspend fun registrarCompra(compra: Compra)
    suspend fun anularCompra(id: String)
    suspend fun totalCompras(negocioId: String, desde: Long, hasta: Long): Long
    suspend fun sincronizar(negocioId: String)
    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion
}
