package com.example.hotdog.core.model

data class Pago(
    val id: String,
    val ordenId: String,
    val metodoPagoId: String,
    val montoCentavos: Long,
    val pagadoEn: Long,
)
