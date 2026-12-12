package com.example.hotdog.core.model

data class Categoria(
    val id: String,
    val negocioId: String,
    val nombre: String,
    val orden: Int = 0,
    val activo: Boolean = true,
)
