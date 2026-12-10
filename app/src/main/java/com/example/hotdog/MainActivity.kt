package com.example.hotdog

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.hotdog.feature.auth.AuthNavegacion
import com.example.hotdog.feature.auth.LoginFragment
import com.example.hotdog.feature.auth.RegistroFragment

class MainActivity : AppCompatActivity(), AuthNavegacion {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        aplicarInsets()
        val haySesion = (application as HotdogApplication).container.session.haySesion
        mostrarAuth(!haySesion)
        if (!haySesion && savedInstanceState == null) {
            mostrarFragmentoAuth(LoginFragment())
        }
    }

    override fun alIniciarSesion() {
        supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.findFragmentById(R.id.contenedorAuth)?.let { fragmento ->
            supportFragmentManager.beginTransaction()
                .remove(fragmento)
                .commit()
        }
        mostrarAuth(false)
    }

    override fun abrirRegistro() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorAuth, RegistroFragment())
            .addToBackStack(null)
            .commit()
    }

    override fun volverALogin() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            mostrarFragmentoAuth(LoginFragment())
        }
    }

    private fun mostrarFragmentoAuth(fragmento: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorAuth, fragmento)
            .commit()
    }

    private fun mostrarAuth(visible: Boolean) {
        findViewById<View>(R.id.contenedorAuth).isVisible = visible
        findViewById<View>(R.id.toolbar).isVisible = !visible
        findViewById<View>(R.id.fragmentContainer).isVisible = !visible
        findViewById<View>(R.id.bottomNav).isVisible = !visible
    }

    private fun aplicarInsets() {
        val toolbar = findViewById<View>(R.id.toolbar)
        val toolbarIzquierda = toolbar.paddingLeft
        val toolbarDerecha = toolbar.paddingRight
        val contenedorAuth = findViewById<View>(R.id.contenedorAuth)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            toolbar.updatePadding(
                left = toolbarIzquierda + barras.left,
                top = barras.top,
                right = toolbarDerecha + barras.right,
            )
            contenedorAuth.updatePadding(
                left = barras.left,
                top = barras.top,
                right = barras.right,
                bottom = barras.bottom,
            )
            insets
        }
    }
}
