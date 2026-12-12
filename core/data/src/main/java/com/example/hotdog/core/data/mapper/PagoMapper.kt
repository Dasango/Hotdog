package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.PagoEntity
import com.example.hotdog.core.model.Pago
import com.google.firebase.firestore.DocumentSnapshot

fun PagoEntity.toModel(): Pago =
    Pago(
        id = id,
        ordenId = ordenId,
        metodoPagoId = metodoPagoId,
        montoCentavos = montoCentavos,
        pagadoEn = pagadoEn,
        usuarioId = usuarioId,
        clienteId = clienteId,
        saldadoEn = saldadoEn,
        saldadoMetodoPagoId = saldadoMetodoPagoId,
    )

fun Pago.toEntity(): PagoEntity =
    PagoEntity(
        id = id,
        ordenId = ordenId,
        metodoPagoId = metodoPagoId,
        montoCentavos = montoCentavos,
        pagadoEn = pagadoEn,
        usuarioId = usuarioId,
        clienteId = clienteId,
        saldadoEn = saldadoEn,
        saldadoMetodoPagoId = saldadoMetodoPagoId,
    )

fun Pago.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "ordenId" to ordenId,
        "metodoPagoId" to metodoPagoId,
        "montoCentavos" to montoCentavos,
        "pagadoEn" to pagadoEn,
        "usuarioId" to usuarioId,
        "clienteId" to clienteId,
        "saldadoEn" to saldadoEn,
        "saldadoMetodoPagoId" to saldadoMetodoPagoId,
    )

fun DocumentSnapshot.toPago(): Pago =
    Pago(
        id = getString("id") ?: id,
        ordenId = getString("ordenId") ?: "",
        metodoPagoId = getString("metodoPagoId") ?: "",
        montoCentavos = getLong("montoCentavos") ?: 0L,
        pagadoEn = getLong("pagadoEn") ?: 0L,
        usuarioId = getString("usuarioId") ?: "",
        clienteId = getString("clienteId"),
        saldadoEn = getLong("saldadoEn"),
        saldadoMetodoPagoId = getString("saldadoMetodoPagoId"),
    )
