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

    @Query(
        "SELECT p.* FROM pagos p INNER JOIN ordenes o ON o.id = p.ordenId " +
            "INNER JOIN metodos_pago m ON m.id = p.metodoPagoId " +
            "WHERE o.negocioId = :negocioId AND m.nombre = :nombreFiado AND p.saldadoEn IS NULL " +
            "AND o.estado != 'anulada' ORDER BY p.pagadoEn DESC"
    )
    fun observarFiadosPendientes(negocioId: String, nombreFiado: String): Flow<List<PagoEntity>>

    @Query("UPDATE pagos SET saldadoEn = :saldadoEn, saldadoMetodoPagoId = :metodoPagoId WHERE id = :id")
    suspend fun saldar(id: String, metodoPagoId: String, saldadoEn: Long)

    @Query("SELECT * FROM pagos WHERE id = :id")
    suspend fun obtener(id: String): PagoEntity?
}
