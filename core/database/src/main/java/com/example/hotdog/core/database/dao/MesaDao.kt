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

    @Query("SELECT * FROM mesas WHERE negocioId = :negocioId ORDER BY nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<MesaEntity>>

    @Query("DELETE FROM mesas WHERE id = :id")
    suspend fun borrar(id: String)
}
