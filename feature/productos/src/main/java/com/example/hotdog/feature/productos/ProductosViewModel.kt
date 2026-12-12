package com.example.hotdog.feature.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as ProductosDependencias

    val estado: StateFlow<ProductosEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> ProductosEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProductosEstado())
}
