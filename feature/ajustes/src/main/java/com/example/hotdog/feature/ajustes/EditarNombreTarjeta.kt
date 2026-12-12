package com.example.hotdog.feature.ajustes

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.ajustes.databinding.TarjetaEditarNombreBinding

class EditarNombreTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaEditarNombreBinding.inflate(layoutInflater).root)
    }
}
