package com.example.hotdog.feature.onboarding

import android.content.Context
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.onboarding.databinding.TarjetaUnirseNegocioBinding

class UnirseNegocioTarjeta(
    context: Context,
    private val unirse: (codigo: String, resultado: (Int?) -> Unit) -> Unit,
    private val alCompletar: () -> Unit,
) : TarjetaInferior(context) {

    private val formulario = TarjetaUnirseNegocioBinding.inflate(layoutInflater)

    init {
        ponerTitulo(R.string.onboarding_unirse_titulo)
        ponerContenido(formulario.root)
        formulario.inputCodigo.doAfterTextChanged {
            formulario.campoCodigo.error = null
        }
        formulario.inputCodigo.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                unirseAlNegocio()
                true
            } else {
                false
            }
        }
        formulario.botonUnirse.setOnClickListener { unirseAlNegocio() }
    }

    @Suppress("DEPRECATION")
    override fun show() {
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        super.show()
    }

    private fun unirseAlNegocio() {
        val codigo = formulario.inputCodigo.text?.toString()?.trim().orEmpty()
        if (codigo.isEmpty()) {
            formulario.campoCodigo.error = context.getString(R.string.onboarding_codigo_vacio)
            return
        }
        formulario.campoCodigo.error = null
        establecerCargando(true)
        unirse(codigo) { error ->
            if (!isShowing) return@unirse
            establecerCargando(false)
            if (error == null) {
                dismiss()
                alCompletar()
            } else {
                formulario.campoCodigo.error = context.getString(error)
            }
        }
    }

    private fun establecerCargando(cargando: Boolean) {
        formulario.progresoUnirse.visibility = if (cargando) View.VISIBLE else View.GONE
        formulario.inputCodigo.isEnabled = !cargando
        formulario.botonUnirse.isEnabled = !cargando
        setCancelable(!cargando)
        setCanceledOnTouchOutside(!cargando)
    }
}
