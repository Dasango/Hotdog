package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toInvitacion
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.mapper.toMembresia
import com.example.hotdog.core.data.mapper.toNegocio
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Invitacion
import com.example.hotdog.core.model.Membresia
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Rol
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class NegocioRemoteDataSource(private val db: FirebaseFirestore) {

    private val negocios = db.collection("negocios")
    private val membresias = db.collection("membresias")
    private val invitaciones = db.collection("invitaciones")

    fun guardarNegocio(negocio: Negocio) {
        negocios.document(negocio.id).set(negocio.toMap())
    }

    suspend fun obtenerNegocio(id: String): Negocio? {
        val doc = negocios.document(id).get().await()
        return if (doc.exists()) doc.toNegocio() else null
    }

    fun guardarMembresia(membresia: Membresia) {
        membresias.document(idMembresia(membresia.usuarioId, membresia.negocioId)).set(membresia.toMap())
    }

    fun borrarMembresia(usuarioId: String, negocioId: String) {
        membresias.document(idMembresia(usuarioId, negocioId)).delete()
    }

    suspend fun membresiasDeUsuario(usuarioId: String): List<Membresia> =
        membresias.whereEqualTo("usuarioId", usuarioId).get().await().documents.map { it.toMembresia() }

    suspend fun membresiasDeNegocio(negocioId: String): List<Membresia> =
        membresias.whereEqualTo("negocioId", negocioId).get().await().documents.map { it.toMembresia() }

    fun guardarInvitacion(invitacion: Invitacion) {
        invitaciones.document(invitacion.codigo).set(invitacion.toMap())
    }

    suspend fun obtenerInvitacion(codigo: String): Invitacion? {
        val doc = invitaciones.document(codigo).get().await()
        return if (doc.exists()) doc.toInvitacion() else null
    }

    suspend fun invitacionesDeNegocio(negocioId: String): List<Invitacion> =
        invitaciones.whereEqualTo("negocioId", negocioId).get().await().documents.map { it.toInvitacion() }

    fun escucharEquipo(negocioId: String, alCambiar: () -> Unit): Suscripcion {
        val equipo = membresias.whereEqualTo("negocioId", negocioId).addSnapshotListener { _, _ -> alCambiar() }
        val codigos = invitaciones.whereEqualTo("negocioId", negocioId).addSnapshotListener { _, _ -> alCambiar() }
        val negocio = negocios.document(negocioId).addSnapshotListener { _, _ -> alCambiar() }
        return Suscripcion {
            equipo.remove()
            codigos.remove()
            negocio.remove()
        }
    }

    suspend fun migrarRolesAntiguos(negocioId: String) {
        val documentos = membresias.whereEqualTo("negocioId", negocioId).get().await().documents +
            invitaciones.whereEqualTo("negocioId", negocioId).get().await().documents
        documentos.forEach { documento ->
            val rol = documento.getString("rol")
            if (rol != Rol.DUENO && rol != Rol.TRABAJADOR) {
                documento.reference.update("rol", Rol.TRABAJADOR).await()
            }
        }
    }

    private fun idMembresia(usuarioId: String, negocioId: String) = "${usuarioId}_$negocioId"
}
