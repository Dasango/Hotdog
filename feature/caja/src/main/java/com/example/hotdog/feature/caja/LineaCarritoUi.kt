package com.example.hotdog.feature.caja

import com.example.hotdog.core.model.Producto

data class LineaCarritoUi(
    val producto: Producto,
    val cantidad: Int,
) {
    val subtotalCentavos: Long
        get() = producto.precioCentavos * cantidad
}
