package com.example.hotdog.core.model

data class Invitacion(
    val codigo: String,
    val negocioId: String,
    val rol: String,
    val expira: Long,
    val usada: Boolean = false,
)
