package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.MetodoPagoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MetodoPagoDao {
    @Upsert
    suspend fun guardar(metodo: MetodoPagoEntity)

    @Query("SELECT * FROM metodos_pago WHERE negocioId = :negocioId AND activo = 1 ORDER BY nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<MetodoPagoEntity>>

    @Upsert
    suspend fun guardarTodos(metodos: List<MetodoPagoEntity>)

    @Query("SELECT * FROM metodos_pago WHERE negocioId = :negocioId AND nombre = :nombre")
    suspend fun obtenerPorNombre(negocioId: String, nombre: String): MetodoPagoEntity?

    @Query("UPDATE metodos_pago SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Query("SELECT * FROM metodos_pago WHERE id = :id")
    suspend fun obtener(id: String): MetodoPagoEntity?
}
