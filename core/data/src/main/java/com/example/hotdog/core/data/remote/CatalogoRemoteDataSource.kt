package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toCategoria
import com.example.hotdog.core.data.mapper.toIngredienteProducto
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.mapper.toMesa
import com.example.hotdog.core.data.mapper.toMetodoPago
import com.example.hotdog.core.data.mapper.toProducto
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.IngredienteProducto
import com.example.hotdog.core.model.Mesa
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Producto
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CatalogoRemoteDataSource(private val db: FirebaseFirestore) {

    private fun coleccion(negocioId: String, nombre: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection(nombre)

    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion {
        val registros = listOf("categorias", "productos", "ingredientes", "mesas", "metodos_pago").map { nombre ->
            coleccion(negocioId, nombre).addSnapshotListener { _, _ -> alCambiar() }
        }
        return Suscripcion { registros.forEach { it.remove() } }
    }

    fun guardarCategoria(categoria: Categoria) {
        coleccion(categoria.negocioId, "categorias").document(categoria.id).set(categoria.toMap())
    }


    suspend fun categorias(negocioId: String): List<Categoria> =
        coleccion(negocioId, "categorias").get().await().documents.map { it.toCategoria() }

    fun guardarProducto(negocioId: String, producto: Producto) {
        coleccion(negocioId, "productos").document(producto.id).set(producto.toMap())
    }


    suspend fun productos(negocioId: String): List<Producto> =
        coleccion(negocioId, "productos").get().await().documents.map { it.toProducto() }

    fun guardarMesa(mesa: Mesa) {
        coleccion(mesa.negocioId, "mesas").document(mesa.id).set(mesa.toMap())
    }


    suspend fun mesas(negocioId: String): List<Mesa> =
        coleccion(negocioId, "mesas").get().await().documents.map { it.toMesa() }

    fun guardarMetodoPago(metodo: MetodoPago) {
        coleccion(metodo.negocioId, "metodos_pago").document(metodo.id).set(metodo.toMap())
    }

    suspend fun metodosPago(negocioId: String): List<MetodoPago> =
        coleccion(negocioId, "metodos_pago").get().await().documents.map { it.toMetodoPago() }

    fun guardarIngrediente(ingrediente: IngredienteProducto) {
        coleccion(ingrediente.negocioId, "ingredientes")
            .document(ingrediente.productoId + "_" + ingrediente.itemStockId)
            .set(ingrediente.toMap())
    }

    suspend fun ingredientes(negocioId: String): List<IngredienteProducto> =
        coleccion(negocioId, "ingredientes").get().await().documents.map { it.toIngredienteProducto() }
}
