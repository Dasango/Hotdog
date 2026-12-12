package com.example.hotdog.feature.auth

import android.content.Context
import android.content.Intent

interface AuthNavegacion {
    fun intentInicio(contexto: Context): Intent
}
