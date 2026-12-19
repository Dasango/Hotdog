package com.example.hotdog.feature.productos

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.productos.databinding.ActivityProductosBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class ProductosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductosBinding

    private val viewModel: ProductosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.productos_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_productos)
        binding.botonProducto.setOnClickListener { FormularioProductoTarjeta(this).show() }
        binding.botonCategoria.setOnClickListener { FormularioCategoriaTarjeta(this).show() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: ProductosEstado) {
        binding.vistaVacia.textoVacio.setText(
            if (estado.acceso == AccesoProductos.LISTO) {
                R.string.productos_en_construccion
            } else {
                R.string.productos_sin_negocio
            },
        )
    }
}
