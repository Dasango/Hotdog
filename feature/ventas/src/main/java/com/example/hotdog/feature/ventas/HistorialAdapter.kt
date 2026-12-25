package com.example.hotdog.feature.ventas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.feature.ventas.databinding.ItemOrdenHistorialBinding
import com.example.hotdog.core.designsystem.R as DesignR

class HistorialAdapter(
    private val alHacerClic: (OrdenHistorial) -> Unit,
) : ListAdapter<OrdenHistorial, HistorialAdapter.Holder>(Comparador) {

    class Holder(val binding: ItemOrdenHistorialBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemOrdenHistorialBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val orden = item.orden
        val contexto = holder.itemView.context
        with(holder.binding) {
            textoNumero.text = contexto.getString(R.string.ventas_pedido_numero, orden.numero)
            textoEstado.text = FormatoVentas.estado(orden.estado)
            textoFecha.text = FechasVentas.fechaHora(orden.creadaEn)
            textoAutor.text = contexto.getString(R.string.ventas_pedido_autor, item.autorNombre)
            if (item.clienteNombre == null) {
                textoCliente.visibility = View.GONE
            } else {
                textoCliente.visibility = View.VISIBLE
                textoCliente.text = contexto.getString(R.string.ventas_pedido_cliente, item.clienteNombre)
            }
            textoPagos.text = if (item.pagos.isEmpty()) {
                contexto.getString(R.string.ventas_pedido_sin_pagos)
            } else {
                contexto.getString(
                    R.string.ventas_pedido_pagos,
                    item.pagos.joinToString(" · ") {
                        "${it.metodoNombre} ${FormatoVentas.moneda(it.pago.montoCentavos)}"
                    },
                )
            }
            textoTotal.text = FormatoVentas.moneda(orden.totalCentavos)
            val colorEstado = when (orden.estado) {
                EstadoOrden.PAGADA -> R.color.ventas_exito
                EstadoOrden.ANULADA -> R.color.ventas_error
                EstadoOrden.DEVUELTA_PARCIAL -> DesignR.color.brand_amber
                else -> DesignR.color.text_muted
            }
            textoEstado.setTextColor(ContextCompat.getColor(contexto, colorEstado))
            root.setOnClickListener { alHacerClic(item) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<OrdenHistorial>() {
        override fun areItemsTheSame(oldItem: OrdenHistorial, newItem: OrdenHistorial): Boolean =
            oldItem.orden.id == newItem.orden.id

        override fun areContentsTheSame(oldItem: OrdenHistorial, newItem: OrdenHistorial): Boolean =
            oldItem == newItem
    }
}
