package com.example.hotdog.feature.inventario

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.Producto
import com.example.hotdog.feature.inventario.databinding.ItemProductoInventarioBinding

class ProductoInventarioAdapter(
    private val estaSeleccionado: (String) -> Boolean,
    private val alCambiarSeleccion: (String, Boolean) -> Unit,
    private val estaBloqueado: () -> Boolean,
) : ListAdapter<Producto, ProductoInventarioAdapter.Holder>(Comparador) {

    inner class Holder(val binding: ItemProductoInventarioBinding) :
        RecyclerView.ViewHolder(binding.root) {

        var productoId: String? = null

        init {
            binding.casillaProducto.setOnCheckedChangeListener { _, checked ->
                productoId?.let { alCambiarSeleccion(it, checked) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemProductoInventarioBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val producto = getItem(position)
        with(holder.binding) {
            holder.productoId = producto.id
            casillaProducto.text = producto.nombre
            casillaProducto.isEnabled = !estaBloqueado()
            casillaProducto.isChecked = estaSeleccionado(producto.id)
        }
    }

    private object Comparador : DiffUtil.ItemCallback<Producto>() {
        override fun areItemsTheSame(anterior: Producto, nuevo: Producto) =
            anterior.id == nuevo.id

        override fun areContentsTheSame(anterior: Producto, nuevo: Producto) =
            anterior == nuevo
    }
}
