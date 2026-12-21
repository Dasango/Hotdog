package com.example.hotdog.feature.onboarding

import android.content.Context
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.onboarding.databinding.TarjetaCrearNegocioBinding

class CrearNegocioTarjeta(
    context: Context,
    private val crear: (nombre: String, resultado: (Int?) -> Unit) -> Unit,
    private val alCompletar: () -> Unit,
) : TarjetaInferior(context) {

    private val formulario = TarjetaCrearNegocioBinding.inflate(layoutInflater)

    init {
        ponerTitulo(R.string.onboarding_crear_titulo)
        ponerContenido(formulario.root)
        formulario.inputNombre.doAfterTextChanged {
            formulario.campoNombre.error = null
        }
        formulario.inputNombre.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                crearNegocio()
                true
            } else {
                false
            }
        }
        formulario.botonCrear.setOnClickListener { crearNegocio() }
    }

    @Suppress("DEPRECATION")
    override fun show() {
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        super.show()
    }

    private fun crearNegocio() {
        val nombre = formulario.inputNombre.text?.toString()?.trim().orEmpty()
        if (nombre.isEmpty()) {
            formulario.campoNombre.error = context.getString(R.string.onboarding_nombre_vacio)
            return
        }
        formulario.campoNombre.error = null
        establecerCargando(true)
        crear(nombre) { error ->
            if (!isShowing) return@crear
            establecerCargando(false)
            if (error == null) {
                dismiss()
                alCompletar()
            } else {
                formulario.campoNombre.error = context.getString(error)
            }
        }
    }

    private fun establecerCargando(cargando: Boolean) {
        formulario.progresoCrear.visibility = if (cargando) View.VISIBLE else View.GONE
        formulario.inputNombre.isEnabled = !cargando
        formulario.botonCrear.isEnabled = !cargando
        setCancelable(!cargando)
        setCanceledOnTouchOutside(!cargando)
    }
}
