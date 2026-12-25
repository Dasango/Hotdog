package com.example.hotdog.feature.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class VentasViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as VentasDependencias
    private val pestanaSeleccionada = MutableStateFlow(VentasPestana.HISTORIAL)

    fun seleccionarPestana(pestana: VentasPestana) {
        pestanaSeleccionada.value = pestana
    }

    val estado: StateFlow<VentasEstado> = combine(
        dependencias.sesion.negocioActivo,
        dependencias.sesion.rolActivo,
        pestanaSeleccionada,
    ) { negocioId, rol, pestana ->
        val acceso = when {
            negocioId == null -> VentasAcceso.SIN_NEGOCIO
            rol != Rol.DUENO -> VentasAcceso.RESTRINGIDO
            else -> VentasAcceso.PERMITIDO
        }
        VentasEstado(
            acceso = acceso,
            negocioId = negocioId,
            rol = rol,
            pestana = pestana,
            mensajeError = if (acceso == VentasAcceso.SIN_NEGOCIO) {
                "No hay un negocio activo"
            } else {
                null
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VentasEstado())
}
