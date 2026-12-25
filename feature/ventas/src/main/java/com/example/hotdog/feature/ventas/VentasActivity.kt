package com.example.hotdog.feature.ventas

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.feature.ventas.databinding.ActivityVentasBinding
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import com.example.hotdog.core.designsystem.R as DesignR

class VentasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVentasBinding
    private var actualizandoPestanas = false
    private var estadoActual = VentasEstado()

    private val viewModel: VentasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVentasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.ventas_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_ventas)
        configurarPestanas()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { mostrar(it) }
            }
        }
    }

    private fun configurarPestanas() {
        binding.pestanas.addTab(binding.pestanas.newTab().setText(R.string.ventas_pestana_historial))
        binding.pestanas.addTab(binding.pestanas.newTab().setText(R.string.ventas_pestana_reportes))
        binding.pestanas.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (actualizandoPestanas) return
                val pestana = if (tab.position == 0) VentasPestana.HISTORIAL else VentasPestana.REPORTES
                viewModel.seleccionarPestana(pestana)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit

            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
    }

    private fun mostrar(estado: VentasEstado) {
        estadoActual = estado
        val mostrarContenido = estado.mostrarContenido
        binding.pestanas.visibility = if (mostrarContenido) View.VISIBLE else View.GONE
        binding.progresoCarga.visibility = if (estado.cargando) View.VISIBLE else View.GONE
        binding.contenedorContenido.visibility = if (mostrarContenido) View.VISIBLE else View.GONE

        if (mostrarContenido) {
            mostrarEstadoPantalla(null, null)
            actualizandoPestanas = true
            val posicion = if (estado.pestana == VentasPestana.HISTORIAL) 0 else 1
            binding.pestanas.getTabAt(posicion)?.select()
            actualizandoPestanas = false
            binding.contenidoHistorial.visibility =
                if (estado.pestana == VentasPestana.HISTORIAL) View.VISIBLE else View.GONE
            binding.contenidoReportes.visibility =
                if (estado.pestana == VentasPestana.REPORTES) View.VISIBLE else View.GONE
            return
        }

        when (estado.acceso) {
            VentasAcceso.CARGANDO -> mostrarEstadoPantalla(null, null)
            VentasAcceso.SIN_NEGOCIO -> mostrarEstadoPantalla(
                R.string.ventas_sin_negocio,
                R.string.ventas_sin_negocio_detalle,
            )
            VentasAcceso.RESTRINGIDO -> mostrarEstadoPantalla(
                R.string.ventas_acceso_restringido,
                R.string.ventas_acceso_restringido_detalle,
            )
            VentasAcceso.PERMITIDO -> mostrarEstadoPantalla(
                R.string.ventas_error_carga,
                R.string.ventas_error_carga_detalle,
                color = R.color.ventas_error,
            )
        }
    }

    private fun mostrarEstadoPantalla(
        titulo: Int?,
        detalle: Int?,
        color: Int? = null,
    ) {
        val visible = titulo != null
        binding.estadoPantalla.visibility = if (visible) View.VISIBLE else View.GONE
        if (!visible) return
        binding.textoEstadoTitulo.setText(titulo!!)
        binding.textoEstadoDetalle.setText(detalle ?: R.string.ventas_sin_detalle)
        binding.textoEstadoTitulo.setTextColor(
            ContextCompat.getColor(this, color ?: android.R.color.black)
        )
    }
}
