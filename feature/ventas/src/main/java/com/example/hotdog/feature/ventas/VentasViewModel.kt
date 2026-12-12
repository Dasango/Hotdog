package com.example.hotdog.feature.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class VentasViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as VentasDependencias

    val estado: StateFlow<VentasEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> VentasEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VentasEstado())
}
