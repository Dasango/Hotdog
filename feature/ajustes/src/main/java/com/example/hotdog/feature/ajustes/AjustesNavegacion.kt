package com.example.hotdog.feature.ajustes

import android.content.Context
import android.content.Intent

interface AjustesNavegacion {
    fun intentOnboarding(contexto: Context): Intent
    fun intentLogin(contexto: Context): Intent
    fun intentGestion(contexto: Context): Intent
    fun intentModoTrabajo(contexto: Context): Intent
    fun intentEquipo(contexto: Context): Intent? = null
    fun intentClientes(contexto: Context): Intent? = null
}
