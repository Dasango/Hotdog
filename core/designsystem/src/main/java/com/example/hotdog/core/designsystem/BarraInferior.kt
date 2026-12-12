package com.example.hotdog.core.designsystem

import android.app.Activity
import android.content.Intent
import androidx.annotation.IdRes
import androidx.annotation.MenuRes
import androidx.core.view.isVisible
import com.example.hotdog.core.designsystem.databinding.IncludeBarraInferiorBinding
import com.example.hotdog.core.designsystem.databinding.IncludeEncabezadoBinding

object BarraInferior {

    const val EXTRA_MODO_GESTION = "modo_gestion"

    fun esModoGestion(activity: Activity): Boolean =
        activity.intent.getBooleanExtra(EXTRA_MODO_GESTION, false)

    fun trabajo(activity: Activity, barra: IncludeBarraInferiorBinding, @IdRes pestana: Int) {
        configurar(activity, barra, R.menu.nav_trabajo, pestana)
    }

    fun gestion(
        activity: Activity,
        encabezado: IncludeEncabezadoBinding,
        barra: IncludeBarraInferiorBinding,
        @IdRes pestana: Int,
    ) {
        configurar(activity, barra, R.menu.nav_gestion, pestana)
        encabezado.botonAtras.isVisible = true
        encabezado.botonAtras.setOnClickListener {
            val navegacion = activity.application as? NavegacionBarra ?: return@setOnClickListener
            abrir(activity, navegacion.intentModoTrabajo(activity))
        }
    }

    private fun configurar(
        activity: Activity,
        barra: IncludeBarraInferiorBinding,
        @MenuRes menu: Int,
        @IdRes pestana: Int,
    ) {
        val vista = barra.root
        vista.menu.clear()
        vista.inflateMenu(menu)
        vista.selectedItemId = pestana
        vista.setOnItemReselectedListener { }
        vista.setOnItemSelectedListener { item ->
            if (item.itemId == pestana) return@setOnItemSelectedListener true
            val intent = (activity.application as? NavegacionBarra)?.intentPestana(activity, item.itemId)
            if (intent == null) {
                ToastConIcono.feliz(activity, R.string.proximamente)
            } else {
                if (menu == R.menu.nav_gestion) intent.putExtra(EXTRA_MODO_GESTION, true)
                abrir(activity, intent)
            }
            false
        }
    }

    private fun abrir(activity: Activity, intent: Intent) {
        activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
        activity.finish()
    }
}
