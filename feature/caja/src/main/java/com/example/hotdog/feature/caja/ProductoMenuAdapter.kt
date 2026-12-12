package com.example.hotdog.feature.caja

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.model.Producto
import com.example.hotdog.feature.caja.databinding.ItemProductoMenuBinding
import com.example.hotdog.core.designsystem.R as DesignR

data class ProductoMenuUi(
    val producto: Producto,
    val cantidad: Int,
)

class ProductoMenuAdapter(
    private val alAgregar: (Producto) -> Unit,
    private val alQuitar: (Producto) -> Unit,
) : ListAdapter<ProductoMenuUi, ProductoMenuAdapter.Holder>(Comparador) {

    class Holder(val binding: ItemProductoMenuBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemProductoMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val producto = item.producto
        with(holder.binding) {
            textoNombre.text = producto.nombre
            textoPrecio.text = FormatoDinero.centavos(producto.precioCentavos)
            imagenProducto.setImageResource(DesignR.drawable.ic_hotdog_art)
            imagenProducto.setOnClickListener { alAgregar(producto) }
            textoMas.setOnClickListener { alAgregar(producto) }
            textoMenos.setOnClickListener { alQuitar(producto) }
            textoMenos.isVisible = item.cantidad > 0
            textoCantidadProducto.isVisible = item.cantidad > 0
            textoCantidadProducto.text = item.cantidad.toString()
        }
    }

    private object Comparador : DiffUtil.ItemCallback<ProductoMenuUi>() {
        override fun areItemsTheSame(anterior: ProductoMenuUi, nuevo: ProductoMenuUi) =
            anterior.producto.id == nuevo.producto.id

        override fun areContentsTheSame(anterior: ProductoMenuUi, nuevo: ProductoMenuUi) = anterior == nuevo
    }
}
