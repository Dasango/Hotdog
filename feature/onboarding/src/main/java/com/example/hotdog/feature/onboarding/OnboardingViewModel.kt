package com.example.hotdog.feature.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as OnboardingDependencias

    val estado: StateFlow<OnboardingEstado> = dependencias.sesion.negocioActivo
        .map { negocioId -> OnboardingEstado(hayNegocio = negocioId != null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OnboardingEstado())
}
