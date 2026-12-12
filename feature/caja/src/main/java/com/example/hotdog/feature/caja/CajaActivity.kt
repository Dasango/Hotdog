package com.example.hotdog.feature.caja

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.caja.databinding.ActivityCajaBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class CajaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCajaBinding

    private val viewModel: CajaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCajaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.caja_titulo)
        BarraInferior.trabajo(this, binding.barraInferior, DesignR.id.pestana_caja)
        binding.botonDetalle.setOnClickListener { DetallePedidoTarjeta(this).show() }
        binding.botonCalculadora.setOnClickListener { CalculadoraTarjeta(this).show() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: CajaEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.hayNegocio) R.string.caja_en_construccion else R.string.caja_sin_negocio
        )
    }
}
