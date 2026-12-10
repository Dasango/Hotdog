package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toItemStock
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.ItemStock
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StockRemoteDataSource(private val db: FirebaseFirestore) {

    private fun items(negocioId: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection("items_stock")

    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion {
        val registro = items(negocioId).addSnapshotListener { _, _ -> alCambiar() }
        return Suscripcion { registro.remove() }
    }

    fun guardar(item: ItemStock) {
        items(item.negocioId).document(item.id).set(item.toMap())
    }

    fun borrar(negocioId: String, id: String) {
        items(negocioId).document(id).delete()
    }

    suspend fun obtenerTodos(negocioId: String): List<ItemStock> =
        items(negocioId).get().await().documents.map { it.toItemStock() }
}
