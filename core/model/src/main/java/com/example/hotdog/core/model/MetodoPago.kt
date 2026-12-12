package com.example.hotdog.core.model

data class MetodoPago(
    val id: String,
    val negocioId: String,
    val nombre: String,
    val activo: Boolean = true,
)
