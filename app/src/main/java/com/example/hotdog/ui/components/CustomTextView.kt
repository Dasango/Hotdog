package com.example.hotdog.ui.components

import android.content.Context
import android.util.AttributeSet
import com.example.hotdog.R
import com.google.android.material.textview.MaterialTextView
import java.util.Locale

/**
 * Componente reutilizable de texto basado en MaterialTextView.
 * Permite formatear precios y calificaciones de forma uniforme en toda la app.
 */
class CustomTextView(
    context: Context,
    attrs: AttributeSet? = null
) : MaterialTextView(context, attrs) {

    fun setPrice(amount: Double) {
        text = String.format(Locale.US, context.getString(R.string.price_format), amount)
    }

    fun setRatingValue(rating: Double) {
        text = String.format(Locale.US, context.getString(R.string.rating_format), rating)
    }
}
