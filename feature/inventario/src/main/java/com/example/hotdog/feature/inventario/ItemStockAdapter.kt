package com.example.hotdog.feature.inventario

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.feature.inventario.databinding.ItemStockGestionBinding

class ItemStockAdapter(
    private val alEditar: (ItemStockGestion) -> Unit,
    private val alComprar: (ItemStockGestion) -> Unit,
    private val alAjustar: (ItemStockGestion) -> Unit,
) : ListAdapter<ItemStockGestion, ItemStockAdapter.Holder>(Comparador) {

    class Holder(val binding: ItemStockGestionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemStockGestionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val gestion = getItem(position)
        val item = gestion.item
        val contexto = holder.itemView.context
        val unidad = item.unidad.trim()
        val cantidad = FormatoInventario.cantidad(item.cantidad)
        val minimo = FormatoInventario.cantidad(item.alertaMinima)
        with(holder.binding) {
            puntoAlerta.isVisible = gestion.enAlerta
            textoNombre.text = item.nombre
            textoCantidad.text = if (unidad.isEmpty()) {
                contexto.getString(R.string.inventario_cantidad, cantidad)
            } else {
                contexto.getString(R.string.inventario_cantidad_unidad, cantidad, unidad)
            }
            textoMinimo.text = if (unidad.isEmpty()) {
                contexto.getString(R.string.inventario_minimo_valor, minimo)
            } else {
                contexto.getString(R.string.inventario_minimo_unidad, minimo, unidad)
            }
            val precioExtra = item.precioExtraCentavos
            textoExtra.isVisible = item.vendibleComoExtra && precioExtra != null
            if (item.vendibleComoExtra && precioExtra != null) {
                textoExtra.text = contexto.getString(
                    R.string.inventario_extra_precio,
                    FormatoInventario.centavos(precioExtra),
                )
            }
            botonEditar.setOnClickListener { alEditar(gestion) }
            botonComprar.setOnClickListener { alComprar(gestion) }
            botonAjustar.setOnClickListener { alAjustar(gestion) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<ItemStockGestion>() {
        override fun areItemsTheSame(anterior: ItemStockGestion, nuevo: ItemStockGestion) =
            anterior.item.id == nuevo.item.id

        override fun areContentsTheSame(anterior: ItemStockGestion, nuevo: ItemStockGestion) =
            anterior == nuevo
    }
}
