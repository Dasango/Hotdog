package com.example.hotdog.feature.equipo

import android.content.Context
import android.content.Intent

interface EquipoNavegacion {
    fun intentInicio(contexto: Context): Intent
    fun intentQueHacer(contexto: Context): Intent
}
