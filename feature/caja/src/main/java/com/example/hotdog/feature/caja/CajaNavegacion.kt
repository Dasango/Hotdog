package com.example.hotdog.feature.caja

import android.content.Context
import android.content.Intent

interface CajaNavegacion {
    fun intentCobrar(contexto: Context, ordenId: String): Intent
}
