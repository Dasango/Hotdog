package com.example.hotdog.core.model

data class Producto(
    val id: String,
    val categoriaId: String,
    val nombre: String,
    val precioCentavos: Long,
    val foto: String? = null,
    val visibleEnMenu: Boolean = true,
    val activo: Boolean = true,
)
