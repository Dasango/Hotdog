package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toCategoria
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.mapper.toMesa
import com.example.hotdog.core.data.mapper.toMetodoPago
import com.example.hotdog.core.data.mapper.toProducto
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Categoria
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
        val registros = listOf("categorias", "productos", "mesas", "metodos_pago").map { nombre ->
            coleccion(negocioId, nombre).addSnapshotListener { _, _ -> alCambiar() }
        }
        return Suscripcion { registros.forEach { it.remove() } }
    }

    fun guardarCategoria(categoria: Categoria) {
        coleccion(categoria.negocioId, "categorias").document(categoria.id).set(categoria.toMap())
    }

    fun borrarCategoria(negocioId: String, id: String) {
        coleccion(negocioId, "categorias").document(id).delete()
    }

    suspend fun categorias(negocioId: String): List<Categoria> =
        coleccion(negocioId, "categorias").get().await().documents.map { it.toCategoria() }

    fun guardarProducto(negocioId: String, producto: Producto) {
        coleccion(negocioId, "productos").document(producto.id).set(producto.toMap())
    }

    fun borrarProducto(negocioId: String, id: String) {
        coleccion(negocioId, "productos").document(id).delete()
    }

    suspend fun productos(negocioId: String): List<Producto> =
        coleccion(negocioId, "productos").get().await().documents.map { it.toProducto() }

    fun guardarMesa(mesa: Mesa) {
        coleccion(mesa.negocioId, "mesas").document(mesa.id).set(mesa.toMap())
    }

    fun borrarMesa(negocioId: String, id: String) {
        coleccion(negocioId, "mesas").document(id).delete()
    }

    suspend fun mesas(negocioId: String): List<Mesa> =
        coleccion(negocioId, "mesas").get().await().documents.map { it.toMesa() }

    fun guardarMetodoPago(metodo: MetodoPago) {
        coleccion(metodo.negocioId, "metodos_pago").document(metodo.id).set(metodo.toMap())
    }

    suspend fun metodosPago(negocioId: String): List<MetodoPago> =
        coleccion(negocioId, "metodos_pago").get().await().documents.map { it.toMetodoPago() }
}
