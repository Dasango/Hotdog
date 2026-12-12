package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.CompraEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompraDao {
    @Upsert
    suspend fun guardar(compra: CompraEntity)

    @Query("SELECT * FROM compras WHERE id = :id")
    suspend fun obtener(id: String): CompraEntity?

    @Query("SELECT * FROM compras WHERE negocioId = :negocioId AND activo = 1 ORDER BY creadaEn DESC")
    fun observarDeNegocio(negocioId: String): Flow<List<CompraEntity>>

    @Query("SELECT * FROM compras WHERE itemStockId = :itemStockId AND activo = 1 ORDER BY creadaEn DESC")
    fun observarDeItemStock(itemStockId: String): Flow<List<CompraEntity>>

    @Query(
        "SELECT COALESCE(SUM(costoCentavos), 0) FROM compras " +
            "WHERE negocioId = :negocioId AND activo = 1 AND creadaEn BETWEEN :desde AND :hasta"
    )
    suspend fun totalCostos(negocioId: String, desde: Long, hasta: Long): Long

    @Query("UPDATE compras SET activo = 0 WHERE id = :id")
    suspend fun anular(id: String)

    @Upsert
    suspend fun guardarTodos(compras: List<CompraEntity>)
}
