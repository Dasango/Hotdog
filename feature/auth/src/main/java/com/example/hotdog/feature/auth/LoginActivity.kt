package com.example.hotdog.feature.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.hotdog.feature.auth.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.raiz.aplicarInsetsDelSistema()

        binding.botonEntrar.setOnClickListener {
            viewModel.entrar(
                binding.inputNombre.text.toString(),
                binding.inputPassword.text.toString(),
            )
        }
        binding.botonCrearCuenta.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        viewModel.estado.observe(this) { estado -> mostrar(estado) }
    }

    private fun mostrar(estado: LoginEstado) {
        binding.cargando.isVisible = estado.cargando
        binding.botonEntrar.isEnabled = !estado.cargando
        binding.campoNombre.error = estado.errorNombre?.let { getString(it) }
        binding.campoPassword.error = estado.errorPassword?.let { getString(it) }
        if (estado.listo) {
            abrirSiguientePantalla(estado.tieneNegocios)
        }
    }

    private fun abrirSiguientePantalla(tieneNegocios: Boolean) {
        val navegacion = application as AuthNavegacion
        val intent = if (tieneNegocios) {
            navegacion.intentMenuPrincipal(this)
        } else {
            navegacion.intentQueHacer(this)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}