package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.MembresiaEntity
import com.example.hotdog.core.model.Membresia
import com.example.hotdog.core.model.Rol
import com.google.firebase.firestore.DocumentSnapshot

fun MembresiaEntity.toModel(): Membresia =
    Membresia(
        usuarioId = usuarioId,
        negocioId = negocioId,
        rol = Rol.normalizar(rol),
        activo = activo,
    )

fun Membresia.toEntity(): MembresiaEntity =
    MembresiaEntity(
        usuarioId = usuarioId,
        negocioId = negocioId,
        rol = rol,
        activo = activo,
    )

fun Membresia.toMap(): Map<String, Any?> =
    mapOf(
        "usuarioId" to usuarioId,
        "negocioId" to negocioId,
        "rol" to rol,
        "activo" to activo,
    )

fun DocumentSnapshot.toMembresia(): Membresia =
    Membresia(
        usuarioId = getString("usuarioId") ?: "",
        negocioId = getString("negocioId") ?: "",
        rol = Rol.normalizar(getString("rol")),
        activo = getBoolean("activo") ?: true,
    )
