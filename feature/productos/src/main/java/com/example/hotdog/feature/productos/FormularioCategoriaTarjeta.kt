package com.example.hotdog.feature.productos

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.productos.databinding.TarjetaFormularioCategoriaBinding

class FormularioCategoriaTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaFormularioCategoriaBinding.inflate(layoutInflater).root)
    }
}
