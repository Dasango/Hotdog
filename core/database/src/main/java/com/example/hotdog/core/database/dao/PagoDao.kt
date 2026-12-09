package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.PagoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PagoDao {
    @Insert
    suspend fun insertar(pago: PagoEntity)

    @Query("SELECT * FROM pagos WHERE ordenId = :ordenId")
    suspend fun obtenerDeOrden(ordenId: String): List<PagoEntity>

    @Query(
        "SELECT p.* FROM pagos p INNER JOIN ordenes o ON o.id = p.ordenId " +
            "WHERE o.negocioId = :negocioId ORDER BY p.pagadoEn DESC"
    )
    fun observarDeNegocio(negocioId: String): Flow<List<PagoEntity>>

    @Upsert
    suspend fun guardarTodos(pagos: List<PagoEntity>)

    @Query("SELECT * FROM pagos WHERE id = :id")
    suspend fun obtener(id: String): PagoEntity?
}
