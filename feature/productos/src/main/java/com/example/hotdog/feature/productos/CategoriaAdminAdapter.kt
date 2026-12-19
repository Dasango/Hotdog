package com.example.hotdog.feature.productos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.feature.productos.databinding.ItemCategoriaAdminBinding

class CategoriaAdminAdapter(
    private val alEditar: (Categoria) -> Unit,
    private val alDesactivar: (Categoria) -> Unit,
) : ListAdapter<Categoria, CategoriaAdminAdapter.Holder>(Comparador) {

    class Holder(
        val binding: ItemCategoriaAdminBinding,
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemCategoriaAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val categoria = getItem(position)
        with(holder.binding) {
            textoNombreCategoria.text = categoria.nombre
            botonEditarCategoria.setOnClickListener { alEditar(categoria) }
            botonDesactivarCategoria.setOnClickListener { alDesactivar(categoria) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<Categoria>() {
        override fun areItemsTheSame(anterior: Categoria, nuevo: Categoria) =
            anterior.id == nuevo.id

        override fun areContentsTheSame(anterior: Categoria, nuevo: Categoria) = anterior == nuevo
    }
}
