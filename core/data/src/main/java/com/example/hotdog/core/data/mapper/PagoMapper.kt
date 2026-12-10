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
    )

fun Pago.toEntity(): PagoEntity =
    PagoEntity(
        id = id,
        ordenId = ordenId,
        metodoPagoId = metodoPagoId,
        montoCentavos = montoCentavos,
        pagadoEn = pagadoEn,
    )

fun Pago.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "ordenId" to ordenId,
        "metodoPagoId" to metodoPagoId,
        "montoCentavos" to montoCentavos,
        "pagadoEn" to pagadoEn,
    )

fun DocumentSnapshot.toPago(): Pago =
    Pago(
        id = getString("id") ?: id,
        ordenId = getString("ordenId") ?: "",
        metodoPagoId = getString("metodoPagoId") ?: "",
        montoCentavos = getLong("montoCentavos") ?: 0L,
        pagadoEn = getLong("pagadoEn") ?: 0L,
    )
