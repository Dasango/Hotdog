package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.model.Devolucion
import java.util.UUID

class DevolverPago(
    private val ordenRepository: OrdenRepository,
) {
    suspend operator fun invoke(
        pagoId: String,
        items: List<ItemADevolver>,
        motivo: String,
    ): List<Devolucion> {
        val pago = ordenRepository.obtenerPago(pagoId) ?: return emptyList()
        val orden = ordenRepository.obtenerOrden(pago.ordenId) ?: return emptyList()
        if (orden.estado != "pagada" && orden.estado != "devuelta_parcial") return emptyList()
        val yaDevuelto = ordenRepository.obtenerDevoluciones(pagoId).sumOf { it.montoCentavos }
        val pendiente = pago.montoCentavos - yaDevuelto
        if (pendiente <= 0) return emptyList()
        val ahora = System.currentTimeMillis()
        val itemsDeOrden = ordenRepository.obtenerItems(orden.id).associateBy { it.id }
        val devoluciones = if (items.isEmpty()) {
            listOf(
                Devolucion(
                    id = UUID.randomUUID().toString(),
                    pagoId = pagoId,
                    cantidad = 0,
                    montoCentavos = pendiente,
                    motivo = motivo,
                    creadaEn = ahora,
                )
            )
        } else {
            items.mapNotNull { seleccion ->
                val item = itemsDeOrden[seleccion.ordenItemId] ?: return@mapNotNull null
                val cantidad = seleccion.cantidad.coerceIn(1, item.cantidad)
                Devolucion(
                    id = UUID.randomUUID().toString(),
                    pagoId = pagoId,
                    ordenItemId = item.id,
                    cantidad = cantidad,
                    montoCentavos = item.precioUnitarioCentavos * cantidad,
                    motivo = motivo,
                    creadaEn = ahora,
                )
            }
        }
        if (devoluciones.isEmpty()) return emptyList()
        ordenRepository.registrarDevoluciones(devoluciones)
        val totalDevuelto = yaDevuelto + devoluciones.sumOf { it.montoCentavos }
        val estado = if (totalDevuelto >= pago.montoCentavos) "anulada" else "devuelta_parcial"
        ordenRepository.cambiarEstadoOrden(orden.id, estado)
        return devoluciones
    }
}
