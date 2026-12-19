package com.example.hotdog.feature.ajustes

import android.content.Context
import android.view.WindowManager
import androidx.annotation.StringRes
import com.example.hotdog.feature.ajustes.databinding.TarjetaEditarNombreBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class EditarNombreTarjeta(
    context: Context,
    @StringRes titulo: Int,
    nombreActual: String,
    guardar: (String, (Int?) -> Unit) -> Unit,
) {

    private val dialogo = MaterialAlertDialogBuilder(context).create()

    init {
        val formulario = TarjetaEditarNombreBinding.inflate(dialogo.layoutInflater)
        dialogo.setTitle(titulo)
        dialogo.setView(formulario.root)
        formulario.inputNombre.setText(nombreActual)
        formulario.inputNombre.setSelection(nombreActual.length)
        formulario.botonGuardar.setOnClickListener {
            val nombre = formulario.inputNombre.text?.toString()?.trim().orEmpty()
            if (nombre.isEmpty()) {
                formulario.campoNombre.error = context.getString(R.string.ajustes_nombre_vacio)
            } else {
                formulario.campoNombre.error = null
                formulario.botonGuardar.isEnabled = false
                guardar(nombre) { error ->
                    formulario.botonGuardar.isEnabled = true
                    if (error == null) dialogo.dismiss()
                    else formulario.campoNombre.error = context.getString(error)
                }
            }
        }
    }

    fun show() {
        dialogo.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        dialogo.show()
    }
}
