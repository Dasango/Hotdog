package com.example.hotdog.feature.caja

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.Producto
import com.example.hotdog.feature.caja.databinding.ItemCategoriaMenuBinding
import com.example.hotdog.core.designsystem.R as DesignR

class CategoriaMenuAdapter(
    private val alTocarCabecera: (String) -> Unit,
    private val alTocarProducto: (Producto) -> Unit,
) : ListAdapter<CategoriaMenu, CategoriaMenuAdapter.Holder>(Comparador) {

    class Holder(
        val binding: ItemCategoriaMenuBinding,
        val productos: ProductoMenuAdapter,
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemCategoriaMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val productos = ProductoMenuAdapter(alTocarProducto)
        binding.listaProductosCategoria.adapter = productos
        return Holder(binding, productos)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        holder.binding.textoCategoria.text = item.categoria.nombre
        holder.binding.imagenCategoria.setImageResource(DesignR.drawable.ic_hotdog_art)
        holder.binding.flechaCategoria.rotation = if (item.abierta) 180f else 0f
        holder.binding.listaProductosCategoria.isVisible = item.abierta
        holder.productos.submitList(item.productos)
        holder.binding.cabeceraCategoria.setOnClickListener { alTocarCabecera(item.categoria.id) }
    }

    private object Comparador : DiffUtil.ItemCallback<CategoriaMenu>() {
        override fun areItemsTheSame(anterior: CategoriaMenu, nuevo: CategoriaMenu) =
            anterior.categoria.id == nuevo.categoria.id

        override fun areContentsTheSame(anterior: CategoriaMenu, nuevo: CategoriaMenu) = anterior == nuevo
    }
}
