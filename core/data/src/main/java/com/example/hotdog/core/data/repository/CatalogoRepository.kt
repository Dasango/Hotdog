package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.Mesa
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Producto
import kotlinx.coroutines.flow.Flow

interface CatalogoRepository {
    fun observarCategorias(negocioId: String): Flow<List<Categoria>>
    fun observarProductosDeCategoria(categoriaId: String): Flow<List<Producto>>
    fun observarMenu(negocioId: String): Flow<List<Producto>>
    fun observarMesas(negocioId: String): Flow<List<Mesa>>
    fun observarMetodosPago(negocioId: String): Flow<List<MetodoPago>>
    suspend fun obtenerProducto(id: String): Producto?
    suspend fun guardarCategoria(categoria: Categoria)
    suspend fun borrarCategoria(negocioId: String, id: String)
    suspend fun guardarProducto(negocioId: String, producto: Producto)
    suspend fun borrarProducto(negocioId: String, id: String)
    suspend fun guardarMesa(mesa: Mesa)
    suspend fun borrarMesa(negocioId: String, id: String)
    suspend fun guardarMetodoPago(metodo: MetodoPago)
    suspend fun sincronizar(negocioId: String)
    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion
}
