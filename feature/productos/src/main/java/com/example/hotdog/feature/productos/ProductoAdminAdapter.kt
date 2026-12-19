package com.example.hotdog.feature.productos

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.feature.productos.databinding.ItemProductoAdminBinding

class ProductoAdminAdapter(
    private val alEditar: (ProductoUi) -> Unit,
    private val alDesactivar: (ProductoUi) -> Unit,
) : ListAdapter<ProductoUi, ProductoAdminAdapter.Holder>(Comparador) {

    class Holder(
        val binding: ItemProductoAdminBinding,
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemProductoAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val contexto = holder.binding.root.context
        with(holder.binding) {
            textoNombreProducto.text = item.producto.nombre
            textoPrecioProducto.text = FormatoPrecioProductos.formatearCentavos(item.producto.precioCentavos)
            textoCategoriaProducto.text = item.nombreCategoria.ifBlank {
                contexto.getString(R.string.productos_sin_categoria)
            }
            textoIngredientesProducto.text = resumenIngredientes(contexto, item)
            botonEditar.setOnClickListener { alEditar(item) }
            botonDesactivar.setOnClickListener { alDesactivar(item) }
        }
    }

    private fun resumenIngredientes(contexto: Context, item: ProductoUi): String {
        if (item.ingredientes.isEmpty()) return contexto.getString(R.string.productos_sin_ingredientes)
        return item.ingredientes.joinToString(", ") { ingrediente ->
            val nombre = ingrediente.nombre
                ?: return@joinToString contexto.getString(R.string.productos_item_no_disponible)
            contexto.getString(
                R.string.productos_ingrediente_resumen,
                nombre,
                FormatoPrecioProductos.formatearCantidad(ingrediente.cantidad),
            )
        }
    }

    private object Comparador : DiffUtil.ItemCallback<ProductoUi>() {
        override fun areItemsTheSame(anterior: ProductoUi, nuevo: ProductoUi) =
            anterior.producto.id == nuevo.producto.id

        override fun areContentsTheSame(anterior: ProductoUi, nuevo: ProductoUi) = anterior == nuevo
    }
}
