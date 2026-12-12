package com.example.hotdog.core.model

data class Pago(
    val id: String,
    val ordenId: String,
    val metodoPagoId: String,
    val montoCentavos: Long,
    val pagadoEn: Long,
    val usuarioId: String = "",
    val clienteId: String? = null,
    val saldadoEn: Long? = null,
    val saldadoMetodoPagoId: String? = null,
)
