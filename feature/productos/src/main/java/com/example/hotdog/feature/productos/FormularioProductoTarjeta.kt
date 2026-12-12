package com.example.hotdog.feature.productos

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.productos.databinding.TarjetaFormularioProductoBinding

class FormularioProductoTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaFormularioProductoBinding.inflate(layoutInflater).root)
    }
}
