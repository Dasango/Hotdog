package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.mapper.toUsuarioEntity
import com.example.hotdog.core.database.entity.UsuarioEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UsuarioRemoteDataSource(private val db: FirebaseFirestore) {

    private val usuarios = db.collection("usuarios")

    fun guardar(usuario: UsuarioEntity) {
        usuarios.document(usuario.id).set(usuario.toMap())
    }

    suspend fun obtener(id: String): UsuarioEntity? {
        val doc = usuarios.document(id).get().await()
        return if (doc.exists()) doc.toUsuarioEntity() else null
    }

    suspend fun buscarPorNombre(nombre: String): UsuarioEntity? =
        usuarios.whereEqualTo("nombre", nombre).limit(1).get().await()
            .documents.firstOrNull()?.toUsuarioEntity()
}
