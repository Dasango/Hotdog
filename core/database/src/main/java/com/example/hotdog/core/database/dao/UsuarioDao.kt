package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.UsuarioEntity

@Dao
interface UsuarioDao {
    @Insert
    suspend fun insertar(usuario: UsuarioEntity)

    @Update
    suspend fun actualizar(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun obtener(id: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE nombre = :nombre")
    suspend fun obtenerPorNombre(nombre: String): UsuarioEntity?

    @Upsert
    suspend fun guardar(usuario: UsuarioEntity)
}
