package com.example.hotdog.feature.negocio

import android.content.Context
import android.content.Intent

interface NegocioNavegacion {
    fun intentMenu(contexto: Context): Intent
    fun intentLogin(contexto: Context): Intent
}
