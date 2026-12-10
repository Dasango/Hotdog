package com.example.hotdog

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        aplicarInsets()
    }

    private fun aplicarInsets() {
        val toolbar = findViewById<View>(R.id.toolbar)
        val toolbarIzquierda = toolbar.paddingLeft
        val toolbarDerecha = toolbar.paddingRight
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            toolbar.updatePadding(
                left = toolbarIzquierda + barras.left,
                top = barras.top,
                right = toolbarDerecha + barras.right,
            )
            insets
        }
    }
}