package com.example.hotdog.feature.inventario

import android.content.Context
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioAjusteBinding

class FormularioAjusteTarjeta(
    context: Context,
    private val item: ItemStock,
    private val alGuardar: (String, Double, (Int?) -> Unit) -> Unit,
) : TarjetaInferior(context) {

    private val contexto = context
    private val binding = TarjetaFormularioAjusteBinding.inflate(layoutInflater)
    private var guardando = false

    init {
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        ponerTitulo(R.string.inventario_formulario_ajuste_titulo)
        ponerContenido(binding.root)
        binding.textoItem.text = contexto.getString(R.string.inventario_ajuste_item, item.nombre)
        binding.inputCantidad.setText(FormatoInventario.cantidad(item.cantidad))
        binding.inputCantidad.setSelection(binding.inputCantidad.text?.length ?: 0)
        binding.inputCantidad.setOnEditorActionListener { _, actionId, _ ->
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
        if (cantidad == null) {
            ToastConIcono.triste(contexto, R.string.inventario_error_cantidad_ajuste)
            return
        }
        guardando = true
        actualizarControles()
        alGuardar(item.id, cantidad) { error ->
            if (!isShowing) return@alGuardar
            guardando = false
            actualizarControles()
            if (error == null) {
                ToastConIcono.feliz(contexto, R.string.inventario_cantidad_ajustada)
                dismiss()
            } else {
                ToastConIcono.triste(contexto, error)
            }
        }
    }

    private fun actualizarControles() {
        binding.progresoAjuste.isVisible = guardando
        binding.botonGuardar.isEnabled = !guardando
        binding.inputCantidad.isEnabled = !guardando
    }
}
