package com.example.hotdog.feature.ventas

import com.example.hotdog.core.model.EstadoOrden
import com.example.hotdog.core.model.MetodoPagoEspecial

object ReportesCalculo {

    fun calcular(datos: DatosVentas, seleccion: PeriodoSeleccion): ReportePeriodo {
        val ahora = FechasVentas.ahora()
        val (inicio, fin) = resolverRango(datos, seleccion, ahora)
        if (inicio > fin) {
            return ReportePeriodo.vacio().copy(
                desde = inicio,
                hasta = fin,
                etiquetaPeriodo = FechasVentas.rangoCorto(inicio, fin),
            )
        }

        val dias = generarDias(inicio, fin)
        val meses = generarMeses(inicio, fin)
        val acumuladoDias = MutableList(dias.size) { Acumulado() }
        val acumuladoMeses = MutableList(meses.size) { Acumulado() }
        val indiceDias = dias.mapIndexed { indice, millis -> FechasVentas.claveDia(millis) to indice }.toMap()
        val indiceMeses = meses.mapIndexed { indice, millis -> FechasVentas.claveMes(millis) to indice }.toMap()

        val pagosPorOrden = datos.pagos.groupBy { it.ordenId }
        datos.ordenes
            .filter { orden ->
                orden.estado == EstadoOrden.PAGADA ||
                    orden.estado == EstadoOrden.DEVUELTA_PARCIAL ||
                    (orden.estado == EstadoOrden.ANULADA &&
                        pagosPorOrden[orden.id].orEmpty().any { pago ->
                            datos.devolucionesPorPago[pago.id].orEmpty().isNotEmpty()
                        })
            }
            .filter { it.creadaEn in inicio..fin }
            .forEach { orden ->
                val pagos = pagosPorOrden[orden.id].orEmpty()
                val pagosRegalo = pagos.filter { pago ->
                    MetodoPagoEspecial.esRegalo(nombreMetodo(datos, pago.metodoPagoId))
                }
                val regalos = pagosRegalo.sumOf { it.montoCentavos }
                val devoluciones = pagos
                    .filterNot { pago ->
                        MetodoPagoEspecial.esRegalo(nombreMetodo(datos, pago.metodoPagoId))
                    }
                    .sumOf { pago ->
                        datos.devolucionesPorPago[pago.id].orEmpty().sumOf { it.montoCentavos }
                    }
                aplicar(
                    acumuladoDias = acumuladoDias,
                    claveDia = FechasVentas.claveDia(orden.creadaEn),
                    indiceDias = indiceDias,
                    acumuladoMeses = acumuladoMeses,
                    claveMes = FechasVentas.claveMes(orden.creadaEn),
                    indiceMeses = indiceMeses,
                    brutas = orden.totalCentavos,
                    regalos = regalos,
                    devoluciones = devoluciones,
                    compras = 0L,
                )
            }

        datos.compras
            .filter { it.activo && it.creadaEn in inicio..fin }
            .forEach { compra ->
                aplicar(
                    acumuladoDias = acumuladoDias,
                    claveDia = FechasVentas.claveDia(compra.creadaEn),
                    indiceDias = indiceDias,
                    acumuladoMeses = acumuladoMeses,
                    claveMes = FechasVentas.claveMes(compra.creadaEn),
                    indiceMeses = indiceMeses,
                    brutas = 0L,
                    regalos = 0L,
                    devoluciones = 0L,
                    compras = compra.costoCentavos,
                )
            }

        val porDia = dias.mapIndexed { indice, millis ->
            acumuladoDias[indice].aPunto(
                clave = FechasVentas.claveDia(millis),
                etiqueta = FechasVentas.etiquetaDia(millis),
            )
        }
        val porMes = meses.mapIndexed { indice, millis ->
            acumuladoMeses[indice].aPunto(
                clave = FechasVentas.claveMes(millis),
                etiqueta = FechasVentas.etiquetaMes(millis),
            )
        }

        val ventasBrutas = porDia.sumOf { it.ventasBrutasCentavos }
        val regalos = porDia.sumOf { it.regalosCentavos }
        val devoluciones = porDia.sumOf { it.devolucionesCentavos }
        val ventasNetas = porDia.sumOf { it.ventasNetasCentavos }
        val compras = porDia.sumOf { it.comprasCentavos }
        val ganancia = porDia.sumOf { it.gananciaCentavos }

        return ReportePeriodo(
            desde = inicio,
            hasta = fin,
            etiquetaPeriodo = FechasVentas.rangoCorto(inicio, fin),
            ventasBrutasCentavos = ventasBrutas,
            regalosCentavos = regalos,
            devolucionesCentavos = devoluciones,
            ventasNetasCentavos = ventasNetas,
            comprasCentavos = compras,
            gananciaCentavos = ganancia,
            porDia = porDia,
            porMes = porMes,
            sinDatos = ventasBrutas == 0L &&
                regalos == 0L &&
                devoluciones == 0L &&
                compras == 0L,
        )
    }

    private fun resolverRango(
        datos: DatosVentas,
        seleccion: PeriodoSeleccion,
        ahora: Long,
    ): Pair<Long, Long> {
        val rango = when (seleccion.preset) {
            PeriodoPreset.HOY -> FechasVentas.inicioDia(ahora) to FechasVentas.finDia(ahora)
            PeriodoPreset.SIETE_DIAS ->
                FechasVentas.inicioDia(FechasVentas.sumarDias(ahora, -6)) to FechasVentas.finDia(ahora)
            PeriodoPreset.MES -> FechasVentas.inicioMes(ahora) to FechasVentas.finMes(ahora)
            PeriodoPreset.TODO -> {
                val fechas = buildList {
                    datos.ordenes
                        .filter { it.estado != EstadoOrden.ANULADA }
                        .forEach { add(it.creadaEn) }
                    datos.compras.filter { it.activo }.forEach { add(it.creadaEn) }
                }
                val primera = fechas.minOrNull() ?: ahora
                FechasVentas.inicioDia(minOf(primera, ahora)) to FechasVentas.finDia(ahora)
            }
            PeriodoPreset.PERSONALIZADO -> {
                val desde = seleccion.desdePersonalizado ?: FechasVentas.inicioMes(ahora)
                val hasta = seleccion.hastaPersonalizado ?: ahora
                FechasVentas.inicioDia(desde) to FechasVentas.finDia(hasta)
            }
        }
        return if (rango.first <= rango.second) rango else rango.second to rango.first
    }

    private fun generarDias(inicio: Long, fin: Long): List<Long> {
        val dias = mutableListOf<Long>()
        var cursor = FechasVentas.inicioDia(inicio)
        val limite = FechasVentas.inicioDia(fin)
        while (cursor <= limite) {
            dias.add(cursor)
            cursor = FechasVentas.inicioDia(FechasVentas.sumarDias(cursor, 1))
        }
        return dias
    }

    private fun generarMeses(inicio: Long, fin: Long): List<Long> {
        val meses = mutableListOf<Long>()
        var cursor = FechasVentas.inicioMes(inicio)
        val limite = FechasVentas.inicioMes(fin)
        while (cursor <= limite) {
            meses.add(cursor)
            cursor = FechasVentas.inicioMes(FechasVentas.sumarMeses(cursor, 1))
        }
        return meses
    }

    private fun aplicar(
        acumuladoDias: MutableList<Acumulado>,
        claveDia: String,
        indiceDias: Map<String, Int>,
        acumuladoMeses: MutableList<Acumulado>,
        claveMes: String,
        indiceMeses: Map<String, Int>,
        brutas: Long,
        regalos: Long,
        devoluciones: Long,
        compras: Long,
    ) {
        indiceDias[claveDia]?.let { indice ->
            acumuladoDias[indice].sumar(brutas, regalos, devoluciones, compras)
        }
        indiceMeses[claveMes]?.let { indice ->
            acumuladoMeses[indice].sumar(brutas, regalos, devoluciones, compras)
        }
    }

    private fun nombreMetodo(datos: DatosVentas, metodoId: String): String =
        datos.nombresMetodos[metodoId]
            ?: datos.metodosPago.firstOrNull { it.id == metodoId }?.nombre
            ?: ""

    private class Acumulado {
        private var brutas = 0L
        private var regalos = 0L
        private var devoluciones = 0L
        private var compras = 0L

        fun sumar(brutas: Long, regalos: Long, devoluciones: Long, compras: Long) {
            this.brutas += brutas
            this.regalos += regalos
            this.devoluciones += devoluciones
            this.compras += compras
        }

        fun aPunto(clave: String, etiqueta: String): PuntoSerie {
            val netas = brutas - regalos - devoluciones
            return PuntoSerie(
                clave = clave,
                etiqueta = etiqueta,
                ventasBrutasCentavos = brutas,
                regalosCentavos = regalos,
                devolucionesCentavos = devoluciones,
                ventasNetasCentavos = netas,
                comprasCentavos = compras,
                gananciaCentavos = netas - compras,
            )
        }
    }
}
