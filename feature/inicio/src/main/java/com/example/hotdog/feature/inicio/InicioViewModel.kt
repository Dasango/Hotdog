package com.example.hotdog.feature.inicio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InicioViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as InicioDependencias

    private val _estado = MutableStateFlow(InicioEstado())
    val estado: StateFlow<InicioEstado> = _estado.asStateFlow()

    init {
        viewModelScope.launch { _estado.value = InicioEstado(destino = decidir()) }
    }

    private suspend fun decidir(): String {
        val sesion = dependencias.sesion
        val usuarioId = sesion.usuarioId ?: return DestinoInicio.LOGIN
        val activo = sesion.negocioActivoId
        if (activo != null && esValido(usuarioId, activo)) return DestinoInicio.MENU
        val ultimo = sesion.ultimoNegocioId
        if (ultimo != null && runCatching { dependencias.cambiarNegocio(ultimo) }.getOrDefault(false)) {
            return DestinoInicio.MENU
        }
        sesion.salirDelNegocio()
        return DestinoInicio.ONBOARDING
    }

    private suspend fun esValido(usuarioId: String, negocioId: String): Boolean {
        val membresia = dependencias.negocioRepository.obtenerMembresia(usuarioId, negocioId) ?: return false
        val negocio = dependencias.negocioRepository.obtenerNegocio(negocioId) ?: return false
        return membresia.activo && negocio.activo
    }
}
