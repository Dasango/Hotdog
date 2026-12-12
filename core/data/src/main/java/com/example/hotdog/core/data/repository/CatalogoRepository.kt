package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.IngredienteProducto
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
    fun observarIngredientes(productoId: String): Flow<List<IngredienteProducto>>
    fun observarProductosQueUsan(itemStockId: String): Flow<List<IngredienteProducto>>
    suspend fun obtenerProducto(id: String): Producto?
    suspend fun obtenerIngredientes(productoId: String): List<IngredienteProducto>
    suspend fun obtenerMetodoPago(id: String): MetodoPago?
    suspend fun obtenerMetodoPagoPorNombre(negocioId: String, nombre: String): MetodoPago?
    suspend fun guardarCategoria(categoria: Categoria)
    suspend fun desactivarCategoria(categoria: Categoria)
    suspend fun guardarProducto(negocioId: String, producto: Producto)
    suspend fun desactivarProducto(negocioId: String, producto: Producto)
    suspend fun guardarIngrediente(ingrediente: IngredienteProducto)
    suspend fun desactivarIngrediente(ingrediente: IngredienteProducto)
    suspend fun guardarMesa(mesa: Mesa)
    suspend fun desactivarMesa(mesa: Mesa)
    suspend fun guardarMetodoPago(metodo: MetodoPago)
    suspend fun desactivarMetodoPago(metodo: MetodoPago)
    suspend fun asegurarMetodosBase(negocioId: String)
    suspend fun sincronizar(negocioId: String)
    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion
}
