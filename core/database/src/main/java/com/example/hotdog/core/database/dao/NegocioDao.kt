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
            "WHERE m.usuarioId = :usuarioId AND m.activo = 1 AND n.activo = 1 ORDER BY n.nombre"
    )
    fun observarDeUsuario(usuarioId: String): Flow<List<NegocioEntity>>

    @Query("UPDATE negocios SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Upsert
    suspend fun guardarTodos(negocios: List<NegocioEntity>)
}
