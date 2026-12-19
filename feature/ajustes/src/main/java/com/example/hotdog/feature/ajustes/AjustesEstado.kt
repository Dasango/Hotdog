package com.example.hotdog.feature.ajustes

import com.example.hotdog.core.model.Rol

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
) {
    val mostrarAdministracion: Boolean
        get() = hayNegocio && rol == Rol.DUENO && !cargando && mensajeError == null

    val mostrarEditarNegocio: Boolean
        get() = mostrarAdministracion && modoGestion

    val mostrarIndicadorInventario: Boolean
        get() = mostrarAdministracion && hayAlertasInventario
}
