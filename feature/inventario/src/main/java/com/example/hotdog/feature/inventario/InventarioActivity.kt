package com.example.hotdog.feature.inventario

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.inventario.databinding.ActivityInventarioBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class InventarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventarioBinding

    private val viewModel: InventarioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.inventario_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_inventario)
        binding.botonItem.setOnClickListener { FormularioItemStockTarjeta(this).show() }
        binding.botonCompra.setOnClickListener { FormularioCompraTarjeta(this).show() }
        binding.botonAjuste.setOnClickListener { FormularioAjusteTarjeta(this).show() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: InventarioEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.hayNegocio) R.string.inventario_en_construccion else R.string.inventario_sin_negocio
        )
    }
}
