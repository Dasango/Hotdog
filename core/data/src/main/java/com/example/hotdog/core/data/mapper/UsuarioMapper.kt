package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.UsuarioEntity
import com.example.hotdog.core.model.Usuario
import com.google.firebase.firestore.DocumentSnapshot

fun UsuarioEntity.toModel(): Usuario =
    Usuario(
        id = id,
        nombre = nombre,
        creadoEn = creadoEn,
    )

fun UsuarioEntity.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "nombre" to nombre,
        "passwordHash" to passwordHash,
        "passwordSalt" to passwordSalt,
        "creadoEn" to creadoEn,
    )

fun DocumentSnapshot.toUsuarioEntity(): UsuarioEntity =
    UsuarioEntity(
        id = getString("id") ?: id,
        nombre = getString("nombre") ?: "",
        passwordHash = getString("passwordHash") ?: "",
        passwordSalt = getString("passwordSalt") ?: "",
        creadoEn = getLong("creadoEn") ?: 0L,
    )
