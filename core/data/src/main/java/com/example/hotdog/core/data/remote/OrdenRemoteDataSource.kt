package com.example.hotdog.core.data.remote

import com.example.hotdog.core.data.mapper.toDevolucion
import com.example.hotdog.core.data.mapper.toMap
import com.example.hotdog.core.data.mapper.toOrden
import com.example.hotdog.core.data.mapper.toOrdenItem
import com.example.hotdog.core.data.mapper.toPago
import com.example.hotdog.core.model.Devolucion
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class OrdenRemoteDataSource(private val db: FirebaseFirestore) {

    private fun coleccion(negocioId: String, nombre: String): CollectionReference =
        db.collection("negocios").document(negocioId).collection(nombre)

    private fun coleccionItems(negocioId: String, ordenId: String): CollectionReference =
        coleccion(negocioId, "ordenes").document(ordenId).collection("items")

    fun escucharOrdenes(negocioId: String, alRecibir: (List<Orden>) -> Unit): ListenerRegistration =
        coleccion(negocioId, "ordenes").addSnapshotListener { instantanea, _ ->
            if (instantanea != null) alRecibir(instantanea.documents.map { it.toOrden() })
        }

    fun escucharItems(negocioId: String, ordenId: String, alRecibir: (List<OrdenItem>) -> Unit): ListenerRegistration =
        coleccionItems(negocioId, ordenId).addSnapshotListener { instantanea, _ ->
            if (instantanea != null) alRecibir(instantanea.documents.map { it.toOrdenItem() })
        }

    fun escucharPagos(negocioId: String, alRecibir: (List<Pago>) -> Unit): ListenerRegistration =
        coleccion(negocioId, "pagos").addSnapshotListener { instantanea, _ ->
            if (instantanea != null) alRecibir(instantanea.documents.map { it.toPago() })
        }

    fun escucharDevoluciones(negocioId: String, alRecibir: (List<Devolucion>) -> Unit): ListenerRegistration =
        coleccion(negocioId, "devoluciones").addSnapshotListener { instantanea, _ ->
            if (instantanea != null) alRecibir(instantanea.documents.map { it.toDevolucion() })
        }

    fun guardarOrden(orden: Orden) {
        coleccion(orden.negocioId, "ordenes").document(orden.id).set(orden.toMap())
    }

    suspend fun ordenes(negocioId: String): List<Orden> =
        coleccion(negocioId, "ordenes").get().await().documents.map { it.toOrden() }

    fun guardarItem(negocioId: String, item: OrdenItem) {
        coleccionItems(negocioId, item.ordenId).document(item.id).set(item.toMap())
    }

    suspend fun itemsDeOrden(negocioId: String, ordenId: String): List<OrdenItem> =
        coleccionItems(negocioId, ordenId).get().await().documents.map { it.toOrdenItem() }

    fun guardarPago(negocioId: String, pago: Pago) {
        coleccion(negocioId, "pagos").document(pago.id).set(pago.toMap())
    }

    suspend fun pagos(negocioId: String): List<Pago> =
        coleccion(negocioId, "pagos").get().await().documents.map { it.toPago() }

    fun guardarDevolucion(negocioId: String, devolucion: Devolucion) {
        coleccion(negocioId, "devoluciones").document(devolucion.id).set(devolucion.toMap())
    }

    suspend fun devoluciones(negocioId: String): List<Devolucion> =
        coleccion(negocioId, "devoluciones").get().await().documents.map { it.toDevolucion() }
}
