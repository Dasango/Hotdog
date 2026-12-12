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

    @Query("SELECT * FROM membresias WHERE usuarioId = :usuarioId AND activo = 1")
    fun observarDeUsuario(usuarioId: String): Flow<List<MembresiaEntity>>

    @Query("SELECT * FROM membresias WHERE negocioId = :negocioId AND activo = 1")
    fun observarDeNegocio(negocioId: String): Flow<List<MembresiaEntity>>

    @Query(
        "SELECT u.* FROM usuarios u INNER JOIN membresias m ON m.usuarioId = u.id " +
            "WHERE m.negocioId = :negocioId AND m.activo = 1 ORDER BY u.nombre"
    )
    fun observarEquipo(negocioId: String): Flow<List<UsuarioEntity>>

    @Query("UPDATE membresias SET activo = 0 WHERE usuarioId = :usuarioId AND negocioId = :negocioId")
    suspend fun desactivar(usuarioId: String, negocioId: String)

    @Upsert
    suspend fun guardarTodos(membresias: List<MembresiaEntity>)
}
