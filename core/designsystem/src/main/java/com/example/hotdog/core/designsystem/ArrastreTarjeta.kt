package com.example.hotdog.core.designsystem

import android.annotation.SuppressLint
import android.app.Activity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import kotlin.math.abs

class ArrastreTarjeta(
    private val activity: Activity,
    private val tarjeta: View,
    private val asa: View? = null,
    private val fondo: View? = null,
    private val zonaApertura: View? = null,
    private val puedeAbrir: () -> Boolean = { true },
    private val alEmpezarApertura: () -> Unit = {},
    private val alProgreso: (Float) -> Unit = {},
    private val alAbrir: () -> Unit,
    private val alCerrar: () -> Unit,
) {

    var estaAbierta = false
        private set

    private val umbralToque = ViewConfiguration.get(activity).scaledTouchSlop
    private val velocidadMinima = VELOCIDAD_MINIMA_DP * activity.resources.displayMetrics.density
    private var velocidad: VelocityTracker? = null
    private var inicioY = 0f
    private var inicioDesplazamiento = 0f
    private var arrastrando = false
    private var empezoAbierta = false

    init {
        configurarZona(tarjeta, desdeCerrada = false)
        asa?.let { configurarZona(it, desdeCerrada = false) }
        zonaApertura?.let { configurarZona(it, desdeCerrada = true) }
        fondo?.setOnClickListener { alCerrar() }
    }

    fun marcarAbierta() {
        estaAbierta = true
        fondo?.isVisible = true
    }

    fun marcarCerrada() {
        estaAbierta = false
        fondo?.isVisible = false
        ocultarTeclado()
    }

    fun ocultarTeclado() {
        activity.getSystemService(InputMethodManager::class.java)
            ?.hideSoftInputFromWindow(tarjeta.windowToken, 0)
        activity.currentFocus?.clearFocus()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun configurarZona(vista: View, desdeCerrada: Boolean) {
        vista.setOnTouchListener { v, evento -> manejar(v, evento, desdeCerrada) }
    }

    private fun manejar(vista: View, evento: MotionEvent, desdeCerrada: Boolean): Boolean {
        when (evento.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                inicioY = evento.rawY
                arrastrando = false
                empezoAbierta = estaAbierta
                if (desdeCerrada == empezoAbierta) return false
                if (!empezoAbierta && !puedeAbrir()) return false
                velocidad?.recycle()
                velocidad = VelocityTracker.obtain()
                velocidad?.addMovement(evento)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val rastreador = velocidad ?: return false
                rastreador.addMovement(evento)
                val dy = evento.rawY - inicioY
                if (!arrastrando && abs(dy) > umbralToque && (!desdeCerrada || dy < 0f)) {
                    arrastrando = true
                    vista.parent?.requestDisallowInterceptTouchEvent(true)
                    empezarArrastre()
                    inicioY = evento.rawY
                }
                if (arrastrando) {
                    mover(inicioDesplazamiento + evento.rawY - inicioY)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val rastreador = velocidad
                if (!arrastrando) {
                    rastreador?.recycle()
                    velocidad = null
                    return false
                }
                rastreador?.addMovement(evento)
                rastreador?.computeCurrentVelocity(1000)
                val vy = rastreador?.yVelocity ?: 0f
                rastreador?.recycle()
                velocidad = null
                arrastrando = false
                terminar(vy, evento.actionMasked == MotionEvent.ACTION_CANCEL)
                return true
            }
        }
        return false
    }

    private fun empezarArrastre() {
        tarjeta.animate().cancel()
        if (!empezoAbierta) {
            tarjeta.translationY = alto()
            alEmpezarApertura()
            marcarAbierta()
        }
        ocultarTeclado()
        fondo?.isVisible = true
        tarjeta.isVisible = true
        inicioDesplazamiento = tarjeta.translationY
        mover(inicioDesplazamiento)
    }

    private fun mover(desplazamiento: Float) {
        val alto = alto()
        val y = desplazamiento.coerceIn(0f, alto)
        tarjeta.translationY = y
        alProgreso(1f - y / alto)
    }

    private fun terminar(vy: Float, cancelado: Boolean) {
        val avance = 1f - tarjeta.translationY / alto()
        val abrir = when {
            cancelado -> empezoAbierta
            vy > velocidadMinima -> false
            vy < -velocidadMinima -> true
            empezoAbierta -> avance > 1f - UMBRAL
            else -> avance > UMBRAL
        }
        if (abrir) alAbrir() else alCerrar()
    }

    private fun alto(): Float = tarjeta.height.toFloat().coerceAtLeast(1f)

    private companion object {
        const val UMBRAL = 0.3f
        const val VELOCIDAD_MINIMA_DP = 600f
    }
}
