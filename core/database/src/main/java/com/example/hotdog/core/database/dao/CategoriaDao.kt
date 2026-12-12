package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.CategoriaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {
    @Upsert
    suspend fun guardar(categoria: CategoriaEntity)

    @Query("SELECT * FROM categorias WHERE negocioId = :negocioId AND activo = 1 ORDER BY orden, nombre")
    fun observarDeNegocio(negocioId: String): Flow<List<CategoriaEntity>>

    @Query("UPDATE categorias SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Upsert
    suspend fun guardarTodos(categorias: List<CategoriaEntity>)
}
