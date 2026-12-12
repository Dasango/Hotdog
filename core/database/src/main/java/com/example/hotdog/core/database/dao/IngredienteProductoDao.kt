package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.IngredienteProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredienteProductoDao {
    @Upsert
    suspend fun guardar(ingrediente: IngredienteProductoEntity)

    @Query("SELECT * FROM ingredientes_producto WHERE productoId = :productoId AND activo = 1")
    fun observarDeProducto(productoId: String): Flow<List<IngredienteProductoEntity>>

    @Query("SELECT * FROM ingredientes_producto WHERE itemStockId = :itemStockId AND activo = 1")
    fun observarDeItemStock(itemStockId: String): Flow<List<IngredienteProductoEntity>>

    @Query("SELECT * FROM ingredientes_producto WHERE productoId = :productoId AND activo = 1")
    suspend fun obtenerDeProducto(productoId: String): List<IngredienteProductoEntity>

    @Query("SELECT * FROM ingredientes_producto WHERE productoId = :productoId AND itemStockId = :itemStockId")
    suspend fun obtener(productoId: String, itemStockId: String): IngredienteProductoEntity?

    @Query("UPDATE ingredientes_producto SET activo = 0 WHERE productoId = :productoId AND itemStockId = :itemStockId")
    suspend fun desactivar(productoId: String, itemStockId: String)

    @Upsert
    suspend fun guardarTodos(ingredientes: List<IngredienteProductoEntity>)
}
