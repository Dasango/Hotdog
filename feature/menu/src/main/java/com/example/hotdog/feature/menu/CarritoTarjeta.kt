package com.example.hotdog.feature.menu

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.menu.databinding.TarjetaCarritoBinding

class CarritoTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaCarritoBinding.inflate(layoutInflater).root)
    }
}
