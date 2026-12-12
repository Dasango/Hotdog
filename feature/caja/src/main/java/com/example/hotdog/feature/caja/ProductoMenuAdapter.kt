package com.example.hotdog.feature.caja

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.Producto
import com.example.hotdog.feature.caja.databinding.ItemProductoMenuBinding
import com.example.hotdog.core.designsystem.R as DesignR

class ProductoMenuAdapter(
    private val alTocar: (Producto) -> Unit,
) : ListAdapter<Producto, ProductoMenuAdapter.Holder>(Comparador) {

    class Holder(val binding: ItemProductoMenuBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemProductoMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val producto = getItem(position)
        holder.binding.textoNombre.text = producto.nombre
        holder.binding.imagenProducto.setImageResource(DesignR.drawable.ic_hotdog_art)
        holder.binding.root.setOnClickListener { alTocar(producto) }
    }

    private object Comparador : DiffUtil.ItemCallback<Producto>() {
        override fun areItemsTheSame(anterior: Producto, nuevo: Producto) = anterior.id == nuevo.id
        override fun areContentsTheSame(anterior: Producto, nuevo: Producto) = anterior == nuevo
    }
}
