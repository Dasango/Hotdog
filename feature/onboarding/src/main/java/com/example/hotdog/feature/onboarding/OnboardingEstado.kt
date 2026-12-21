package com.example.hotdog.feature.onboarding

data class OnboardingEstado(
    val cargando: Boolean = true,
    val nombreUsuario: String? = null,
    val negocios: List<NegocioOnboarding> = emptyList(),
    val cambiandoNegocio: Boolean = false,
    val mensajeError: String? = null,
) {
    val hayNegocios: Boolean
        get() = negocios.isNotEmpty()

    val mostrarContenido: Boolean
        get() = !cargando && mensajeError == null
}

data class NegocioOnboarding(
    val id: String,
    val nombre: String,
    val rol: String,
    val esUltimoUsado: Boolean = false,
)
