package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.MesaEntity
import com.example.hotdog.core.model.Mesa
import com.google.firebase.firestore.DocumentSnapshot

fun MesaEntity.toModel(): Mesa =
    Mesa(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        activo = activo,
    )

fun Mesa.toEntity(): MesaEntity =
    MesaEntity(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        activo = activo,
    )

fun Mesa.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "nombre" to nombre,
        "activo" to activo,
    )

fun DocumentSnapshot.toMesa(): Mesa =
    Mesa(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        nombre = getString("nombre") ?: "",
        activo = getBoolean("activo") ?: true,
    )
