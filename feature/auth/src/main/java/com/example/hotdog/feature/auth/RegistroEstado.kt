package com.example.hotdog.feature.auth

data class RegistroEstado(
    val cargando: Boolean = false,
    val errorNombre: Int? = null,
    val errorPassword: Int? = null,
    val errorConfirmar: Int? = null,
    val errorTerminos: Int? = null,
    val listo: Boolean = false,
)
