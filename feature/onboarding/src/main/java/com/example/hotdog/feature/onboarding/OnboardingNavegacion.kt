package com.example.hotdog.feature.onboarding

import android.content.Context
import android.content.Intent

interface OnboardingNavegacion {
    fun intentMenu(contexto: Context): Intent
    fun intentLogin(contexto: Context): Intent
}
