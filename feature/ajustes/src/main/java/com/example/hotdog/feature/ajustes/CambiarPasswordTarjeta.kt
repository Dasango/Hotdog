package com.example.hotdog.feature.ajustes

import android.content.Context
import android.view.View
import android.view.WindowManager
import androidx.core.widget.doAfterTextChanged
import com.example.hotdog.core.model.ReglasUsuario
import com.example.hotdog.feature.ajustes.databinding.TarjetaCambiarPasswordBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CambiarPasswordTarjeta(
    private val context: Context,
    private val cambiarPassword: (actual: String, nueva: String, resultado: (Int?) -> Unit) -> Unit,
    private val alCompletar: () -> Unit,
) {

    private val dialogo = MaterialAlertDialogBuilder(context).create()
    private val formulario = TarjetaCambiarPasswordBinding.inflate(dialogo.layoutInflater)

    init {
        dialogo.setTitle(R.string.ajustes_cambiar_password)
        dialogo.setView(formulario.root)

        formulario.inputPasswordActual.doAfterTextChanged {
            formulario.campoPasswordActual.error = null
            formulario.textoError.visibility = View.GONE
        }
        formulario.inputPasswordNueva.doAfterTextChanged {
            formulario.campoPasswordNueva.error = null
            formulario.textoError.visibility = View.GONE
        }
        formulario.inputPasswordConfirmar.doAfterTextChanged {
            formulario.campoPasswordConfirmar.error = null
            formulario.textoError.visibility = View.GONE
        }

        formulario.botonGuardar.setOnClickListener {
            guardar()
        }
    }

    private fun guardar() {
        val actual = formulario.inputPasswordActual.text?.toString().orEmpty()
        val nueva = formulario.inputPasswordNueva.text?.toString().orEmpty()
        val confirmar = formulario.inputPasswordConfirmar.text?.toString().orEmpty()

        limpiarErrores()

        if (actual.isEmpty()) {
            formulario.campoPasswordActual.error = context.getString(R.string.ajustes_password_actual_vacia)
            return
        }
        if (!ReglasUsuario.passwordValida(nueva)) {
            formulario.campoPasswordNueva.error = context.getString(
                R.string.ajustes_password_corta,
                ReglasUsuario.PASSWORD_MINIMO,
            )
            return
        }
        if (nueva != confirmar) {
            formulario.campoPasswordConfirmar.error = context.getString(R.string.ajustes_password_no_coincide)
            return
        }

        establecerCargando(true)
        cambiarPassword(actual, nueva) { error ->
            if (!dialogo.isShowing) return@cambiarPassword
            establecerCargando(false)
            when (error) {
                null -> {
                    dialogo.dismiss()
                    alCompletar()
                }
                R.string.ajustes_password_incorrecta,
                R.string.ajustes_password_actual_vacia -> {
                    formulario.campoPasswordActual.error = context.getString(error)
                }
                R.string.ajustes_password_corta -> {
                    formulario.campoPasswordNueva.error = context.getString(
                        error,
                        ReglasUsuario.PASSWORD_MINIMO,
                    )
                }
                else -> {
                    formulario.textoError.text = context.getString(error)
                    formulario.textoError.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun limpiarErrores() {
        formulario.campoPasswordActual.error = null
        formulario.campoPasswordNueva.error = null
        formulario.campoPasswordConfirmar.error = null
        formulario.textoError.visibility = View.GONE
    }

    private fun establecerCargando(cargando: Boolean) {
        formulario.progresoGuardado.visibility = if (cargando) View.VISIBLE else View.GONE
        formulario.inputPasswordActual.isEnabled = !cargando
        formulario.inputPasswordNueva.isEnabled = !cargando
        formulario.inputPasswordConfirmar.isEnabled = !cargando
        formulario.botonGuardar.isEnabled = !cargando
        dialogo.setCancelable(!cargando)
        dialogo.setCanceledOnTouchOutside(!cargando)
    }

    fun show() {
        dialogo.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        dialogo.show()
    }
}
