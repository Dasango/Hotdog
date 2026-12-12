package com.example.hotdog.feature.ajustes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AjustesViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AjustesDependencias

    val estado: StateFlow<AjustesEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> AjustesEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AjustesEstado())
}
