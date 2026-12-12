package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.MetodoPagoEntity
import com.example.hotdog.core.model.MetodoPago
import com.google.firebase.firestore.DocumentSnapshot

fun MetodoPagoEntity.toModel(): MetodoPago =
    MetodoPago(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        activo = activo,
    )

fun MetodoPago.toEntity(): MetodoPagoEntity =
    MetodoPagoEntity(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        activo = activo,
    )

fun MetodoPago.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "nombre" to nombre,
        "activo" to activo,
    )

fun DocumentSnapshot.toMetodoPago(): MetodoPago =
    MetodoPago(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        nombre = getString("nombre") ?: "",
        activo = getBoolean("activo") ?: true,
    )
