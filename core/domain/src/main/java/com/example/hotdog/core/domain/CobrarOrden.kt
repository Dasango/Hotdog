package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.model.Pago
import java.util.UUID

class CobrarOrden(
    private val ordenRepository: OrdenRepository,
    private val catalogoRepository: CatalogoRepository,
    private val stockRepository: StockRepository,
) {
    suspend operator fun invoke(ordenId: String, metodoPagoId: String): Pago? {
        val orden = ordenRepository.obtenerOrden(ordenId) ?: return null
        if (orden.estado != "abierta") return null
        val pago = Pago(
            id = UUID.randomUUID().toString(),
            ordenId = orden.id,
            metodoPagoId = metodoPagoId,
            montoCentavos = orden.totalCentavos,
            pagadoEn = System.currentTimeMillis(),
        )
        ordenRepository.registrarPago(pago)
        ordenRepository.cambiarEstadoOrden(orden.id, "pagada")
        ordenRepository.obtenerItems(orden.id).forEach { item ->
            val itemStockId = item.itemStockId
                ?: item.productoId?.let { catalogoRepository.obtenerProducto(it)?.itemStockId }
            if (itemStockId != null) {
                stockRepository.ajustarCantidad(itemStockId, -item.cantidad.toDouble())
            }
        }
        return pago
    }
}
