package com.example.hotdog.feature.ajustes

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.ajustes.databinding.TarjetaCambiarPasswordBinding

class CambiarPasswordTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaCambiarPasswordBinding.inflate(layoutInflater).root)
    }
}
