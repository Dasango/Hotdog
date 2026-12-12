package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.MesaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MesaDao {
    @Upsert
    suspend fun guardar(mesa: MesaEntity)

    @Query("SELECT * FROM mesas WHERE negocioId = :negocioId AND activo = 1 ORDER BY nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<MesaEntity>>

    @Query("UPDATE mesas SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Upsert
    suspend fun guardarTodos(mesas: List<MesaEntity>)

    @Query("SELECT id FROM mesas WHERE negocioId = :negocioId")
    suspend fun idsDeNegocio(negocioId: String): List<String>
}
