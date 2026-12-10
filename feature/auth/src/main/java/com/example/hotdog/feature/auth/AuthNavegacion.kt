package com.example.hotdog.feature.auth

import android.content.Context
import android.content.Intent

interface AuthNavegacion {
    fun intentMenuPrincipal(contexto: Context): Intent
    fun intentQueHacer(contexto: Context): Intent
}