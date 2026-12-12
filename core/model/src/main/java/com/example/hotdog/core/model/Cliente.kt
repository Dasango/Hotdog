package com.example.hotdog.core.model

data class Cliente(
    val id: String,
    val negocioId: String,
    val nombre: String,
    val telefono: String? = null,
    val creadoPor: String,
    val creadoEn: Long,
    val activo: Boolean = true,
)
