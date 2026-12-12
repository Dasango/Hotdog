package com.example.hotdog.feature.auth

import android.content.Context
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

object ToastConIcono {

    @Suppress("DEPRECATION")
    fun mostrar(context: Context, @StringRes texto: Int, @DrawableRes icono: Int) {
        val vista = LayoutInflater.from(context).inflate(R.layout.toast_icono, null)
        vista.findViewById<ImageView>(R.id.iconoToast).setImageResource(icono)
        vista.findViewById<TextView>(R.id.textoToast).setText(texto)
        Toast(context).apply {
            duration = Toast.LENGTH_SHORT
            view = vista
            show()
        }
    }
}
