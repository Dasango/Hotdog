package com.example.hotdog.feature.onboarding

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.onboarding.databinding.TarjetaCrearNegocioBinding

class CrearNegocioTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaCrearNegocioBinding.inflate(layoutInflater).root)
    }
}
