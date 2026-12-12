package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Devolucion
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.OrdenItem
import com.example.hotdog.core.model.Pago
import kotlinx.coroutines.flow.Flow

interface OrdenRepository {
    fun observarOrdenes(negocioId: String): Flow<List<Orden>>
    fun observarOrdenesDeMesa(mesaId: String): Flow<List<Orden>>
    fun observarItems(ordenId: String): Flow<List<OrdenItem>>
    fun observarItemsPorEstado(negocioId: String, estado: String): Flow<List<OrdenItem>>
    fun observarPagos(negocioId: String): Flow<List<Pago>>
    fun observarDevoluciones(pagoId: String): Flow<List<Devolucion>>
    suspend fun obtenerOrden(id: String): Orden?
    suspend fun obtenerItems(ordenId: String): List<OrdenItem>
    suspend fun obtenerPago(id: String): Pago?
    suspend fun obtenerPagosDeOrden(ordenId: String): List<Pago>
    suspend fun obtenerDevoluciones(pagoId: String): List<Devolucion>
    suspend fun siguienteNumero(negocioId: String): Int
    suspend fun totalVendido(negocioId: String, desde: Long, hasta: Long): Long
    suspend fun crearOrden(orden: Orden, items: List<OrdenItem>)
    suspend fun guardarOrden(orden: Orden)
    suspend fun cambiarEstadoOrden(id: String, estado: String)
    suspend fun cambiarEstadoItem(id: String, estado: String)
    suspend fun registrarPago(pago: Pago)
    suspend fun registrarDevoluciones(devoluciones: List<Devolucion>)
    fun observarFiadosPendientes(negocioId: String): Flow<List<Pago>>
    suspend fun saldarFiado(pagoId: String, metodoPagoId: String)
    suspend fun anularOrden(id: String)
    suspend fun anularItem(id: String)
    suspend fun sincronizar(negocioId: String)
    fun escucharCambios(negocioId: String): Suscripcion
}
