package com.example.hotdog.feature.cocina

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.cocina.databinding.ActivityCocinaBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class CocinaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCocinaBinding

    private val viewModel: CocinaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCocinaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.cocina_titulo)
        BarraInferior.trabajo(this, binding.barraInferior, DesignR.id.pestana_cocina)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: CocinaEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.hayNegocio) R.string.cocina_en_construccion else R.string.cocina_sin_negocio
        )
    }
}
