package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.InvitacionEntity
import com.example.hotdog.core.model.Invitacion
import com.example.hotdog.core.model.Rol
import com.google.firebase.firestore.DocumentSnapshot

fun InvitacionEntity.toModel(): Invitacion =
    Invitacion(
        codigo = codigo,
        negocioId = negocioId,
        rol = Rol.normalizar(rol),
        expira = expira,
        usada = usada,
    )

fun Invitacion.toEntity(): InvitacionEntity =
    InvitacionEntity(
        codigo = codigo,
        negocioId = negocioId,
        rol = rol,
        expira = expira,
        usada = usada,
    )

fun Invitacion.toMap(): Map<String, Any?> =
    mapOf(
        "codigo" to codigo,
        "negocioId" to negocioId,
        "rol" to rol,
        "expira" to expira,
        "usada" to usada,
    )

fun DocumentSnapshot.toInvitacion(): Invitacion =
    Invitacion(
        codigo = getString("codigo") ?: id,
        negocioId = getString("negocioId") ?: "",
        rol = Rol.normalizar(getString("rol")),
        expira = getLong("expira") ?: 0L,
        usada = getBoolean("usada") ?: false,
    )
