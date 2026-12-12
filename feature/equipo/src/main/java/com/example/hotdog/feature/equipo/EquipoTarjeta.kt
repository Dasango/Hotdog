package com.example.hotdog.feature.equipo

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.equipo.databinding.TarjetaEquipoBinding

class EquipoTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaEquipoBinding.inflate(layoutInflater).root)
    }
}
