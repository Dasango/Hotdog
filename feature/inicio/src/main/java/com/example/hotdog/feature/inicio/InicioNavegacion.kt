package com.example.hotdog.feature.inicio

import android.content.Context
import android.content.Intent

interface InicioNavegacion {
    fun intentCatalogo(contexto: Context): Intent
    fun intentCaja(contexto: Context): Intent
    fun intentPagos(contexto: Context): Intent
    fun intentCocina(contexto: Context): Intent
    fun intentStock(contexto: Context): Intent
    fun intentMisNegocios(contexto: Context): Intent
    fun intentLogin(contexto: Context): Intent
    fun intentQueHacer(contexto: Context): Intent
}
