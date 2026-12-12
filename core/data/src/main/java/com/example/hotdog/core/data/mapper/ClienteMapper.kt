package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.ClienteEntity
import com.example.hotdog.core.model.Cliente
import com.google.firebase.firestore.DocumentSnapshot

fun ClienteEntity.toModel(): Cliente =
    Cliente(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        telefono = telefono,
        creadoPor = creadoPor,
        creadoEn = creadoEn,
        activo = activo,
    )

fun Cliente.toEntity(): ClienteEntity =
    ClienteEntity(
        id = id,
        negocioId = negocioId,
        nombre = nombre,
        telefono = telefono,
        creadoPor = creadoPor,
        creadoEn = creadoEn,
        activo = activo,
    )

fun Cliente.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "negocioId" to negocioId,
        "nombre" to nombre,
        "telefono" to telefono,
        "creadoPor" to creadoPor,
        "creadoEn" to creadoEn,
        "activo" to activo,
    )

fun DocumentSnapshot.toCliente(): Cliente =
    Cliente(
        id = getString("id") ?: id,
        negocioId = getString("negocioId") ?: "",
        nombre = getString("nombre") ?: "",
        telefono = getString("telefono"),
        creadoPor = getString("creadoPor") ?: "",
        creadoEn = getLong("creadoEn") ?: 0L,
        activo = getBoolean("activo") ?: true,
    )
