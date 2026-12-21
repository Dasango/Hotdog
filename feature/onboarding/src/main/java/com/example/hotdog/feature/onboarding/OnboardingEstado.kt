package com.example.hotdog.feature.onboarding

import com.example.hotdog.core.model.Rol

data class OnboardingEstado(
    val cargando: Boolean = true,
    val nombreUsuario: String? = null,
    val negocios: List<NegocioOnboarding> = emptyList(),
    val negocioActivoId: String? = null,
    val rolActivo: String? = null,
    val cambiandoNegocio: Boolean = false,
    val mensajeError: String? = null,
) {
    val hayNegocios: Boolean
        get() = negocios.isNotEmpty()

    val mostrarContenido: Boolean
        get() = !cargando && mensajeError == null

    val mostrarAdministracion: Boolean
        get() = mostrarContenido && negocioActivoId != null && rolActivo == Rol.DUENO
}

data class NegocioOnboarding(
    val id: String,
    val nombre: String,
    val rol: String,
    val esUltimoUsado: Boolean = false,
)
