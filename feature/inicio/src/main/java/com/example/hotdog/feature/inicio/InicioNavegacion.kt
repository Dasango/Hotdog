package com.example.hotdog.feature.inicio

import android.content.Context
import android.content.Intent

interface InicioNavegacion {
    fun intentLogin(contexto: Context): Intent
    fun intentMenu(contexto: Context): Intent
    fun intentOnboarding(contexto: Context): Intent
}
