package com.example.hotdog.feature.negocio

import android.content.Context
import android.content.Intent

interface NegocioNavegacion {
    fun intentInicio(contexto: Context): Intent
}
