package com.example.hotdog.core.model

data class Membresia(
    val usuarioId: String,
    val negocioId: String,
    val rol: String,
    val activo: Boolean = true,
)
