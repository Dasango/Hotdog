package com.example.hotdog.feature.caja

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.feature.caja.databinding.ActivityMenuBinding
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding
    private var busquedaVisible = true
    private var alturaTarjetaBusqueda = 0
    private var animacionBusqueda: ValueAnimator? = null
    private var generacionBusqueda = 0
    private val viewModel: MenuViewModel by viewModels()

    private val adaptadorProductos = ProductoMenuAdapter(
        alAgregar = { viewModel.agregar(it) },
        alQuitar = { viewModel.restar(it) },
    )
    private val adaptadorCategorias = CategoriaMenuAdapter { viewModel.alternarCategoria(it.categoria.id) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.caja_menu_titulo)
        BarraInferior.trabajo(this, binding.barraInferior, DesignR.id.pestana_menu)

        binding.listaProductos.adapter = adaptadorProductos
        binding.listaCategorias.adapter = adaptadorCategorias
        binding.listaCategorias.layoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        binding.buscador.inputBusqueda.setHint(R.string.caja_buscar)
        binding.buscador.root.post { alturaTarjetaBusqueda = binding.buscador.root.height }
        binding.zonaScroll.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
            val dy = scrollY - oldScrollY
            if (dy > 4 && busquedaVisible) mostrarBusqueda(false)
            else if (dy < -4 && !busquedaVisible) mostrarBusqueda(true)
        }

        binding.buscador.inputBusqueda.doAfterTextChanged { viewModel.buscar(it?.toString().orEmpty()) }
        binding.buscador.campoBusqueda.setOnClickListener { abrirTeclado() }
        binding.buscador.botonLupa.setOnClickListener { abrirTeclado() }
        binding.burbujaCarrito.root.setOnClickListener { ToastConIcono.feliz(this, DesignR.string.proximamente) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun abrirTeclado() {
        binding.buscador.inputBusqueda.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.buscador.inputBusqueda, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun mostrarBusqueda(mostrar: Boolean) {
        busquedaVisible = mostrar
        val tarjeta = binding.buscador.root
        val altoCompleto = alturaTarjetaBusqueda.takeIf { it > 0 } ?: tarjeta.height
        if (altoCompleto <= 0) return
        val desde = if (tarjeta.isVisible) tarjeta.height else 0
        val hasta = if (mostrar) altoCompleto else 0
        if (desde == hasta) return
        val generacion = ++generacionBusqueda
        animacionBusqueda?.cancel()
        if (mostrar) {
            tarjeta.visibility = View.VISIBLE
            binding.buscador.campoBusqueda.visibility = View.VISIBLE
        }
        animacionBusqueda = ValueAnimator.ofInt(desde, hasta).apply {
            duration = 180
            addUpdateListener {
                tarjeta.layoutParams.height = it.animatedValue as Int
                tarjeta.requestLayout()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (generacion != generacionBusqueda) return
                    if (mostrar) {
                        tarjeta.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                    } else {
                        tarjeta.visibility = View.GONE
                        binding.buscador.campoBusqueda.visibility = View.GONE
                    }
                    tarjeta.requestLayout()
                }
            })
            start()
        }
    }

    private fun mostrar(estado: MenuEstado) {
        adaptadorProductos.submitList(estado.productos.map { ProductoMenuUi(it, estado.cantidades[it.id] ?: 0) })
        adaptadorCategorias.submitList(estado.categorias)

        val sinContenido = estado.productos.isEmpty()
        binding.listaProductos.isVisible = !sinContenido
        binding.vistaVacia.root.isVisible = sinContenido
        binding.vistaVacia.textoVacio.setText(
            when {
                !estado.hayNegocio -> R.string.caja_sin_negocio
                estado.busqueda.isNotBlank() -> R.string.caja_sin_resultados
                else -> R.string.caja_sin_productos
            }
        )

        binding.burbujaCarrito.root.isVisible = estado.cantidad > 0
        binding.burbujaCarrito.textoInsignia.text = estado.cantidad.toString()
    }
}
