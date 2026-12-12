package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Upsert
    suspend fun guardar(cliente: ClienteEntity)

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun obtener(id: String): ClienteEntity?

    @Query("SELECT * FROM clientes WHERE negocioId = :negocioId AND activo = 1 ORDER BY nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<ClienteEntity>>

    @Query("UPDATE clientes SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Upsert
    suspend fun guardarTodos(clientes: List<ClienteEntity>)
}
