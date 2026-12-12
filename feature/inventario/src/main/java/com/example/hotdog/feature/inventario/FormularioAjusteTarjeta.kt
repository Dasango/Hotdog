package com.example.hotdog.feature.inventario

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioAjusteBinding

class FormularioAjusteTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaFormularioAjusteBinding.inflate(layoutInflater).root)
    }
}
