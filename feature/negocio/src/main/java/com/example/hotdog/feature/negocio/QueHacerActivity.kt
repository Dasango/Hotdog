package com.example.hotdog.feature.negocio

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.hotdog.feature.negocio.databinding.ActivityQueHacerBinding

class QueHacerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQueHacerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQueHacerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aplicarInsets()
    }

    private fun aplicarInsets() {
        val izquierda = binding.raiz.paddingLeft
        val arriba = binding.raiz.paddingTop
        val derecha = binding.raiz.paddingRight
        val abajo = binding.raiz.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.raiz) { vista, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            vista.updatePadding(
                left = izquierda + barras.left,
                top = arriba + barras.top,
                right = derecha + barras.right,
                bottom = abajo + barras.bottom,
            )
            insets
        }
    }
}