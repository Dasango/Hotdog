package com.example.hotdog.feature.inicio

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.feature.inicio.databinding.ActivityInicioBinding
import kotlinx.coroutines.launch

class InicioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInicioBinding

    private val viewModel: InicioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInicioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado -> estado.destino?.let { abrir(it) } }
            }
        }
    }

    private fun abrir(destino: String) {
        val navegacion = application as InicioNavegacion
        val intent = when (destino) {
            DestinoInicio.LOGIN -> navegacion.intentLogin(this)
            DestinoInicio.MENU -> navegacion.intentMenu(this)
            else -> navegacion.intentOnboarding(this)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
