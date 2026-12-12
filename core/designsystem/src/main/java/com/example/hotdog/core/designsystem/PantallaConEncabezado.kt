package com.example.hotdog.core.designsystem

import android.app.Activity
import android.view.View
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.hotdog.core.designsystem.databinding.IncludeEncabezadoBinding

object PantallaConEncabezado {

    fun aplicar(activity: Activity, raiz: View, encabezado: IncludeEncabezadoBinding, @StringRes titulo: Int) {
        encabezado.textoTitulo.setText(titulo)
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).isAppearanceLightStatusBars = true
        val arribaEncabezado = encabezado.root.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            vista.updatePadding(left = barras.left, right = barras.right, bottom = barras.bottom)
            encabezado.root.updatePadding(top = arribaEncabezado + barras.top)
            WindowInsetsCompat.CONSUMED
        }
    }
}
