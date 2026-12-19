package com.example.hotdog.feature.productos

import android.content.Context
import android.content.Intent

interface ProductosNavegacion {
    fun intentOnboarding(contexto: Context): Intent
    fun intentModoTrabajo(contexto: Context): Intent
}
