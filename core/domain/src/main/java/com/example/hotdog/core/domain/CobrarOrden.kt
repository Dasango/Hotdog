package com.example.hotdog.core.domain

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.model.EstadoItem
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.MetodoPagoEspecial
import com.example.hotdog.core.model.Pago
import java.util.UUID

class CobrarOrden(
    private val ordenRepository: OrdenRepository,
    private val catalogoRepository: CatalogoRepository,
    private val stockRepository: StockRepository,
    private val session: SessionManager,
) {
    suspend operator fun invoke(
        ordenId: String,
        metodoPagoId: String,
        clienteId: String? = null,
        montoFiadoCentavos: Long = 0,
    ): List<Pago> {
        val orden = ordenRepository.obtenerOrden(ordenId) ?: return emptyList()
        if (orden.estado != EstadoOrden.ABIERTA) return emptyList()
        val fiado = montoFiadoCentavos.coerceIn(0, orden.totalCentavos)
        val ahora = System.currentTimeMillis()
        val usuarioId = session.usuarioId.orEmpty()
        val pagos = mutableListOf<Pago>()
        val pagadoAhora = orden.totalCentavos - fiado
        if (pagadoAhora > 0 || fiado == 0L) {
            pagos += Pago(
                id = UUID.randomUUID().toString(),
                ordenId = orden.id,
                metodoPagoId = metodoPagoId,
                montoCentavos = pagadoAhora,
                pagadoEn = ahora,
                usuarioId = usuarioId,
                clienteId = clienteId,
            )
        }
        if (fiado > 0) {
            val metodoFiado = catalogoRepository.obtenerMetodoPagoPorNombre(orden.negocioId, MetodoPagoEspecial.FIADO)
                ?: return emptyList()
            pagos += Pago(
                id = UUID.randomUUID().toString(),
                ordenId = orden.id,
                metodoPagoId = metodoFiado.id,
                montoCentavos = fiado,
                pagadoEn = ahora,
                usuarioId = usuarioId,
                clienteId = clienteId,
            )
        }
        pagos.forEach { ordenRepository.registrarPago(it) }
        if (clienteId != null) ordenRepository.guardarOrden(orden.copy(clienteId = clienteId))
        ordenRepository.cambiarEstadoOrden(orden.id, EstadoOrden.PAGADA)
        descontarStock(orden.id)
        return pagos
    }

    private suspend fun descontarStock(ordenId: String) {
        ordenRepository.obtenerItems(ordenId)
            .filter { it.estado != EstadoItem.ANULADO }
            .forEach { item ->
                val itemStockId = item.itemStockId
                if (itemStockId != null) {
                    stockRepository.ajustarCantidad(itemStockId, -item.cantidad.toDouble())
                } else {
                    val productoId = item.productoId ?: return@forEach
                    catalogoRepository.obtenerIngredientes(productoId).forEach { ingrediente ->
                        stockRepository.ajustarCantidad(ingrediente.itemStockId, -ingrediente.cantidad * item.cantidad)
                    }
                }
            }
    }
}
