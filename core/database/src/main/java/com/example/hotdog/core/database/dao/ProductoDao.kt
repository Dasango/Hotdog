package com.example.hotdog.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.hotdog.core.database.entity.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Upsert
    suspend fun guardar(producto: ProductoEntity)

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtener(id: String): ProductoEntity?

    @Query("SELECT * FROM productos WHERE categoriaId = :categoriaId AND activo = 1 ORDER BY nombre")
    fun observarDeCategoria(categoriaId: String): Flow<List<ProductoEntity>>

    @Query(
        "SELECT p.* FROM productos p INNER JOIN categorias c ON c.id = p.categoriaId " +
            "WHERE c.negocioId = :negocioId AND p.visibleEnMenu = 1 AND p.activo = 1 AND c.activo = 1 " +
            "ORDER BY c.orden, p.nombre"
    )
    fun observarMenu(negocioId: String): Flow<List<ProductoEntity>>

    @Query("UPDATE productos SET activo = 0 WHERE id = :id")
    suspend fun desactivar(id: String)

    @Upsert
    suspend fun guardarTodos(productos: List<ProductoEntity>)

    @Query("SELECT p.id FROM productos p INNER JOIN categorias c ON c.id = p.categoriaId WHERE c.negocioId = :negocioId")
    suspend fun idsDeNegocio(negocioId: String): List<String>
}
