package com.example.hotdog.feature.caja

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.feature.caja.databinding.ItemCarritoLineaBinding
import com.example.hotdog.core.designsystem.R as DesignR

class CarritoLineaAdapter : ListAdapter<LineaCarritoUi, CarritoLineaAdapter.Holder>(Comparador) {

    class Holder(val binding: ItemCarritoLineaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemCarritoLineaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val linea = getItem(position)
        holder.binding.textoNombreLinea.text = linea.producto.nombre
        holder.binding.textoCantidadLinea.text = "x" + linea.cantidad
        holder.binding.textoPrecioLinea.text = FormatoDinero.centavos(linea.subtotalCentavos)
        holder.binding.imagenLinea.setImageResource(DesignR.drawable.ic_hotdog_art)
    }

    private object Comparador : DiffUtil.ItemCallback<LineaCarritoUi>() {
        override fun areItemsTheSame(anterior: LineaCarritoUi, nuevo: LineaCarritoUi) =
            anterior.producto.id == nuevo.producto.id

        override fun areContentsTheSame(anterior: LineaCarritoUi, nuevo: LineaCarritoUi) = anterior == nuevo
    }
}
