package com.example.hotdog.feature.onboarding

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.equipo.InvitarCodigoTarjeta
import com.example.hotdog.feature.onboarding.databinding.ActivityOnboardingBinding
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val viewModel: OnboardingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.onboarding_titulo)
        binding.botonCrearNegocio.setOnClickListener { CrearNegocioTarjeta(this).show() }
        binding.botonUnirse.setOnClickListener { UnirseNegocioTarjeta(this).show() }
        binding.botonInvitar.setOnClickListener { InvitarCodigoTarjeta(this).show() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: OnboardingEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.hayNegocio) R.string.onboarding_en_construccion else R.string.onboarding_sin_negocio
        )
    }
}
