package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.OrdenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenDao {
    @Upsert
    suspend fun guardar(orden: OrdenEntity)

    @Query("SELECT * FROM ordenes WHERE id = :id")
    suspend fun obtener(id: String): OrdenEntity?

    @Query("SELECT COALESCE(MAX(numero), 0) + 1 FROM ordenes WHERE negocioId = :negocioId")
    suspend fun siguienteNumero(negocioId: String): Int

    @Query("SELECT * FROM ordenes WHERE negocioId = :negocioId ORDER BY creadaEn DESC")
    fun observarDeNegocio(negocioId: String): Flow<List<OrdenEntity>>

    @Query("SELECT * FROM ordenes WHERE mesaId = :mesaId ORDER BY creadaEn DESC")
    fun observarDeMesa(mesaId: String): Flow<List<OrdenEntity>>

    @Query(
        "SELECT COALESCE(SUM(totalCentavos), 0) FROM ordenes " +
            "WHERE negocioId = :negocioId AND estado IN ('pagada', 'devuelta_parcial') " +
            "AND creadaEn BETWEEN :desde AND :hasta"
    )
    suspend fun totalVendido(negocioId: String, desde: Long, hasta: Long): Long

    @Query("UPDATE ordenes SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: String, estado: String)

    @Upsert
    suspend fun guardarTodos(ordenes: List<OrdenEntity>)
}
