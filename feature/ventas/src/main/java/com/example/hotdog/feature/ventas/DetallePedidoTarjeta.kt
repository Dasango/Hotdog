package com.example.hotdog.feature.ventas

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.model.EstadoItem
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.feature.ventas.databinding.ItemDetalleLineaBinding
import com.example.hotdog.feature.ventas.databinding.TarjetaDetallePedidoVentasBinding
import com.example.hotdog.core.designsystem.R as DesignR

data class DetallePedido(
    val orden: OrdenHistorial,
    val items: List<com.example.hotdog.core.model.OrdenItem>,
)

class DetallePedidoTarjeta(
    context: Context,
    private val detalle: DetallePedido,
) : TarjetaInferior(context) {

    init {
        val binding = TarjetaDetallePedidoVentasBinding.inflate(layoutInflater)
        ponerTitulo(context.getString(R.string.ventas_pedido_titulo, detalle.orden.orden.numero))
        ponerContenido(binding.root)
        mostrar(binding)
    }

    private fun mostrar(binding: TarjetaDetallePedidoVentasBinding) {
        val contexto = context
        val fila = detalle.orden
        val orden = fila.orden
        binding.textoEstado.text = contexto.getString(
            R.string.ventas_detalle_estado,
            FormatoVentas.estado(orden.estado),
        )
        binding.textoEstado.setTextColor(
            ContextCompat.getColor(
                contexto,
                when (orden.estado) {
                    EstadoOrden.ANULADA -> R.color.ventas_error
                    EstadoOrden.PAGADA -> R.color.ventas_exito
                    else -> DesignR.color.text_primary
                },
            )
        )
        binding.textoMeta.text = contexto.getString(
            R.string.ventas_detalle_meta,
            FechasVentas.fechaHora(orden.creadaEn),
            fila.autorNombre,
        )
        if (fila.clienteNombre == null) {
            binding.textoCliente.visibility = View.GONE
        } else {
            binding.textoCliente.visibility = View.VISIBLE
            binding.textoCliente.text = contexto.getString(R.string.ventas_pedido_cliente, fila.clienteNombre)
        }

        binding.contenedorItems.removeAllViews()
        if (detalle.items.isEmpty()) {
            agregarLinea(binding.contenedorItems, contexto.getString(R.string.ventas_detalle_sin_items), null, null)
        } else {
            detalle.items.forEach { item ->
                val detalleLinea = buildList {
                    if (!item.nota.isNullOrBlank()) add(contexto.getString(R.string.ventas_detalle_nota, item.nota))
                    if (item.estado != EstadoItem.PENDIENTE) {
                        add(contexto.getString(R.string.ventas_detalle_estado_item, item.estado))
                    }
                }.joinToString(" · ")
                agregarLinea(
                    binding.contenedorItems,
                    contexto.getString(R.string.ventas_detalle_item_cantidad, item.cantidad, item.nombre),
                    detalleLinea.takeIf { it.isNotBlank() },
                    FormatoVentas.moneda(item.precioUnitarioCentavos * item.cantidad),
                )
            }
        }

        binding.contenedorPagos.removeAllViews()
        if (fila.pagos.isEmpty()) {
            agregarLinea(binding.contenedorPagos, contexto.getString(R.string.ventas_pedido_sin_pagos), null, null)
        } else {
            fila.pagos.forEach { pago ->
                val sufijo = when {
                    pago.esRegalo -> contexto.getString(R.string.ventas_detalle_regalo)
                    pago.esFiado && pago.pago.saldadoEn == null ->
                        contexto.getString(R.string.ventas_detalle_fiado_pendiente)
                    pago.esFiado -> contexto.getString(R.string.ventas_detalle_fiado_saldado)
                    else -> null
                }
                val detallePago = buildList {
                    add(FechasVentas.fechaHora(pago.pago.pagadoEn))
                    if (sufijo != null) add(sufijo)
                }.joinToString(" · ")
                agregarLinea(
                    binding.contenedorPagos,
                    contexto.getString(
                        R.string.ventas_detalle_pago_linea,
                        pago.metodoNombre,
                        FormatoVentas.moneda(pago.pago.montoCentavos),
                    ),
                    detallePago,
                    null,
                )
            }
        }

        if (orden.descuentoCentavos > 0) {
            binding.textoDescuento.visibility = View.VISIBLE
            binding.textoDescuento.text = contexto.getString(
                R.string.ventas_detalle_descuento,
                FormatoVentas.moneda(orden.descuentoCentavos),
            )
        } else {
            binding.textoDescuento.visibility = View.GONE
        }
        binding.textoTotal.text = contexto.getString(
            R.string.ventas_detalle_total,
            FormatoVentas.moneda(orden.totalCentavos),
        )
    }

    private fun agregarLinea(
        contenedor: LinearLayout,
        titulo: String,
        detalle: String?,
        valor: String?,
    ) {
        val binding = ItemDetalleLineaBinding.inflate(LayoutInflater.from(context), contenedor, false)
        binding.textoTitulo.text = titulo
        if (detalle == null) {
            binding.textoDetalle.visibility = View.GONE
        } else {
            binding.textoDetalle.visibility = View.VISIBLE
            binding.textoDetalle.text = detalle
        }
        if (valor == null) {
            binding.textoValor.visibility = View.GONE
        } else {
            binding.textoValor.visibility = View.VISIBLE
            binding.textoValor.text = valor
        }
        contenedor.addView(binding.root)
    }
}
