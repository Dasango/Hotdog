package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.CatalogoRemoteDataSource
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.database.dao.CategoriaDao
import com.example.hotdog.core.database.dao.IngredienteProductoDao
import com.example.hotdog.core.database.dao.ItemStockDao
import com.example.hotdog.core.database.dao.MesaDao
import com.example.hotdog.core.database.dao.MetodoPagoDao
import com.example.hotdog.core.database.dao.ProductoDao
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.Mesa
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.MetodoPagoEspecial
import com.example.hotdog.core.model.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CatalogoRepositoryImpl(
    private val categoriaDao: CategoriaDao,
    private val productoDao: ProductoDao,
    private val ingredienteDao: IngredienteProductoDao,
    private val mesaDao: MesaDao,
    private val metodoPagoDao: MetodoPagoDao,
    private val itemStockDao: ItemStockDao,
    private val remoto: CatalogoRemoteDataSource,
) : CatalogoRepository {

    override fun observarCategorias(negocioId: String): Flow<List<Categoria>> =
        categoriaDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarProductosDeCategoria(categoriaId: String): Flow<List<Producto>> =
        productoDao.observarDeCategoria(categoriaId).map { lista -> lista.map { it.toModel() } }

    override fun observarMenu(negocioId: String): Flow<List<Producto>> =
        productoDao.observarMenu(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarMesas(negocioId: String): Flow<List<Mesa>> =
        mesaDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarMetodosPago(negocioId: String): Flow<List<MetodoPago>> =
        metodoPagoDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarIngredientes(productoId: String): Flow<List<IngredienteProducto>> =
        ingredienteDao.observarDeProducto(productoId).map { lista -> lista.map { it.toModel() } }

    override fun observarProductosQueUsan(itemStockId: String): Flow<List<IngredienteProducto>> =
        ingredienteDao.observarDeItemStock(itemStockId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtenerProducto(id: String): Producto? = productoDao.obtener(id)?.toModel()

    override suspend fun obtenerIngredientes(productoId: String): List<IngredienteProducto> =
        ingredienteDao.obtenerDeProducto(productoId).map { it.toModel() }

    override suspend fun obtenerMetodoPago(id: String): MetodoPago? = metodoPagoDao.obtener(id)?.toModel()

    override suspend fun obtenerMetodoPagoPorNombre(negocioId: String, nombre: String): MetodoPago? =
        metodoPagoDao.obtenerPorNombre(negocioId, nombre)?.toModel()

    override suspend fun guardarCategoria(categoria: Categoria) {
        categoriaDao.guardar(categoria.toEntity())
        remoto.guardarCategoria(categoria)
    }

    override suspend fun desactivarCategoria(categoria: Categoria) {
        guardarCategoria(categoria.copy(activo = false))
    }

    override suspend fun guardarProducto(negocioId: String, producto: Producto) {
        productoDao.guardar(producto.toEntity())
        remoto.guardarProducto(negocioId, producto)
    }

    override suspend fun desactivarProducto(negocioId: String, producto: Producto) {
        guardarProducto(negocioId, producto.copy(activo = false))
    }

    override suspend fun guardarIngrediente(ingrediente: IngredienteProducto) {
        ingredienteDao.guardar(ingrediente.toEntity())
        remoto.guardarIngrediente(ingrediente)
    }

    override suspend fun desactivarIngrediente(ingrediente: IngredienteProducto) {
        guardarIngrediente(ingrediente.copy(activo = false))
    }

    override suspend fun guardarMesa(mesa: Mesa) {
        mesaDao.guardar(mesa.toEntity())
        remoto.guardarMesa(mesa)
    }

    override suspend fun desactivarMesa(mesa: Mesa) {
        guardarMesa(mesa.copy(activo = false))
    }

    override suspend fun guardarMetodoPago(metodo: MetodoPago) {
        metodoPagoDao.guardar(metodo.toEntity())
        remoto.guardarMetodoPago(metodo)
    }

    override suspend fun desactivarMetodoPago(metodo: MetodoPago) {
        guardarMetodoPago(metodo.copy(activo = false))
    }

    override suspend fun asegurarMetodosBase(negocioId: String) {
        MetodoPagoEspecial.BASE.forEach { nombre ->
            if (metodoPagoDao.obtenerPorNombre(negocioId, nombre) == null) {
                guardarMetodoPago(MetodoPago(id = UUID.randomUUID().toString(), negocioId = negocioId, nombre = nombre))
            }
        }
    }

    override fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion =
        remoto.escucharCambios(negocioId, alCambiar)

    override suspend fun sincronizar(negocioId: String) {
        val categorias = remoto.categorias(negocioId)
        categoriaDao.guardarTodos(categorias.map { it.toEntity() })
        val idsCategorias = categorias.map { it.id }.toSet()
        val productos = remoto.productos(negocioId).filter { it.categoriaId in idsCategorias }
        productoDao.guardarTodos(productos.map { it.toEntity() })
        val idsProductos = productos.map { it.id }.toSet()
        val idsStock = itemStockDao.idsDeNegocio(negocioId).toSet()
        val ingredientes = remoto.ingredientes(negocioId)
            .filter { it.productoId in idsProductos && it.itemStockId in idsStock }
        ingredienteDao.guardarTodos(ingredientes.map { it.toEntity() })
        mesaDao.guardarTodos(remoto.mesas(negocioId).map { it.toEntity() })
        metodoPagoDao.guardarTodos(remoto.metodosPago(negocioId).map { it.toEntity() })
    }
}
