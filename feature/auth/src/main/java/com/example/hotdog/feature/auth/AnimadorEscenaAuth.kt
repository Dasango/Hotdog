package com.example.hotdog.feature.auth

import android.app.Activity
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.view.inputmethod.InputMethodManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding

class AnimadorEscenaAuth(private val binding: ActivityLoginBinding) {

    private val bienvenida get() = binding.bienvenida.root
    private val tarjeta get() = binding.tarjeta.root

    fun ajustarInsets() {
        val contenidoTarjeta = binding.tarjeta.contenidoTarjeta
        val margenTarjeta = contenidoTarjeta.paddingBottom
        val margenBienvenida = bienvenida.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.raiz) { vista, insets ->
            val zona = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime(),
            )
            vista.updatePadding(left = zona.left, top = zona.top, right = zona.right)
            contenidoTarjeta.updatePadding(bottom = margenTarjeta + zona.bottom)
            bienvenida.updatePadding(bottom = margenBienvenida + zona.bottom)
            insets
        }
    }

    fun abrir(animar: Boolean, desdeArrastre: Boolean = false) {
        val desplazamientoInicial = if (desdeArrastre) tarjeta.translationY else tarjeta.height.toFloat()
        cancelarAnimaciones()
        binding.fondoCerrar.isVisible = true
        if (!animar) {
            bienvenida.alpha = 0f
            bienvenida.isInvisible = true
            tarjeta.translationY = 0f
            tarjeta.isVisible = true
            binding.textoSaludo.alpha = 1f
            binding.textoSaludo.translationY = 0f
            binding.imgHotdog.translationY = dp(DESPLAZAMIENTO_HOTDOG_DP)
            binding.imgHotdog.scaleX = ESCALA_GRANDE
            binding.imgHotdog.scaleY = ESCALA_GRANDE
            return
        }

        bienvenida.animate()
            .alpha(0f)
            .setStartDelay(0)
            .setDuration(DURACION / 3)
            .withEndAction { bienvenida.isInvisible = true }

        tarjeta.translationY = desplazamientoInicial
        tarjeta.isVisible = true
        tarjeta.animate()
            .translationY(0f)
            .setStartDelay(0)
            .setDuration(DURACION)
            .setInterpolator(PathInterpolator(0.05f, 0.7f, 0.1f, 1f))
            .withEndAction(null)

        if (!desdeArrastre) {
            binding.textoSaludo.translationY = -dp(24)
        }
        binding.textoSaludo.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(DURACION / 3)
            .setDuration(DURACION)

        binding.imgHotdog.animate()
            .translationY(dp(DESPLAZAMIENTO_HOTDOG_DP))
            .scaleX(ESCALA_GRANDE)
            .scaleY(ESCALA_GRANDE)
            .setStartDelay(0)
            .setDuration(DURACION)
            .setInterpolator(OvershootInterpolator(1.2f))
    }

    fun cerrar(activity: Activity) {
        cancelarAnimaciones()
        ocultarTeclado(activity)
        binding.fondoCerrar.isVisible = false
        tarjeta.animate()
            .translationY(tarjeta.height.toFloat())
            .setStartDelay(0)
            .setDuration(DURACION / 2)
            .withEndAction { tarjeta.isInvisible = true }

        binding.textoSaludo.animate()
            .alpha(0f)
            .setStartDelay(0)
            .setDuration(DURACION / 3)

        binding.imgHotdog.animate()
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(0)
            .setDuration(DURACION / 2)

        bienvenida.isVisible = true
        bienvenida.animate()
            .alpha(1f)
            .setStartDelay(DURACION / 4)
            .setDuration(DURACION / 2)
            .withEndAction(null)
    }

    fun iniciarArrastre(activity: Activity) {
        cancelarAnimaciones()
        ocultarTeclado(activity)
        binding.fondoCerrar.isVisible = true
        bienvenida.isVisible = true
        tarjeta.isVisible = true
        seguirArrastre(tarjeta.translationY)
    }

    fun prepararArrastreDesdeBienvenida() {
        if (tarjeta.isVisible && tarjeta.translationY == 0f) return
        tarjeta.translationY = tarjeta.height.toFloat()
    }

    fun seguirArrastre(desplazamiento: Float) {
        val alto = altoTarjeta()
        val y = desplazamiento.coerceIn(0f, alto)
        val avance = 1f - y / alto
        tarjeta.translationY = y
        bienvenida.alpha = 1f - avance
        binding.textoSaludo.alpha = avance
        binding.textoSaludo.translationY = -dp(24) * (1f - avance)
        binding.imgHotdog.translationY = dp(DESPLAZAMIENTO_HOTDOG_DP) * avance
        val escala = 1f + (ESCALA_GRANDE - 1f) * avance
        binding.imgHotdog.scaleX = escala
        binding.imgHotdog.scaleY = escala
    }

    fun ocultarTeclado(activity: Activity) {
        activity.getSystemService(InputMethodManager::class.java)
            ?.hideSoftInputFromWindow(binding.raiz.windowToken, 0)
        activity.currentFocus?.clearFocus()
    }

    val desplazamientoTarjeta: Float
        get() = tarjeta.translationY

    fun altoTarjeta(): Float = tarjeta.height.toFloat().coerceAtLeast(1f)

    private fun cancelarAnimaciones() {
        bienvenida.animate().cancel()
        tarjeta.animate().cancel()
        binding.textoSaludo.animate().cancel()
        binding.imgHotdog.animate().cancel()
    }

    private fun dp(valor: Int): Float = valor * binding.raiz.resources.displayMetrics.density

    private companion object {
        const val DURACION = 600L
        const val ESCALA_GRANDE = 1.25f
        const val DESPLAZAMIENTO_HOTDOG_DP = 40
    }
}
