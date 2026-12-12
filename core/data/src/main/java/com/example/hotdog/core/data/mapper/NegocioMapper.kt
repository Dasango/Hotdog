package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.NegocioEntity
import com.example.hotdog.core.model.Negocio
import com.google.firebase.firestore.DocumentSnapshot

fun NegocioEntity.toModel(): Negocio =
    Negocio(
        id = id,
        nombre = nombre,
        logo = logo,
        creadoEn = creadoEn,
        activo = activo,
    )

fun Negocio.toEntity(): NegocioEntity =
    NegocioEntity(
        id = id,
        nombre = nombre,
        logo = logo,
        creadoEn = creadoEn,
        activo = activo,
    )

fun Negocio.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "nombre" to nombre,
        "logo" to logo,
        "creadoEn" to creadoEn,
        "activo" to activo,
    )

fun DocumentSnapshot.toNegocio(): Negocio =
    Negocio(
        id = getString("id") ?: id,
        nombre = getString("nombre") ?: "",
        logo = getString("logo"),
        creadoEn = getLong("creadoEn") ?: 0L,
        activo = getBoolean("activo") ?: true,
    )
