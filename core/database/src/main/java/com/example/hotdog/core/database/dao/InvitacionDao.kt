package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.InvitacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InvitacionDao {
    @Insert
    suspend fun insertar(invitacion: InvitacionEntity)

    @Query("SELECT * FROM invitaciones WHERE codigo = :codigo AND usada = 0 AND expira > :ahora")
    suspend fun obtenerValida(codigo: String, ahora: Long): InvitacionEntity?

    @Query("UPDATE invitaciones SET usada = 1 WHERE codigo = :codigo")
    suspend fun marcarUsada(codigo: String)

    @Query("SELECT * FROM invitaciones WHERE negocioId = :negocioId ORDER BY expira DESC")
    fun observarDeNegocio(negocioId: String): Flow<List<InvitacionEntity>>

    @Upsert
    suspend fun guardarTodos(invitaciones: List<InvitacionEntity>)

    @Query("SELECT * FROM invitaciones WHERE codigo = :codigo")
    suspend fun obtener(codigo: String): InvitacionEntity?
}
