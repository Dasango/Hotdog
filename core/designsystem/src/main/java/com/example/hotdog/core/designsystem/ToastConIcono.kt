package com.example.hotdog.core.designsystem

import android.content.Context
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

object ToastConIcono {

    fun feliz(context: Context, @StringRes texto: Int) =
        mostrar(context, context.getString(texto), R.drawable.icon_hotdog_laughter)

    fun feliz(context: Context, texto: String) =
        mostrar(context, texto, R.drawable.icon_hotdog_laughter)

    fun triste(context: Context, @StringRes texto: Int) =
        mostrar(context, context.getString(texto), R.drawable.icon_hotdog_sad)

    fun triste(context: Context, texto: String) =
        mostrar(context, texto, R.drawable.icon_hotdog_sad)

    fun mostrar(context: Context, @StringRes texto: Int, @DrawableRes icono: Int) =
        mostrar(context, context.getString(texto), icono)

    @Suppress("DEPRECATION")
    fun mostrar(context: Context, texto: String, @DrawableRes icono: Int) {
        val vista = LayoutInflater.from(context).inflate(R.layout.toast_icono, null)
        vista.findViewById<ImageView>(R.id.iconoToast).setImageResource(icono)
        vista.findViewById<TextView>(R.id.textoToast).text = texto
        Toast(context).apply {
            duration = Toast.LENGTH_SHORT
            view = vista
            show()
        }
    }
}