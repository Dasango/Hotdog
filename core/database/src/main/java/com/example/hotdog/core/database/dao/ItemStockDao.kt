package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.ItemStockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemStockDao {
    @Upsert
    suspend fun guardar(item: ItemStockEntity)

    @Query("SELECT * FROM items_stock WHERE id = :id")
    suspend fun obtener(id: String): ItemStockEntity?

    @Query("SELECT * FROM items_stock WHERE negocioId = :negocioId ORDER BY nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<ItemStockEntity>>

    @Query("SELECT * FROM items_stock WHERE negocioId = :negocioId AND cantidad <= alertaMinima ORDER BY nombre")
    fun observarEnAlerta(negocioId: String): Flow<List<ItemStockEntity>>

    @Query("SELECT * FROM items_stock WHERE negocioId = :negocioId AND vendibleComoExtra = 1 ORDER BY nombre")
    fun observarExtras(negocioId: String): Flow<List<ItemStockEntity>>

    @Query("UPDATE items_stock SET cantidad = cantidad + :delta WHERE id = :id")
    suspend fun ajustarCantidad(id: String, delta: Double)

    @Query("DELETE FROM items_stock WHERE id = :id")
    suspend fun borrar(id: String)

    @Upsert
    suspend fun guardarTodos(items: List<ItemStockEntity>)

    @Query("SELECT id FROM items_stock WHERE negocioId = :negocioId")
    suspend fun idsDeNegocio(negocioId: String): List<String>
}
