package com.example.hotdog.feature.caja

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.caja.databinding.TarjetaDetallePedidoBinding

class DetallePedidoTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaDetallePedidoBinding.inflate(layoutInflater).root)
    }
}
