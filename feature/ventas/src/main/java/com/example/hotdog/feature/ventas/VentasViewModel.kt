package com.example.hotdog.feature.ventas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hotdog.core.model.Cliente
import com.example.hotdog.core.model.Compra
import com.example.hotdog.core.model.Devolucion
import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.MetodoPago
import com.example.hotdog.core.model.Orden
import com.example.hotdog.core.model.Pago
import com.example.hotdog.core.model.Rol
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VentasViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as VentasDependencias
    private val pestanaSeleccionada = MutableStateFlow(VentasPestana.HISTORIAL)
    private val filtroHistorial = MutableStateFlow(FiltroHistorial())
    private val periodoSeleccion = MutableStateFlow(PeriodoSeleccion())

    private val usuariosCache = mutableMapOf<String, String?>()
    private val metodosCache = mutableMapOf<String, String?>()
    private val clientesCache = mutableMapOf<String, String?>()
    private var negocioConFiltros: String? = null

    fun seleccionarPestana(pestana: VentasPestana) {
        pestanaSeleccionada.value = pestana
    }

    fun filtrarDesde(millis: Long) {
        filtroHistorial.update { it.copy(desde = FechasVentas.inicioDia(millis)) }
    }

    fun filtrarHasta(millis: Long) {
        filtroHistorial.update { it.copy(hasta = FechasVentas.finDia(millis)) }
    }

    fun quitarFechaDesde() {
        filtroHistorial.update { it.copy(desde = null) }
    }

    fun quitarFechaHasta() {
        filtroHistorial.update { it.copy(hasta = null) }
    }

    fun seleccionarMetodo(metodoPagoId: String?) {
        filtroHistorial.update { it.copy(metodoPagoId = metodoPagoId) }
    }

    fun seleccionarTrabajador(trabajadorId: String?) {
        filtroHistorial.update { it.copy(trabajadorId = trabajadorId) }
    }

    fun limpiarFiltros() {
        filtroHistorial.value = FiltroHistorial()
    }

    fun seleccionarPeriodo(preset: PeriodoPreset) {
        periodoSeleccion.update { actual ->
            if (preset == PeriodoPreset.PERSONALIZADO &&
                (actual.desdePersonalizado == null || actual.hastaPersonalizado == null)
            ) {
                val ahora = FechasVentas.ahora()
                PeriodoSeleccion(
                    preset = preset,
                    desdePersonalizado = FechasVentas.inicioMes(ahora),
                    hastaPersonalizado = FechasVentas.finMes(ahora),
                )
            } else {
                actual.copy(preset = preset)
            }
        }
    }

    fun seleccionarReporteDesde(millis: Long) {
        periodoSeleccion.update {
            it.normalizarPersonalizado(
                desde = FechasVentas.inicioDia(millis),
                hasta = it.hastaPersonalizado ?: FechasVentas.finDia(millis),
            )
        }
    }

    fun seleccionarReporteHasta(millis: Long) {
        periodoSeleccion.update {
            it.normalizarPersonalizado(
                desde = it.desdePersonalizado ?: FechasVentas.inicioDia(millis),
                hasta = FechasVentas.finDia(millis),
            )
        }
    }

    private fun PeriodoSeleccion.normalizarPersonalizado(desde: Long, hasta: Long) =
        copy(
            preset = PeriodoPreset.PERSONALIZADO,
            desdePersonalizado = minOf(FechasVentas.inicioDia(desde), FechasVentas.inicioDia(hasta)),
            hastaPersonalizado = maxOf(FechasVentas.finDia(desde), FechasVentas.finDia(hasta)),
        )

    fun cargarDetalle(ordenId: String, alListo: (DetallePedido?) -> Unit) {
        val orden = estado.value.historial.ordenes.firstOrNull { it.orden.id == ordenId }
        if (orden == null) {
            alListo(null)
            return
        }
        viewModelScope.launch {
            val items = try {
                dependencias.ordenRepository.obtenerItems(ordenId)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                null
            }
            alListo(items?.let { DetallePedido(orden, it) })
        }
    }

    val estado: StateFlow<VentasEstado> = combine(
        dependencias.sesion.negocioActivo,
        dependencias.sesion.rolActivo,
    ) { negocioId, rol -> SesionVentas(negocioId, rol) }
        .flatMapLatest { sesion ->
            val negocioId = sesion.negocioId
            when {
                negocioId == null -> flowOf(ResultadoVentas(sesion, VentasAcceso.SIN_NEGOCIO))
                sesion.rol != Rol.DUENO -> flowOf(ResultadoVentas(sesion, VentasAcceso.RESTRINGIDO))
                else -> flow {
                    if (negocioConFiltros != negocioId) {
                        filtroHistorial.value = FiltroHistorial()
                        periodoSeleccion.value = PeriodoSeleccion()
                        negocioConFiltros = negocioId
                    }
                    emit(ResultadoVentas(sesion, VentasAcceso.CARGANDO))
                    emitAll(
                        combine(
                            observarDatos(negocioId),
                            filtroHistorial,
                            pestanaSeleccionada,
                            periodoSeleccion,
                        ) { datos, filtro, pestana, periodo ->
                            ResultadoVentas(
                                sesion = sesion,
                                acceso = VentasAcceso.PERMITIDO,
                                datos = datos,
                                filtro = filtro,
                                pestana = pestana,
                                periodo = periodo,
                            )
                        },
                    )
                }.catch {
                    if (it is CancellationException) throw it
                    emit(ResultadoVentas(sesion, VentasAcceso.PERMITIDO, error = true))
                }
            }
        }
        .map { resultado ->
            val aplicacion = getApplication<Application>()
            val conDatos = resultado.acceso == VentasAcceso.PERMITIDO &&
                !resultado.error &&
                resultado.datos != null
            val historial = if (conDatos) {
                HistorialCalculo.calcular(resultado.datos!!, resultado.filtro)
            } else {
                VentasHistorialEstado(filtro = resultado.filtro)
            }
            val reportes = if (conDatos) {
                VentasReportesEstado(
                    seleccion = resultado.periodo,
                    reporte = ReportesCalculo.calcular(resultado.datos!!, resultado.periodo),
                )
            } else {
                VentasReportesEstado(seleccion = resultado.periodo)
            }
            VentasEstado(
                acceso = resultado.acceso,
                negocioId = resultado.sesion.negocioId,
                rol = resultado.sesion.rol,
                pestana = resultado.pestana,
                mensajeError = when {
                    resultado.acceso == VentasAcceso.SIN_NEGOCIO ->
                        aplicacion.getString(R.string.ventas_sin_negocio)
                    resultado.error -> aplicacion.getString(R.string.ventas_error_carga)
                    else -> null
                },
                historial = historial,
                reportes = reportes,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VentasEstado())

    private fun observarDatos(negocioId: String): Flow<DatosVentas> {
        val base = combine(
            dependencias.ordenRepository.observarOrdenes(negocioId),
            dependencias.ordenRepository.observarPagos(negocioId),
            dependencias.catalogoRepository.observarMetodosPago(negocioId),
            dependencias.clienteRepository.observarClientes(negocioId),
        ) { ordenes, pagos, metodos, clientes ->
            BaseDatos(ordenes, pagos, metodos, clientes)
        }
        val conFiados = combine(
            base,
            dependencias.ordenRepository.observarFiadosPendientes(negocioId),
        ) { datos, fiados -> datos to fiados }
        return combine(
            conFiados,
            dependencias.stockRepository.observarCompras(negocioId),
        ) { (datos, fiados), compras ->
            completarDatos(datos, fiados, compras)
        }
    }

    private suspend fun completarDatos(
        base: BaseDatos,
        fiados: List<Pago>,
        compras: List<Compra>,
    ): DatosVentas {
        val nombresMetodos = base.metodos.associate { it.id to it.nombre }.toMutableMap()
        (base.metodos.map { it.id } + base.pagos.map { it.metodoPagoId } + fiados.map { it.metodoPagoId })
            .distinct()
            .filterNot { nombresMetodos.containsKey(it) }
            .forEach { id -> resolverMetodo(id)?.let { nombresMetodos[id] = it } }

        val nombresClientes = base.clientes.associate { it.id to it.nombre }.toMutableMap()
        (base.ordenes.mapNotNull { it.clienteId } +
            base.pagos.mapNotNull { it.clienteId } +
            fiados.mapNotNull { it.clienteId })
            .distinct()
            .filterNot { nombresClientes.containsKey(it) }
            .forEach { id -> resolverCliente(id)?.let { nombresClientes[id] = it } }

        val nombresUsuarios = mutableMapOf<String, String>()
        (base.ordenes.map { it.usuarioId } +
            base.pagos.map { it.usuarioId } +
            fiados.map { it.usuarioId })
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { id -> resolverUsuario(id)?.let { nombresUsuarios[id] = it } }

        val devolucionesPorPago = mutableMapOf<String, List<Devolucion>>()
        val ordenesDevueltas = base.ordenes
            .filter {
                it.estado == EstadoOrden.DEVUELTA_PARCIAL || it.estado == EstadoOrden.ANULADA
            }
            .map { it.id }
            .toSet()
        base.pagos
            .filter { it.ordenId in ordenesDevueltas }
            .forEach { pago ->
                val devoluciones = try {
                    dependencias.ordenRepository.obtenerDevoluciones(pago.id)
                } catch (cancelacion: CancellationException) {
                    throw cancelacion
                }
                if (devoluciones.isNotEmpty()) {
                    devolucionesPorPago[pago.id] = devoluciones
                }
            }

        return DatosVentas(
            ordenes = base.ordenes,
            pagos = base.pagos,
            fiadosPendientes = fiados,
            metodosPago = base.metodos,
            clientes = base.clientes,
            compras = compras,
            nombresMetodos = nombresMetodos,
            nombresClientes = nombresClientes,
            nombresUsuarios = nombresUsuarios,
            devolucionesPorPago = devolucionesPorPago,
        )
    }

    private suspend fun resolverUsuario(id: String): String? {
        if (usuariosCache.containsKey(id)) return usuariosCache[id]
        val nombre = try {
            dependencias.usuarioRepository.obtener(id)?.nombre
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
            null
        }
        usuariosCache[id] = nombre
        return nombre
    }

    private suspend fun resolverMetodo(id: String): String? {
        if (metodosCache.containsKey(id)) return metodosCache[id]
        val nombre = try {
            dependencias.catalogoRepository.obtenerMetodoPago(id)?.nombre
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
            null
        }
        metodosCache[id] = nombre
        return nombre
    }

    private suspend fun resolverCliente(id: String): String? {
        if (clientesCache.containsKey(id)) return clientesCache[id]
        val nombre = try {
            dependencias.clienteRepository.obtener(id)?.nombre
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
            null
        }
        clientesCache[id] = nombre
        return nombre
    }

    private data class SesionVentas(
        val negocioId: String?,
        val rol: String?,
    )

    private data class ResultadoVentas(
        val sesion: SesionVentas,
        val acceso: VentasAcceso,
        val datos: DatosVentas? = null,
        val filtro: FiltroHistorial = FiltroHistorial(),
        val pestana: VentasPestana = VentasPestana.HISTORIAL,
        val periodo: PeriodoSeleccion = PeriodoSeleccion(),
        val error: Boolean = false,
    )

    private data class BaseDatos(
        val ordenes: List<Orden>,
        val pagos: List<Pago>,
        val metodos: List<MetodoPago>,
        val clientes: List<Cliente>,
    )
}
