package com.example.hotdog.feature.onboarding

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.onboarding.databinding.TarjetaUnirseNegocioBinding

class UnirseNegocioTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaUnirseNegocioBinding.inflate(layoutInflater).root)
    }
}
