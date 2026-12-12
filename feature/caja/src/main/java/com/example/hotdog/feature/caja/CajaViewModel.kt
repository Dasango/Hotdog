package com.example.hotdog.feature.caja

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CajaViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as CajaDependencias

    val estado: StateFlow<CajaEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> CajaEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CajaEstado())
}
