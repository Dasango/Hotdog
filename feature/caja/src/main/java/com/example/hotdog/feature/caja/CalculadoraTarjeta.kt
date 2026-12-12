package com.example.hotdog.feature.caja

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.caja.databinding.TarjetaCalculadoraBinding

class CalculadoraTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaCalculadoraBinding.inflate(layoutInflater).root)
    }
}
