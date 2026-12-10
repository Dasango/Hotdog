package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.DevolucionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DevolucionDao {
    @Insert
    suspend fun insertar(devoluciones: List<DevolucionEntity>)

    @Query("SELECT * FROM devoluciones WHERE pagoId = :pagoId ORDER BY creadaEn")
    fun observarDePago(pagoId: String): Flow<List<DevolucionEntity>>

    @Upsert
    suspend fun guardarTodos(devoluciones: List<DevolucionEntity>)

    @Query("SELECT * FROM devoluciones WHERE pagoId = :pagoId")
    suspend fun obtenerDePago(pagoId: String): List<DevolucionEntity>
}
