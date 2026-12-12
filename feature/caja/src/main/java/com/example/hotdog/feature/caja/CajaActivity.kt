package com.example.hotdog.feature.caja

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.feature.caja.databinding.ActivityCajaBinding
import com.example.hotdog.feature.caja.databinding.SheetCarritoBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class CajaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCajaBinding
    private val viewModel: CajaViewModel by viewModels()

    private val adaptadorProductos = ProductoMenuAdapter { viewModel.agregar(it) }
    private val adaptadorCategorias = CategoriaMenuAdapter(
        alTocarCabecera = { viewModel.alternarCategoria(it) },
        alTocarProducto = { viewModel.agregar(it) },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCajaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.listaProductos.adapter = adaptadorProductos
        binding.listaCategorias.adapter = adaptadorCategorias
        binding.imagenUltimoProducto.setImageResource(DesignR.drawable.ic_hotdog_art)

        binding.interruptorCategorias.setOnCheckedChangeListener { _, activo ->
            viewModel.cambiarModo(activo)
        }
        binding.inputBusqueda.doAfterTextChanged { viewModel.buscar(it?.toString().orEmpty()) }
        binding.burbujaCarrito.setOnClickListener { abrirCarrito() }
        binding.navegacionInferior.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.nav_caja_menu) {
                true
            } else {
                ToastConIcono.feliz(this, R.string.caja_proximamente)
                false
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: CajaEstado) {
        if (binding.interruptorCategorias.isChecked != estado.modoCategorias) {
            binding.interruptorCategorias.isChecked = estado.modoCategorias
        }
        adaptadorProductos.submitList(estado.productos)
        adaptadorCategorias.submitList(estado.categorias)

        val sinContenido = if (estado.modoCategorias) estado.categorias.isEmpty() else estado.productos.isEmpty()
        binding.listaProductos.isVisible = !estado.modoCategorias
        binding.listaCategorias.isVisible = estado.modoCategorias
        binding.vistaVacia.isVisible = sinContenido
        binding.textoVacio.setText(
            when {
                !estado.hayNegocio -> R.string.caja_sin_negocio
                estado.busqueda.isNotBlank() -> R.string.caja_sin_resultados
                else -> R.string.caja_sin_productos
            }
        )

        binding.burbujaCarrito.isVisible = estado.cantidad > 0
        binding.textoCantidadCarrito.text = estado.cantidad.toString()
    }

    private fun abrirCarrito() {
        val estado = viewModel.estado.value
        val dialogo = BottomSheetDialog(this)
        val hoja = SheetCarritoBinding.inflate(layoutInflater)
        val adaptador = CarritoLineaAdapter()
        hoja.listaCarrito.adapter = adaptador
        adaptador.submitList(estado.lineas)
        hoja.textoTotalCarrito.text = FormatoDinero.centavos(estado.totalCentavos)
        hoja.botonContinuar.setOnClickListener {
            ToastConIcono.feliz(this, R.string.caja_pedido_listo)
            dialogo.dismiss()
        }
        dialogo.setContentView(hoja.root)
        dialogo.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialogo.show()
    }
}
