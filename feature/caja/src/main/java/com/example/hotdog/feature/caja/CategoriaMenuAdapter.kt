package com.example.hotdog.feature.caja

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.feature.caja.databinding.ItemCategoriaMenuBinding
import com.example.hotdog.core.designsystem.R as DesignR

class CategoriaMenuAdapter(
    private val alTocar: (CategoriaMenu) -> Unit,
) : ListAdapter<CategoriaMenu, CategoriaMenuAdapter.Holder>(Comparador) {

    class Holder(
        val binding: ItemCategoriaMenuBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        val tipografiaBase: Typeface? = binding.textoCategoria.typeface
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemCategoriaMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            textoCategoria.text = item.categoria.nombre
            textoCategoria.setTypeface(
                holder.tipografiaBase,
                if (item.seleccionada) Typeface.BOLD else Typeface.NORMAL,
            )
            imagenCategoria.setImageResource(DesignR.drawable.ic_hotdog_art)
            root.setOnClickListener { alTocar(item) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<CategoriaMenu>() {
        override fun areItemsTheSame(anterior: CategoriaMenu, nuevo: CategoriaMenu) =
            anterior.categoria.id == nuevo.categoria.id

        override fun areContentsTheSame(anterior: CategoriaMenu, nuevo: CategoriaMenu) = anterior == nuevo
    }
}
