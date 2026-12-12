package com.example.hotdog.feature.clientes

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.clientes.databinding.TarjetaClientesBinding

class ClientesTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaClientesBinding.inflate(layoutInflater).root)
    }
}
