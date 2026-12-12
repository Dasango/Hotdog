package com.example.hotdog.feature.inventario

import android.content.Context
import com.example.hotdog.core.designsystem.TarjetaInferior
import com.example.hotdog.feature.inventario.databinding.TarjetaFormularioItemStockBinding

class FormularioItemStockTarjeta(context: Context) : TarjetaInferior(context) {

    init {
        ponerContenido(TarjetaFormularioItemStockBinding.inflate(layoutInflater).root)
    }
}
