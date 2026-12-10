package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.MembresiaEntity
import com.example.hotdog.core.database.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MembresiaDao {
    @Upsert
    suspend fun guardar(membresia: MembresiaEntity)

    @Query("SELECT * FROM membresias WHERE usuarioId = :usuarioId AND negocioId = :negocioId")
    suspend fun obtener(usuarioId: String, negocioId: String): MembresiaEntity?

    @Query("SELECT * FROM membresias WHERE usuarioId = :usuarioId")
    fun observarDeUsuario(usuarioId: String): Flow<List<MembresiaEntity>>

    @Query("SELECT * FROM membresias WHERE negocioId = :negocioId")
    fun observarDeNegocio(negocioId: String): Flow<List<MembresiaEntity>>

    @Query(
        "SELECT u.* FROM usuarios u INNER JOIN membresias m ON m.usuarioId = u.id " +
            "WHERE m.negocioId = :negocioId ORDER BY u.nombre"
    )
    fun observarEquipo(negocioId: String): Flow<List<UsuarioEntity>>

    @Query("DELETE FROM membresias WHERE usuarioId = :usuarioId AND negocioId = :negocioId")
    suspend fun quitar(usuarioId: String, negocioId: String)

    @Upsert
    suspend fun guardarTodos(membresias: List<MembresiaEntity>)
}
