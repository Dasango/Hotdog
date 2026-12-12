package com.example.hotdog.feature.inventario

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class InventarioViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as InventarioDependencias

    val estado: StateFlow<InventarioEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> InventarioEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InventarioEstado())
}
