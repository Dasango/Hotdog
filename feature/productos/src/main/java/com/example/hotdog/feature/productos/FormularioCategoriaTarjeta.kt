package com.example.hotdog.feature.productos

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.core.model.Categoria
import com.example.hotdog.feature.productos.databinding.TarjetaFormularioCategoriaBinding

class FormularioCategoriaTarjeta(
    context: Context,
    private val viewModel: ProductosViewModel,
    private val categoria: Categoria? = null,
) : TarjetaInferior(context) {

    private val binding = TarjetaFormularioCategoriaBinding.inflate(layoutInflater)

    init {
        ponerTitulo(
            if (categoria == null) {
                R.string.productos_formulario_categoria_nueva
            } else {
                R.string.productos_formulario_categoria_editar
            },
        )
        ponerContenido(binding.root)
        binding.inputNombre.setText(categoria?.nombre.orEmpty())
        binding.inputNombre.setSelection(binding.inputNombre.text?.length ?: 0)
        binding.botonCancelar.setOnClickListener { dismiss() }
        binding.botonGuardar.setOnClickListener {
            viewModel.guardarCategoria(categoria?.id, binding.inputNombre.text?.toString().orEmpty())
        }
    }
}
