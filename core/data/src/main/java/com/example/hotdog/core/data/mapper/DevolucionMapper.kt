package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.DevolucionEntity
import com.example.hotdog.core.model.Devolucion
import com.google.firebase.firestore.DocumentSnapshot

fun DevolucionEntity.toModel(): Devolucion =
    Devolucion(
        id = id,
        pagoId = pagoId,
        ordenItemId = ordenItemId,
        cantidad = cantidad,
        montoCentavos = montoCentavos,
        motivo = motivo,
        creadaEn = creadaEn,
    )

fun Devolucion.toEntity(): DevolucionEntity =
    DevolucionEntity(
        id = id,
        pagoId = pagoId,
        ordenItemId = ordenItemId,
        cantidad = cantidad,
        montoCentavos = montoCentavos,
        motivo = motivo,
        creadaEn = creadaEn,
    )

fun Devolucion.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "pagoId" to pagoId,
        "ordenItemId" to ordenItemId,
        "cantidad" to cantidad,
        "montoCentavos" to montoCentavos,
        "motivo" to motivo,
        "creadaEn" to creadaEn,
    )

fun DocumentSnapshot.toDevolucion(): Devolucion =
    Devolucion(
        id = getString("id") ?: id,
        pagoId = getString("pagoId") ?: "",
        ordenItemId = getString("ordenItemId"),
        cantidad = (getLong("cantidad") ?: 0L).toInt(),
        montoCentavos = getLong("montoCentavos") ?: 0L,
        motivo = getString("motivo") ?: "",
        creadaEn = getLong("creadaEn") ?: 0L,
    )
