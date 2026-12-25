package com.example.hotdog.feature.ventas

import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.MetodoPagoEspecial

object HistorialCalculo {

    const val SIN_CLIENTE = "Sin cliente"
    const val CLIENTE_NO_DISPONIBLE = "Cliente no disponible"
    const val TRABAJADOR_NO_DISPONIBLE = "Trabajador no disponible"
    const val METODO_NO_DISPONIBLE = "Método no disponible"

    fun calcular(datos: DatosVentas, filtro: FiltroHistorial): VentasHistorialEstado {
        val pagosPorOrden = datos.pagos.groupBy { it.ordenId }
        val ordenes = datos.ordenes
            .sortedByDescending { it.creadaEn }
            .map { orden ->
                val pagos = pagosPorOrden[orden.id].orEmpty().map { pago ->
                    val metodoNombre = nombreMetodo(datos, pago.metodoPagoId)
                    PagoEnOrden(
                        pago = pago,
                        metodoNombre = metodoNombre,
                        esFiado = MetodoPagoEspecial.esFiado(metodoNombre),
                        esRegalo = MetodoPagoEspecial.esRegalo(metodoNombre),
                    )
                }
                OrdenHistorial(
                    orden = orden,
                    autorNombre = datos.nombresUsuarios[orden.usuarioId] ?: TRABAJADOR_NO_DISPONIBLE,
                    clienteNombre = orden.clienteId?.let { id ->
                        datos.nombresClientes[id] ?: CLIENTE_NO_DISPONIBLE
                    },
                    pagos = pagos,
                )
            }

        val filtradas = ordenes.filter { fila -> cumpleFiltro(fila, filtro) }

        val metodos = (datos.metodosPago.map { it.id to it.nombre } +
            datos.pagos.map { it.metodoPagoId to nombreMetodo(datos, it.metodoPagoId) })
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
            .map { (id, nombre) -> OpcionFiltro(id, nombre) }

        val trabajadores = ordenes
            .map { it.orden.usuarioId to it.autorNombre }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
            .map { (id, nombre) -> OpcionFiltro(id, nombre) }

        return VentasHistorialEstado(
            ordenes = filtradas,
            hayOrdenes = ordenes.isNotEmpty(),
            filtradoVacio = ordenes.isNotEmpty() && filtradas.isEmpty(),
            fiadosPendientes = agruparFiados(datos),
            regalos = agruparRegalos(datos),
            metodosPago = metodos,
            trabajadores = trabajadores,
            filtro = filtro,
        )
    }

    private fun cumpleFiltro(fila: OrdenHistorial, filtro: FiltroHistorial): Boolean {
        val orden = fila.orden
        if (filtro.desde != null && orden.creadaEn < filtro.desde) return false
        if (filtro.hasta != null && orden.creadaEn > filtro.hasta) return false
        if (filtro.metodoPagoId != null && fila.pagos.none { it.pago.metodoPagoId == filtro.metodoPagoId }) {
            return false
        }
        if (filtro.trabajadorId != null && orden.usuarioId != filtro.trabajadorId) return false
        return true
    }

    private fun agruparFiados(datos: DatosVentas): List<GrupoFiado> =
        datos.fiadosPendientes
            .groupBy { it.clienteId }
            .map { (clienteId, pagos) ->
                GrupoFiado(
                    clienteId = clienteId,
                    clienteNombre = nombreCliente(datos, clienteId),
                    totalCentavos = pagos.sumOf { it.montoCentavos },
                    cantidadPagos = pagos.size,
                )
            }
            .sortedWith(compareBy({ it.clienteId == null }, { it.clienteNombre.lowercase() }))

    private fun agruparRegalos(datos: DatosVentas): List<GrupoRegalo> {
        val ordenesPorId = datos.ordenes.associateBy { it.id }
        return datos.pagos
            .mapNotNull { pago ->
                val metodoNombre = nombreMetodo(datos, pago.metodoPagoId)
                if (!MetodoPagoEspecial.esRegalo(metodoNombre)) return@mapNotNull null
                val orden = ordenesPorId[pago.ordenId] ?: return@mapNotNull null
                if (orden.estado == EstadoOrden.ANULADA) return@mapNotNull null
                val clienteId = pago.clienteId ?: orden.clienteId
                Triple(clienteId, pago.montoCentavos, 1)
            }
            .groupBy { it.first }
            .map { (clienteId, valores) ->
                GrupoRegalo(
                    clienteId = clienteId,
                    clienteNombre = nombreCliente(datos, clienteId),
                    totalCentavos = valores.sumOf { it.second.toLong() },
                    cantidadPagos = valores.sumOf { it.third },
                )
            }
            .sortedWith(compareBy({ it.clienteId == null }, { it.clienteNombre.lowercase() }))
    }

    private fun nombreMetodo(datos: DatosVentas, metodoId: String): String =
        datos.nombresMetodos[metodoId]
            ?: datos.metodosPago.firstOrNull { it.id == metodoId }?.nombre
            ?: METODO_NO_DISPONIBLE

    private fun nombreCliente(datos: DatosVentas, clienteId: String?): String =
        if (clienteId == null) SIN_CLIENTE
        else datos.nombresClientes[clienteId] ?: CLIENTE_NO_DISPONIBLE
}
