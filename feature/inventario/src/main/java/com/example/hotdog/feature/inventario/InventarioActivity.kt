package com.example.hotdog.feature.inventario

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.core.model.ItemStock
import com.example.hotdog.feature.inventario.databinding.ActivityInventarioBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class InventarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventarioBinding
    private val viewModel: InventarioViewModel by viewModels()
    private var estadoActual = InventarioEstado()

    private val adaptadorItems = ItemStockAdapter(
        alEditar = { abrirFormularioItem(it.item) },
        alComprar = { abrirFormularioCompra(it.item) },
        alAjustar = { abrirFormularioAjuste(it.item) },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventarioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.inventario_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_inventario)
        binding.rvItems.layoutManager = LinearLayoutManager(this)
        binding.rvItems.adapter = adaptadorItems
        binding.botonNuevoItem.setOnClickListener { abrirFormularioItem(null) }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun mostrar(estado: InventarioEstado) {
        estadoActual = estado
        when {
            estado.cargando -> mostrarCargando()
            estado.sinNegocio -> mostrarEstado(
                mensaje = R.string.inventario_sin_negocio_detalle,
                boton = R.string.inventario_volver,
            ) { finish() }
            estado.accesoDenegado -> mostrarEstado(
                mensaje = R.string.inventario_acceso_denegado_detalle,
                boton = R.string.inventario_volver,
            ) { finish() }
            estado.items.isEmpty() -> mostrarEstado(
                mensaje = R.string.inventario_vacio,
                boton = R.string.inventario_registrar_primer_insumo,
            ) { abrirFormularioItem(null) }
            else -> mostrarGestion(estado)
        }
    }

    private fun mostrarCargando() {
        binding.progreso.isVisible = true
        binding.contenidoGestion.isVisible = false
        binding.scrollEstado.isVisible = false
    }

    private fun mostrarEstado(mensaje: Int, boton: Int, accion: () -> Unit) {
        binding.progreso.isVisible = false
        binding.contenidoGestion.isVisible = false
        binding.scrollEstado.isVisible = true
        binding.vistaVaciaEstado.textoVacio.setText(mensaje)
        binding.botonEstado.setText(boton)
        binding.botonEstado.setOnClickListener { accion() }
    }

    private fun mostrarGestion(estado: InventarioEstado) {
        binding.progreso.isVisible = false
        binding.scrollEstado.isVisible = false
        binding.contenidoGestion.isVisible = true
        adaptadorItems.submitList(estado.items)
    }

    private fun abrirFormularioItem(item: ItemStock?) {
        if (!estadoActual.puedeGestionar) return
        if (!estadoActual.productosCargados) {
            ToastConIcono.triste(this, R.string.inventario_productos_cargando)
            return
        }
        FormularioItemStockTarjeta(
            context = this,
            item = item,
            productos = estadoActual.productos,
            alGuardar = viewModel::guardarItem,
            alCargarProductos = viewModel::cargarProductosAsociados,
        ).show()
    }

    private fun abrirFormularioCompra(item: ItemStock) {
        if (!estadoActual.puedeGestionar) return
        FormularioCompraTarjeta(
            context = this,
            item = item,
            alGuardar = viewModel::registrarCompra,
        ).show()
    }

    private fun abrirFormularioAjuste(item: ItemStock) {
        if (!estadoActual.puedeGestionar) return
        FormularioAjusteTarjeta(
            context = this,
            item = item,
            alGuardar = viewModel::ajustarCantidad,
        ).show()
    }
}
