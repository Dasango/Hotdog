package com.example.hotdog.core.designsystem

import android.content.Context
import android.content.Intent
import androidx.annotation.IdRes

interface NavegacionBarra {
    fun intentPestana(contexto: Context, @IdRes pestana: Int): Intent?
    fun intentModoTrabajo(contexto: Context): Intent
}
