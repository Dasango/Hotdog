package com.example.hotdog.feature.ventas

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.hotdog.core.compartir.Compartir
import com.example.hotdog.core.designsystem.BarraInferior
import com.example.hotdog.core.designsystem.PantallaConEncabezado
import com.example.hotdog.core.designsystem.ToastConIcono
import com.example.hotdog.feature.ventas.databinding.ActivityVentasBinding
import com.example.hotdog.feature.ventas.databinding.ItemResumenGrupoBinding
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import com.example.hotdog.core.designsystem.R as DesignR

class VentasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVentasBinding
    private lateinit var historialAdapter: HistorialAdapter
    private var actualizandoPestanas = false
    private var actualizandoFiltros = false
    private var actualizandoPeriodo = false
    private var estadoActual = VentasEstado()
    private var opcionesMetodos: List<OpcionFiltro> = emptyList()
    private var opcionesTrabajadores: List<OpcionFiltro> = emptyList()

    private val viewModel: VentasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVentasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        PantallaConEncabezado.aplicar(this, binding.raiz, binding.encabezado, R.string.ventas_titulo)
        BarraInferior.gestion(this, binding.encabezado, binding.barraInferior, DesignR.id.pestana_ventas)
        configurarPestanas()
        configurarFiltros()
        configurarReportes()
        historialAdapter = HistorialAdapter { fila ->
            viewModel.cargarDetalle(fila.orden.id) { detalle ->
                if (isFinishing || isDestroyed) return@cargarDetalle
                if (detalle == null) {
                    ToastConIcono.triste(this, R.string.ventas_detalle_error)
                } else {
                    DetallePedidoTarjeta(this, detalle).show()
                }
            }
        }
        binding.listaOrdenes.adapter = historialAdapter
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

    private fun configurarFiltros() {
        binding.botonFechaDesde.setOnClickListener { abrirSelectorFecha(esDesde = true) }
        binding.botonFechaHasta.setOnClickListener { abrirSelectorFecha(esDesde = false) }
        binding.botonLimpiarFiltros.setOnClickListener { viewModel.limpiarFiltros() }
        binding.selectorMetodo.setOnItemClickListener { _, _, position, _ ->
            if (actualizandoFiltros) return@setOnItemClickListener
            val id = if (position == 0) null else opcionesMetodos.getOrNull(position - 1)?.id
            viewModel.seleccionarMetodo(id)
        }
        binding.selectorTrabajador.setOnItemClickListener { _, _, position, _ ->
            if (actualizandoFiltros) return@setOnItemClickListener
            val id = if (position == 0) null else opcionesTrabajadores.getOrNull(position - 1)?.id
            viewModel.seleccionarTrabajador(id)
        }
    }

    private fun configurarReportes() {
        binding.selectorPeriodo.setOnItemClickListener { _, _, position, _ ->
            if (actualizandoPeriodo) return@setOnItemClickListener
            val preset = presetsPeriodo().getOrNull(position) ?: return@setOnItemClickListener
            viewModel.seleccionarPeriodo(preset)
        }
        binding.botonReporteDesde.setOnClickListener { abrirSelectorFechaReporte(esDesde = true) }
        binding.botonReporteHasta.setOnClickListener { abrirSelectorFechaReporte(esDesde = false) }
        binding.botonExportarCsv.setOnClickListener { exportarCsv() }
        binding.botonExportarImagen.setOnClickListener { exportarImagen() }
        binding.botonExportarPdf.setOnClickListener { exportarPdf() }
    }

    private fun exportarCsv() {
        val exportacion = ReporteExportacion.desde(estadoActual.reportes.reporte)
        lifecycleScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    Compartir.csv(
                        this@VentasActivity,
                        exportacion.nombreArchivo,
                        exportacion.filasCsv,
                    )
                }
                Compartir.abrirMenuCompartir(
                    this@VentasActivity,
                    uri,
                    Compartir.TIPO_CSV,
                    getString(R.string.ventas_exportar_csv_chooser),
                )
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                ToastConIcono.triste(this@VentasActivity, R.string.ventas_exportar_error)
            }
        }
    }

    private fun exportarPdf() {
        val exportacion = ReporteExportacion.desde(estadoActual.reportes.reporte)
        lifecycleScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    Compartir.pdf(
                        this@VentasActivity,
                        exportacion.nombreArchivo,
                        exportacion.titulo,
                        exportacion.lineasPdf,
                    )
                }
                Compartir.abrirMenuCompartir(
                    this@VentasActivity,
                    uri,
                    Compartir.TIPO_PDF,
                    getString(R.string.ventas_exportar_pdf_chooser),
                )
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                ToastConIcono.triste(this@VentasActivity, R.string.ventas_exportar_error)
            }
        }
    }

    private fun presetsPeriodo(): List<PeriodoPreset> = listOf(
        PeriodoPreset.HOY,
        PeriodoPreset.SIETE_DIAS,
        PeriodoPreset.MES,
        PeriodoPreset.TODO,
        PeriodoPreset.PERSONALIZADO,
    )

    private fun etiquetaPreset(preset: PeriodoPreset): String = getString(
        when (preset) {
            PeriodoPreset.HOY -> R.string.ventas_reporte_preset_hoy
            PeriodoPreset.SIETE_DIAS -> R.string.ventas_reporte_preset_siete
            PeriodoPreset.MES -> R.string.ventas_reporte_preset_mes
            PeriodoPreset.TODO -> R.string.ventas_reporte_preset_todo
            PeriodoPreset.PERSONALIZADO -> R.string.ventas_reporte_preset_personalizado
        }
    )

    private fun exportarImagen() {
        val exportacion = ReporteExportacion.desde(estadoActual.reportes.reporte)
        lifecycleScope.launch {
            var bitmap: Bitmap? = null
            try {
                bitmap = ReporteImagen.renderizar(this@VentasActivity, exportacion)
                val imagen = bitmap
                val uri = withContext(Dispatchers.IO) {
                    Compartir.imagen(
                        this@VentasActivity,
                        exportacion.nombreArchivo,
                        imagen,
                    )
                }
                Compartir.abrirMenuCompartir(
                    this@VentasActivity,
                    uri,
                    Compartir.TIPO_PNG,
                    getString(R.string.ventas_exportar_imagen_chooser),
                )
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                ToastConIcono.triste(this@VentasActivity, R.string.ventas_exportar_error)
            } finally {
                bitmap?.recycle()
            }
        }
    }

    private fun abrirSelectorFechaReporte(esDesde: Boolean) {
        val seleccion = estadoActual.reportes.seleccion
        val reporte = estadoActual.reportes.reporte
        val actual = if (esDesde) {
            seleccion.desdePersonalizado ?: reporte.desde
        } else {
            seleccion.hastaPersonalizado ?: reporte.hasta
        }
        val base = if (actual > 0L) actual else FechasVentas.ahora()
        val calendario = Calendar.getInstance().apply { timeInMillis = base }
        DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val fecha = Calendar.getInstance().apply {
                    set(Calendar.YEAR, anio)
                    set(Calendar.MONTH, mes)
                    set(Calendar.DAY_OF_MONTH, dia)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (esDesde) {
                    viewModel.seleccionarReporteDesde(fecha)
                } else {
                    viewModel.seleccionarReporteHasta(fecha)
                }
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    private fun abrirSelectorFecha(esDesde: Boolean) {
        val actual = if (esDesde) {
            estadoActual.historial.filtro.desde
        } else {
            estadoActual.historial.filtro.hasta
        }
        val calendario = Calendar.getInstance().apply { timeInMillis = actual ?: FechasVentas.ahora() }
        val dialogo = DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                val seleccion = Calendar.getInstance().apply {
                    set(Calendar.YEAR, anio)
                    set(Calendar.MONTH, mes)
                    set(Calendar.DAY_OF_MONTH, dia)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (esDesde) viewModel.filtrarDesde(seleccion) else viewModel.filtrarHasta(seleccion)
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH),
        )
        if (actual != null) {
            dialogo.setButton(DialogInterface.BUTTON_NEUTRAL, getString(R.string.ventas_quitar_fecha)) { _, _ ->
                if (esDesde) viewModel.quitarFechaDesde() else viewModel.quitarFechaHasta()
            }
        }
        dialogo.show()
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
            mostrarHistorial(estado)
            mostrarReportes(estado)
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

    private fun mostrarHistorial(estado: VentasEstado) {
        val historial = estado.historial
        mostrarFiltros(historial)
        binding.botonFechaDesde.text = historial.filtro.desde?.let {
            getString(R.string.ventas_filtro_desde_fecha, FechasVentas.fechaCorta(it))
        } ?: getString(R.string.ventas_filtro_desde_todas)
        binding.botonFechaHasta.text = historial.filtro.hasta?.let {
            getString(R.string.ventas_filtro_hasta_fecha, FechasVentas.fechaCorta(it))
        } ?: getString(R.string.ventas_filtro_hasta_todas)

        mostrarGrupos(
            binding.bloqueFiados,
            binding.listaFiados,
            historial.fiadosPendientes.map {
                FilaResumen(it.clienteNombre, it.totalCentavos, it.cantidadPagos)
            },
        )
        mostrarGrupos(
            binding.bloqueRegalos,
            binding.listaRegalos,
            historial.regalos.map {
                FilaResumen(it.clienteNombre, it.totalCentavos, it.cantidadPagos)
            },
        )

        historialAdapter.submitList(historial.ordenes)
        val vacia = historial.ordenes.isEmpty()
        binding.listaOrdenes.visibility = if (vacia) View.GONE else View.VISIBLE
        binding.vistaVaciaHistorial.root.visibility = if (vacia) View.VISIBLE else View.GONE
        if (vacia) {
            binding.vistaVaciaHistorial.textoVacio.setText(
                if (historial.hayOrdenes) {
                    R.string.ventas_historial_filtrado_vacio
                } else {
                    R.string.ventas_historial_vacio
                },
            )
        }
    }

    private fun mostrarFiltros(historial: VentasHistorialEstado) {
        actualizandoFiltros = true
        opcionesMetodos = historial.metodosPago
        opcionesTrabajadores = historial.trabajadores

        val etiquetasMetodos = listOf(getString(R.string.ventas_filtro_todos_metodos)) +
            opcionesMetodos.map { it.nombre }
        binding.selectorMetodo.setAdapter(
            ArrayAdapter(this, R.layout.item_desplegable, etiquetasMetodos)
        )
        val indiceMetodo = opcionesMetodos.indexOfFirst { it.id == historial.filtro.metodoPagoId }
        binding.selectorMetodo.setText(
            etiquetasMetodos[if (indiceMetodo >= 0) indiceMetodo + 1 else 0],
            false,
        )

        val etiquetasTrabajadores = listOf(getString(R.string.ventas_filtro_todos_trabajadores)) +
            opcionesTrabajadores.map { it.nombre }
        binding.selectorTrabajador.setAdapter(
            ArrayAdapter(this, R.layout.item_desplegable, etiquetasTrabajadores)
        )
        val indiceTrabajador = opcionesTrabajadores.indexOfFirst {
            it.id == historial.filtro.trabajadorId
        }
        binding.selectorTrabajador.setText(
            etiquetasTrabajadores[if (indiceTrabajador >= 0) indiceTrabajador + 1 else 0],
            false,
        )
        actualizandoFiltros = false
    }

    private fun mostrarGrupos(
        bloque: View,
        contenedor: LinearLayout,
        filas: List<FilaResumen>,
    ) {
        bloque.visibility = if (filas.isEmpty()) View.GONE else View.VISIBLE
        contenedor.removeAllViews()
        filas.forEach { fila ->
            val item = ItemResumenGrupoBinding.inflate(layoutInflater, contenedor, false)
            item.textoNombreGrupo.text = if (fila.cantidad > 1) {
                getString(R.string.ventas_grupo_cantidad, fila.nombre, fila.cantidad)
            } else {
                fila.nombre
            }
            item.textoMontoGrupo.text = FormatoVentas.moneda(fila.totalCentavos)
            contenedor.addView(item.root)
        }
    }

    private fun mostrarReportes(estado: VentasEstado) {
        val reportes = estado.reportes
        val seleccion = reportes.seleccion
        val reporte = reportes.reporte

        actualizandoPeriodo = true
        val presets = presetsPeriodo()
        val etiquetas = presets.map { etiquetaPreset(it) }
        binding.selectorPeriodo.setAdapter(
            ArrayAdapter(this, R.layout.item_desplegable, etiquetas)
        )
        val indice = presets.indexOf(seleccion.preset).coerceAtLeast(0)
        binding.selectorPeriodo.setText(etiquetas[indice], false)
        actualizandoPeriodo = false

        val personalizado = seleccion.preset == PeriodoPreset.PERSONALIZADO
        binding.filaFechasReporte.visibility = if (personalizado) View.VISIBLE else View.GONE
        binding.textoReporteRango.text = getString(
            R.string.ventas_reporte_rango,
            reporte.etiquetaPeriodo,
        )
        if (personalizado) {
            val desde = seleccion.desdePersonalizado ?: reporte.desde
            val hasta = seleccion.hastaPersonalizado ?: reporte.hasta
            binding.botonReporteDesde.text = getString(
                R.string.ventas_reporte_desde,
                FechasVentas.fechaCorta(desde),
            )
            binding.botonReporteHasta.text = getString(
                R.string.ventas_reporte_hasta,
                FechasVentas.fechaCorta(hasta),
            )
        }

        binding.textoReporteVentasNetas.text = getString(
            R.string.ventas_reporte_ventas_netas,
            FormatoVentas.moneda(reporte.ventasNetasCentavos),
        )
        binding.textoReporteVentasBrutas.text = getString(
            R.string.ventas_reporte_ventas_brutas,
            FormatoVentas.moneda(reporte.ventasBrutasCentavos),
        )
        binding.textoReporteRegalos.text = getString(
            R.string.ventas_reporte_regalos,
            FormatoVentas.moneda(reporte.regalosCentavos),
        )
        binding.textoReporteDevoluciones.text = getString(
            R.string.ventas_reporte_devoluciones,
            FormatoVentas.moneda(reporte.devolucionesCentavos),
        )
        binding.textoReporteCompras.text = getString(
            R.string.ventas_reporte_compras,
            FormatoVentas.moneda(reporte.comprasCentavos),
        )
        binding.textoReporteGanancia.text = getString(
            R.string.ventas_reporte_ganancia,
            FormatoVentas.moneda(reporte.gananciaCentavos),
        )
        binding.graficoDia.setPuntos(reporte.porDia)
        binding.graficoMes.setPuntos(reporte.porMes)
        binding.vistaVaciaReportes.root.visibility =
            if (reporte.sinDatos) View.VISIBLE else View.GONE
        binding.vistaVaciaReportes.textoVacio.setText(R.string.ventas_reportes_vacio)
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

    private data class FilaResumen(
        val nombre: String,
        val totalCentavos: Long,
        val cantidad: Int,
    )
}
