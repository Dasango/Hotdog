package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toCompra
import com.example.hotdog.core.data.mapper.toItemStock
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.ItemStock
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StockRemoteDataSource(private val db: FirebaseFirestore) {

    private fun items(negocioId: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection("items_stock")

    private fun compras(negocioId: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection("compras")

    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion {
        val registroItems = items(negocioId).addSnapshotListener { _, _ -> alCambiar() }
        val registroCompras = compras(negocioId).addSnapshotListener { _, _ -> alCambiar() }
        return Suscripcion {
            registroItems.remove()
            registroCompras.remove()
        }
    }

    fun guardar(item: ItemStock) {
        items(item.negocioId).document(item.id).set(item.toMap())
    }


    suspend fun obtenerTodos(negocioId: String): List<ItemStock> =
        items(negocioId).get().await().documents.map { it.toItemStock() }

    fun guardarCompra(compra: Compra) {
        compras(compra.negocioId).document(compra.id).set(compra.toMap())
    }

    suspend fun obtenerCompras(negocioId: String): List<Compra> =
        compras(negocioId).get().await().documents.map { it.toCompra() }
}
