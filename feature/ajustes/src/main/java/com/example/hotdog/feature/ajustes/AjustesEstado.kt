package com.example.hotdog.feature.ajustes

data class AjustesEstado(
    val hayNegocio: Boolean = false,
    val nombreUsuario: String? = null,
    val nombreNegocio: String? = null,
    val rol: String? = null,
    val modoGestion: Boolean = false,
    val hayAlertasInventario: Boolean = false,
    val cargando: Boolean = false,
    val operacionEnCurso: Boolean = false,
    val mensajeError: String? = null,
)
