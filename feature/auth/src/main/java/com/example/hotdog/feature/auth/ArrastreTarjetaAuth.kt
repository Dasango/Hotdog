package com.example.hotdog.feature.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding
import kotlin.math.abs

class ArrastreTarjetaAuth(
    private val activity: Activity,
    private val binding: ActivityLoginBinding,
    private val animador: AnimadorEscenaAuth,
    private val estaAbierto: () -> Boolean,
    private val puedeAbrir: () -> Boolean,
    private val alEmpezarApertura: () -> Unit,
    private val alCerrar: () -> Unit,
) {

    private val umbralToque = ViewConfiguration.get(activity).scaledTouchSlop
    private val velocidadMinima = VELOCIDAD_MINIMA_DP * activity.resources.displayMetrics.density
    private var velocidad: VelocityTracker? = null
    private var inicioY = 0f
    private var inicioDesplazamiento = 0f
    private var arrastrando = false
    private var empezoAbierto = false

    fun configurar() {
        configurarZona(binding.tarjeta.root, soloDesdeCerrada = false)
        configurarZona(binding.bienvenida.root, soloDesdeCerrada = true)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun configurarZona(vista: View, soloDesdeCerrada: Boolean) {
        vista.setOnTouchListener { v, evento -> manejar(v, evento, soloDesdeCerrada) }
    }

    private fun manejar(vista: View, evento: MotionEvent, soloDesdeCerrada: Boolean): Boolean {
        when (evento.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                inicioY = evento.rawY
                arrastrando = false
                empezoAbierto = estaAbierto()
                if (soloDesdeCerrada && empezoAbierto) return false
                if (!empezoAbierto && !puedeAbrir()) return false
                if (!soloDesdeCerrada && !empezoAbierto) return false
                velocidad?.recycle()
                velocidad = VelocityTracker.obtain()
                velocidad?.addMovement(evento)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val rastreador = velocidad ?: return false
                rastreador.addMovement(evento)
                val dy = evento.rawY - inicioY
                if (!arrastrando && abs(dy) > umbralToque && (!soloDesdeCerrada || dy < 0f)) {
                    arrastrando = true
                    vista.parent?.requestDisallowInterceptTouchEvent(true)
                    if (!empezoAbierto) {
                        animador.prepararArrastreDesdeBienvenida()
                        alEmpezarApertura()
                    }
                    inicioDesplazamiento = animador.desplazamientoTarjeta
                    inicioY = evento.rawY
                    animador.iniciarArrastre(activity)
                }
                if (arrastrando) {
                    animador.seguirArrastre(inicioDesplazamiento + evento.rawY - inicioY)
                }
                return arrastrando || !soloDesdeCerrada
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

    private fun terminar(vy: Float, cancelado: Boolean) {
        val alto = animador.altoTarjeta()
        val avance = 1f - animador.desplazamientoTarjeta / alto
        val abrir = when {
            cancelado -> empezoAbierto
            vy > velocidadMinima -> false
            vy < -velocidadMinima -> true
            empezoAbierto -> avance > 1f - UMBRAL
            else -> avance > UMBRAL
        }
        if (abrir) {
            animador.abrir(animar = true, desdeArrastre = true)
        } else {
            alCerrar()
        }
    }

    private companion object {
        const val UMBRAL = 0.3f
        const val VELOCIDAD_MINIMA_DP = 600f
    }
}
