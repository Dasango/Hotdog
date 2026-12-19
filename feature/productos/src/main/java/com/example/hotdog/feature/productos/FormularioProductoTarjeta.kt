package com.example.hotdog.feature.productos

import android.content.Context
import android.view.LayoutInflater
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.feature.productos.databinding.ItemChipCategoriaBinding
import com.example.hotdog.feature.productos.databinding.ItemDisponibleIngredienteBinding
import com.example.hotdog.feature.productos.databinding.ItemIngredienteProductoBinding
import com.example.hotdog.feature.productos.databinding.TarjetaFormularioProductoBinding

class FormularioProductoTarjeta(
    context: Context,
    private val viewModel: ProductosViewModel,
    private val producto: ProductoUi? = null,
    private val alCrearCategoria: () -> Unit,
    private val alDesactivar: (String) -> Unit,
) : TarjetaInferior(context) {

    private val binding = TarjetaFormularioProductoBinding.inflate(layoutInflater)
    private val ingredientes = mutableListOf<IngredienteDraft>()
    private var categoriasActuales: List<Categoria> = emptyList()
    private var categoriasRenderizadas: List<Categoria>? = null
    private var seleccionRenderizada: String? = null
    private var categoriaSeleccionadaId: String? = producto?.producto?.categoriaId
    private var itemsStockActuales: List<ItemStock> = emptyList()
    private var disponiblesVisible: Boolean = false

    init {
        ponerTitulo(
            if (producto == null) {
                R.string.productos_formulario_producto_nuevo
            } else {
                R.string.productos_formulario_producto_editar
            },
        )
        ponerContenido(binding.root)
        if (categoriaSeleccionadaId != null &&
            viewModel.estado.value.categorias.none { it.id == categoriaSeleccionadaId }
        ) {
            categoriaSeleccionadaId = null
        }
        categoriasActuales = viewModel.estado.value.categorias
        itemsStockActuales = viewModel.estado.value.itemsStock
        if (producto != null) {
            binding.inputNombre.setText(producto.producto.nombre)
            binding.inputPrecio.setText(
                FormatoPrecioProductos.formatearCentavos(producto.producto.precioCentavos),
            )
            producto.ingredientes.forEach { ingrediente ->
                ingredientes += IngredienteDraft(
                    itemStockId = ingrediente.itemStockId,
                    nombre = ingrediente.nombre
                        ?: context.getString(R.string.productos_item_no_disponible),
                    cantidad = FormatoPrecioProductos.formatearCantidad(ingrediente.cantidad),
                )
            }
        }
        binding.botonGuardar.setOnClickListener { guardar() }
        binding.botonDesactivarProducto.isVisible = producto != null
        binding.botonDesactivarProducto.setOnClickListener {
            producto?.let { alDesactivar(it.producto.id) }
        }
        binding.botonAgregarIngrediente.setOnClickListener { alternarDisponibles() }
        binding.botonCrearItemStock.setOnClickListener { binding.bloqueNuevoItem.isVisible = true }
        binding.botonCancelarItem.setOnClickListener { limpiarNuevoItem() }
        binding.botonCrearItem.setOnClickListener { crearItem() }
        binding.casillaVendibleExtra.setOnCheckedChangeListener { _, marcado ->
            binding.bloquePrecioExtra.isVisible = marcado
            if (!marcado) binding.inputPrecioExtra.setText("")
        }
        binding.botonCrearCategoriaFormulario.setOnClickListener { alCrearCategoria() }
        renderizarCategorias()
        renderizarIngredientes()
    }

    fun actualizarEstado(estado: ProductosEstado) {
        if (categoriasActuales != estado.categorias) {
            categoriasActuales = estado.categorias
            if (categoriaSeleccionadaId != null &&
                categoriasActuales.none { it.id == categoriaSeleccionadaId }
            ) {
                categoriaSeleccionadaId = null
            }
            renderizarCategorias()
        }
        if (itemsStockActuales != estado.itemsStock) {
            itemsStockActuales = estado.itemsStock
            if (disponiblesVisible) renderizarDisponibles()
        }
    }

    fun onCategoriaCreada(categoria: Categoria) {
        if (categoriasActuales.none { it.id == categoria.id }) {
            categoriasActuales = categoriasActuales + categoria
        }
        if (categoriaSeleccionadaId == null) {
            categoriaSeleccionadaId = categoria.id
        }
        categoriasRenderizadas = null
        renderizarCategorias()
    }

    fun agregarItemCreado(item: ItemStock) {
        if (itemsStockActuales.none { it.id == item.id }) {
            itemsStockActuales = (itemsStockActuales + item).sortedBy { it.nombre }
        }
        if (ingredientes.none { it.itemStockId == item.id }) {
            ingredientes += IngredienteDraft(
                itemStockId = item.id,
                nombre = item.nombre,
                cantidad = "1",
            )
            renderizarIngredientes()
        }
        limpiarNuevoItem()
        if (disponiblesVisible) renderizarDisponibles()
    }

    private fun guardar() {
        viewModel.guardarProducto(
            id = producto?.producto?.id,
            nombre = binding.inputNombre.text?.toString().orEmpty(),
            precioTexto = binding.inputPrecio.text?.toString().orEmpty(),
            categoriaId = categoriaSeleccionadaId,
            ingredientes = ingredientes.map {
                IngredienteSeleccionado(itemStockId = it.itemStockId, cantidad = it.cantidad)
            },
        )
    }

    private fun renderizarCategorias() {
        val sinCategorias = categoriasActuales.isEmpty()
        binding.scrollCategorias.isVisible = !sinCategorias
        binding.bloqueSinCategorias.isVisible = sinCategorias
        if (categoriasRenderizadas == categoriasActuales &&
            seleccionRenderizada == categoriaSeleccionadaId
        ) {
            return
        }
        categoriasRenderizadas = categoriasActuales
        seleccionRenderizada = categoriaSeleccionadaId
        binding.contenedorCategorias.removeAllViews()
        val inflador = LayoutInflater.from(context)
        categoriasActuales.forEach { categoria ->
            val item = ItemChipCategoriaBinding.inflate(
                inflador,
                binding.contenedorCategorias,
                false,
            )
            item.chipCategoria.text = categoria.nombre
            item.chipCategoria.isSelected = categoria.id == categoriaSeleccionadaId
            item.chipCategoria.setOnClickListener {
                categoriaSeleccionadaId = if (categoriaSeleccionadaId == categoria.id) {
                    null
                } else {
                    categoria.id
                }
                renderizarCategorias()
            }
            binding.contenedorCategorias.addView(item.root)
        }
    }

    private fun renderizarIngredientes() {
        binding.contenedorIngredientes.removeAllViews()
        val inflador = LayoutInflater.from(context)
        ingredientes.forEach { ingrediente ->
            val item = ItemIngredienteProductoBinding.inflate(
                inflador,
                binding.contenedorIngredientes,
                false,
            )
            item.textoNombreIngrediente.text = ingrediente.nombre
            item.inputCantidad.setText(ingrediente.cantidad)
            item.inputCantidad.doAfterTextChanged { texto ->
                ingrediente.cantidad = texto?.toString().orEmpty()
            }
            item.botonQuitar.setOnClickListener {
                ingredientes.removeAll { it.itemStockId == ingrediente.itemStockId }
                renderizarIngredientes()
                if (disponiblesVisible) renderizarDisponibles()
            }
            binding.contenedorIngredientes.addView(item.root)
        }
    }

    private fun alternarDisponibles() {
        disponiblesVisible = !disponiblesVisible
        binding.bloqueDisponibles.isVisible = disponiblesVisible
        if (disponiblesVisible) renderizarDisponibles()
    }

    private fun renderizarDisponibles() {
        binding.bloqueDisponibles.isVisible = disponiblesVisible
        if (!disponiblesVisible) return
        binding.contenedorDisponibles.removeAllViews()
        val seleccionados = ingredientes.map { it.itemStockId }.toSet()
        val disponibles = itemsStockActuales.filter { it.id !in seleccionados }
        binding.textoSinDisponibles.isVisible = disponibles.isEmpty()
        binding.contenedorDisponibles.isVisible = disponibles.isNotEmpty()
        val inflador = LayoutInflater.from(context)
        disponibles.forEach { stock ->
            val item = ItemDisponibleIngredienteBinding.inflate(
                inflador,
                binding.contenedorDisponibles,
                false,
            )
            item.textoNombreDisponible.text = stock.nombre
            item.inputCantidadDisponible.setText("1")
            item.casillaIngrediente.setOnCheckedChangeListener { _, marcado ->
                if (marcado) {
                    val cantidad = item.inputCantidadDisponible.text
                        ?.toString()
                        .orEmpty()
                        .ifBlank { "1" }
                    agregarIngrediente(stock, cantidad)
                }
            }
            binding.contenedorDisponibles.addView(item.root)
        }
    }

    private fun agregarIngrediente(stock: ItemStock, cantidad: String) {
        if (ingredientes.any { it.itemStockId == stock.id }) return
        ingredientes += IngredienteDraft(
            itemStockId = stock.id,
            nombre = stock.nombre,
            cantidad = cantidad,
        )
        renderizarIngredientes()
        renderizarDisponibles()
    }

    private fun crearItem() {
        viewModel.crearItemStockRapido(
            nombre = binding.inputNombreItem.text?.toString().orEmpty(),
            unidad = binding.inputUnidadItem.text?.toString().orEmpty(),
            alertaMinimaTexto = binding.inputAlertaMinima.text?.toString().orEmpty(),
            vendibleComoExtra = binding.casillaVendibleExtra.isChecked,
            precioExtraTexto = binding.inputPrecioExtra.text?.toString().orEmpty(),
        )
    }

    private fun limpiarNuevoItem() {
        binding.inputNombreItem.setText("")
        binding.inputUnidadItem.setText("")
        binding.inputAlertaMinima.setText("")
        binding.casillaVendibleExtra.isChecked = false
        binding.inputPrecioExtra.setText("")
        binding.bloquePrecioExtra.isVisible = false
        binding.bloqueNuevoItem.isVisible = false
    }

    private data class IngredienteDraft(
        val itemStockId: String,
        val nombre: String,
        var cantidad: String,
    )
}
