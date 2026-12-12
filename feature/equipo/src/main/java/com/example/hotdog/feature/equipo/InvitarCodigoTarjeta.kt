package com.example.hotdog.feature.equipo

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.equipo.databinding.TarjetaInvitarCodigoBinding

class InvitarCodigoTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaInvitarCodigoBinding.inflate(layoutInflater).root)
    }
}
