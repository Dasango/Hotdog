package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.OrdenEntity
import com.example.hotdog.core.model.Orden
import com.google.firebase.firestore.DocumentSnapshot

fun OrdenEntity.toModel(): Orden =
    Orden(
        id = id,
        negocioId = negocioId,
        usuarioId = usuarioId,
        mesaId = mesaId,
        clienteId = clienteId,
        numero = numero,
        estado = estado,
        descuentoCentavos = descuentoCentavos,
        totalCentavos = totalCentavos,
        creadaEn = creadaEn,
    )

fun Orden.toEntity(): OrdenEntity =
    OrdenEntity(
        id = id,
        negocioId = negocioId,
        usuarioId = usuarioId,
        mesaId = mesaId,
        clienteId = clienteId,
        numero = numero,
        estado = estado,
        descuentoCentavos = descuentoCentavos,
        totalCentavos = totalCentavos,
        creadaEn = creadaEn,
    )

fun Orden.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "usuarioId" to usuarioId,
        "mesaId" to mesaId,
        "clienteId" to clienteId,
        "numero" to numero,
        "estado" to estado,
        "descuentoCentavos" to descuentoCentavos,
        "totalCentavos" to totalCentavos,
        "creadaEn" to creadaEn,
    )

fun DocumentSnapshot.toOrden(): Orden =
    Orden(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        usuarioId = getString("usuarioId") ?: "",
        mesaId = getString("mesaId"),
        clienteId = getString("clienteId"),
        numero = (getLong("numero") ?: 0L).toInt(),
        estado = getString("estado") ?: "",
        descuentoCentavos = getLong("descuentoCentavos") ?: 0L,
        totalCentavos = getLong("totalCentavos") ?: 0L,
        creadaEn = getLong("creadaEn") ?: 0L,
    )
