package com.example.hotdog.core.model

data class Negocio(
    val id: String,
    val nombre: String,
    val logo: String? = null,
    val creadoEn: Long,
    val activo: Boolean = true,
)
