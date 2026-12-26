package com.example.hotdog.feature.inventario

import android.content.Context
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioCompraBinding

class FormularioCompraTarjeta(
    context: Context,
    private val item: ItemStock,
    private val alGuardar: (String, Double, Long, (Int?) -> Unit) -> Unit,
) : TarjetaInferior(context) {

    private val contexto = context
    private val binding = TarjetaFormularioCompraBinding.inflate(layoutInflater)
    private var guardando = false

    init {
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        ponerTitulo(R.string.inventario_formulario_compra_titulo)
        ponerContenido(binding.root)
        binding.textoItem.text = contexto.getString(R.string.inventario_compra_item, item.nombre)
        binding.inputCosto.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                guardar()
                true
            } else {
                false
            }
        }
        binding.botonGuardar.setOnClickListener { guardar() }
    }

    private fun guardar() {
        if (guardando) return
        val cantidad = FormatoInventario.parsearDecimal(binding.inputCantidad.text?.toString().orEmpty())
        if (cantidad == null || cantidad <= 0.0) {
            ToastConIcono.triste(contexto, R.string.inventario_error_cantidad_compra)
            return
        }
        val costo = FormatoInventario.parsearCentavos(binding.inputCosto.text?.toString().orEmpty())
        if (costo == null || costo < 0L) {
            ToastConIcono.triste(contexto, R.string.inventario_error_costo)
            return
        }
        guardando = true
        actualizarControles()
        alGuardar(item.id, cantidad, costo) { error ->
            if (!isShowing) return@alGuardar
            guardando = false
            actualizarControles()
            if (error == null) {
                ToastConIcono.feliz(contexto, R.string.inventario_compra_registrada)
                dismiss()
            } else {
                ToastConIcono.triste(contexto, error)
            }
        }
    }

    private fun actualizarControles() {
        binding.progresoCompra.isVisible = guardando
        binding.botonGuardar.isEnabled = !guardando
        binding.inputCantidad.isEnabled = !guardando
        binding.inputCosto.isEnabled = !guardando
    }
}
