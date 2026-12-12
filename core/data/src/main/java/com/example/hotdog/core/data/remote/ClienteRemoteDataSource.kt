package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toCliente
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Cliente
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ClienteRemoteDataSource(private val db: FirebaseFirestore) {

    private fun clientes(negocioId: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection("clientes")

    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion {
        val registro = clientes(negocioId).addSnapshotListener { _, _ -> alCambiar() }
        return Suscripcion { registro.remove() }
    }

    fun guardar(cliente: Cliente) {
        clientes(cliente.negocioId).document(cliente.id).set(cliente.toMap())
    }

    suspend fun obtenerTodos(negocioId: String): List<Cliente> =
        clientes(negocioId).get().await().documents.map { it.toCliente() }
}
