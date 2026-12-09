package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.NegocioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NegocioDao {
    @Upsert
    suspend fun guardar(negocio: NegocioEntity)

    @Query("SELECT * FROM negocios WHERE id = :id")
    suspend fun obtener(id: String): NegocioEntity?

    @Query(
        "SELECT n.* FROM negocios n INNER JOIN membresias m ON m.negocioId = n.id " +
            "WHERE m.usuarioId = :usuarioId ORDER BY n.nombre"
    )
    fun observarDeUsuario(usuarioId: String): Flow<List<NegocioEntity>>

    @Query("DELETE FROM negocios WHERE id = :id")
    suspend fun borrar(id: String)

    @Upsert
    suspend fun guardarTodos(negocios: List<NegocioEntity>)
}
