package com.example.hotdog.core.model

data class Mesa(
    val id: String,
    val negocioId: String,
    val nombre: String,
    val activo: Boolean = true,
)
