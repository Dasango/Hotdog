package com.example.hotdog.feature.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.hotdog.feature.auth.databinding.ActivityRegistroBinding

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private val viewModel: RegistroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.raiz.aplicarInsetsDelSistema()

        binding.botonRegistrar.setOnClickListener {
            viewModel.registrar(
                binding.inputNombre.text.toString(),
                binding.inputPassword.text.toString(),
                binding.inputConfirmar.text.toString(),
            )
        }
        binding.botonVolverLogin.setOnClickListener { finish() }

        viewModel.estado.observe(this) { estado -> mostrar(estado) }
    }

    private fun mostrar(estado: RegistroEstado) {
        binding.cargando.isVisible = estado.cargando
        binding.botonRegistrar.isEnabled = !estado.cargando
        binding.campoNombre.error = estado.errorNombre?.let { getString(it) }
        binding.campoPassword.error = estado.errorPassword?.let { getString(it) }
        binding.campoConfirmar.error = estado.errorConfirmar?.let { getString(it) }
        if (estado.listo) {
            abrirQueHacer()
        }
    }

    private fun abrirQueHacer() {
        val intent = (application as AuthNavegacion).intentQueHacer(this)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}