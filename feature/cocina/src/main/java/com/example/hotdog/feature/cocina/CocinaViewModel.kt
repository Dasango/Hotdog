package com.example.hotdog.feature.cocina

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CocinaViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as CocinaDependencias

    val estado: StateFlow<CocinaEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> CocinaEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CocinaEstado())
}
