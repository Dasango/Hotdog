package com.example.hotdog.feature.inventario

import android.content.Context
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.core.model.Producto
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioItemStockBinding

class FormularioItemStockTarjeta(
    context: Context,
    private val item: ItemStock?,
    private val productos: List<Producto>,
    private val alGuardar: (DatosItemStock, (Int?) -> Unit) -> Unit,
    private val alCargarProductos: (String, (Map<String, Double>?, Int?) -> Unit) -> Unit,
) : TarjetaInferior(context) {

    private val contexto = context
    private val binding = TarjetaFormularioItemStockBinding.inflate(layoutInflater)
    private val seleccionados = mutableSetOf<String>()
    private var cargandoProductos = false
    private var productosListos = item == null
    private var guardando = false

    private val adaptadorProductos = ProductoInventarioAdapter(
        estaSeleccionado = { id -> seleccionados.contains(id) },
        alCambiarSeleccion = { id, seleccionado ->
            if (seleccionado) {
                seleccionados.add(id)
            } else {
                seleccionados.remove(id)
            }
        },
        estaBloqueado = { guardando || cargandoProductos },
    )

    init {
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        ponerTitulo(
            if (item == null) R.string.inventario_formulario_item_titulo
            else R.string.inventario_editar_item_titulo
        )
        ponerContenido(binding.root)
        binding.listaProductos.layoutManager = LinearLayoutManager(contexto)
        binding.listaProductos.adapter = adaptadorProductos
        adaptadorProductos.submitList(productos)
        binding.textoProductosVacio.isVisible = productos.isEmpty()
        item?.let { existente ->
            binding.inputNombre.setText(existente.nombre)
            binding.inputNombre.setSelection(binding.inputNombre.text?.length ?: 0)
            binding.inputUnidad.setText(existente.unidad)
            binding.inputMinimo.setText(FormatoInventario.cantidad(existente.alertaMinima))
            binding.casillaExtra.isChecked = existente.vendibleComoExtra
            binding.inputPrecioExtra.setText(
                existente.precioExtraCentavos?.let { monto -> FormatoInventario.edicionMonto(monto) }.orEmpty()
            )
        }
        binding.campoPrecioExtra.isVisible = binding.casillaExtra.isChecked
        binding.casillaExtra.setOnCheckedChangeListener { _, checked ->
            binding.campoPrecioExtra.isVisible = checked
        }
        binding.botonGuardar.setOnClickListener { guardar() }
        binding.inputPrecioExtra.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                guardar()
                true
            } else {
                false
            }
        }
        actualizarControles()
        if (item != null) cargarProductos(item.id)
    }

    private fun cargarProductos(productoId: String) {
        cargandoProductos = true
        actualizarControles()
        alCargarProductos(productoId) { asociados, error ->
            cargandoProductos = false
            if (error != null) {
                productosListos = false
                if (isShowing) ToastConIcono.triste(contexto, error)
            } else {
                asociados.orEmpty().forEach { (productoAsociadoId, _) ->
                    if (productos.any { it.id == productoAsociadoId }) {
                        seleccionados.add(productoAsociadoId)
                    }
                }
                productosListos = true
            }
            actualizarControles()
        }
    }

    private fun actualizarControles() {
        val bloqueado = guardando || cargandoProductos || !productosListos
        binding.progresoItem.isVisible = guardando || cargandoProductos
        binding.botonGuardar.isEnabled = !bloqueado
        binding.inputNombre.isEnabled = !guardando
        binding.inputUnidad.isEnabled = !guardando
        binding.inputMinimo.isEnabled = !guardando
        binding.casillaExtra.isEnabled = !guardando
        binding.inputPrecioExtra.isEnabled = !guardando
        if (adaptadorProductos.itemCount > 0) {
            adaptadorProductos.notifyItemRangeChanged(0, adaptadorProductos.itemCount)
        }
    }

    private fun guardar() {
        if (guardando || cargandoProductos || !productosListos) return
        val nombre = binding.inputNombre.text?.toString().orEmpty()
        if (nombre.trim().isEmpty()) {
            ToastConIcono.triste(contexto, R.string.inventario_error_nombre_vacio)
            return
        }
        val minimo = FormatoInventario.parsearDecimal(binding.inputMinimo.text?.toString().orEmpty())
        if (minimo == null || minimo < 0.0) {
            ToastConIcono.triste(contexto, R.string.inventario_error_minimo)
            return
        }
        val esExtra = binding.casillaExtra.isChecked
        val precioExtra = if (esExtra) {
            val monto = FormatoInventario.parsearCentavos(binding.inputPrecioExtra.text?.toString().orEmpty())
            if (monto == null || monto <= 0L) {
                ToastConIcono.triste(contexto, R.string.inventario_error_precio_extra)
                return
            }
            monto
        } else {
            null
        }
        guardando = true
        actualizarControles()
        val datos = DatosItemStock(
            id = item?.id,
            nombre = nombre,
            unidad = binding.inputUnidad.text?.toString().orEmpty(),
            minimo = minimo,
            esExtra = esExtra,
            precioExtraCentavos = precioExtra,
            productosSeleccionados = seleccionados.toSet(),
        )
        alGuardar(datos) { error ->
            if (!isShowing) return@alGuardar
            guardando = false
            actualizarControles()
            if (error == null) {
                ToastConIcono.feliz(contexto, R.string.inventario_item_guardado)
                dismiss()
            } else {
                ToastConIcono.triste(contexto, error)
            }
        }
    }
}
