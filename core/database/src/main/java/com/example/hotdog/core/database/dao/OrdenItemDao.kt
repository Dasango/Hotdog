package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.OrdenItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdenItemDao {
    @Insert
    suspend fun insertar(items: List<OrdenItemEntity>)

    @Update
    suspend fun actualizar(item: OrdenItemEntity)

    @Query("SELECT * FROM orden_items WHERE ordenId = :ordenId")
    fun observarDeOrden(ordenId: String): Flow<List<OrdenItemEntity>>

    @Query("SELECT * FROM orden_items WHERE estado = :estado ORDER BY ordenId")
    fun observarPorEstado(estado: String): Flow<List<OrdenItemEntity>>

    @Query("UPDATE orden_items SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: String, estado: String)

    @Upsert
    suspend fun guardarTodos(items: List<OrdenItemEntity>)

    @Query("SELECT * FROM orden_items WHERE id = :id")
    suspend fun obtener(id: String): OrdenItemEntity?

    @Query("SELECT * FROM orden_items WHERE ordenId = :ordenId")
    suspend fun obtenerDeOrden(ordenId: String): List<OrdenItemEntity>

    @Query(
        "SELECT i.* FROM orden_items i INNER JOIN ordenes o ON o.id = i.ordenId " +
            "WHERE o.negocioId = :negocioId AND i.estado = :estado ORDER BY o.creadaEn"
    )
    fun observarDeNegocioPorEstado(negocioId: String, estado: String): Flow<List<OrdenItemEntity>>

    @Query("SELECT i.id FROM orden_items i INNER JOIN ordenes o ON o.id = i.ordenId WHERE o.negocioId = :negocioId")
    suspend fun idsDeNegocio(negocioId: String): List<String>
}
