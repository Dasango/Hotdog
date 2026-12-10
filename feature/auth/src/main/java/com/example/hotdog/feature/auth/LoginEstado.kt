package com.example.hotdog.feature.auth

data class LoginEstado(
    val cargando: Boolean = false,
    val errorNombre: Int? = null,
    val errorPassword: Int? = null,
    val listo: Boolean = false,
    val tieneNegocios: Boolean = false,
)