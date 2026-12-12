package com.example.hotdog.feature.inventario

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioCompraBinding

class FormularioCompraTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaFormularioCompraBinding.inflate(layoutInflater).root)
    }
}
