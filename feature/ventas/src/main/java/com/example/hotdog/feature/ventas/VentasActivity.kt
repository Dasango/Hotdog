package com.example.hotdog.feature.ventas

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.ventas.databinding.ActivityVentasBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class VentasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVentasBinding

    private val viewModel: VentasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVentasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.ventas_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_ventas)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: VentasEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.hayNegocio) R.string.ventas_en_construccion else R.string.ventas_sin_negocio
        )
    }
}
