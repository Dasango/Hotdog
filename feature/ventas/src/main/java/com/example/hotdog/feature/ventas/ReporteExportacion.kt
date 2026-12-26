package com.example.hotdog.feature.ventas

data class ReporteExportacion(
    val reporte: ReportePeriodo,
    val titulo: String,
    val nombreArchivo: String,
    val nota: String,
) {
    val periodo: String
        get() = reporte.etiquetaPeriodo

    val totales: List<Pair<String, String>>
        get() = listOf(
            "Ventas brutas" to FormatoVentas.moneda(reporte.ventasBrutasCentavos),
            "Regalos (no ingreso)" to FormatoVentas.moneda(reporte.regalosCentavos),
            "Devoluciones" to FormatoVentas.moneda(reporte.devolucionesCentavos),
            "Ventas netas" to FormatoVentas.moneda(reporte.ventasNetasCentavos),
            "Compras" to FormatoVentas.moneda(reporte.comprasCentavos),
            "Ganancia" to FormatoVentas.moneda(reporte.gananciaCentavos),
        )

    val filasCsv: List<List<String>>
        get() = buildList {
            add(listOf(titulo))
            add(listOf("Periodo", periodo))
            add(listOf("Desde", FechasVentas.fechaCorta(reporte.desde)))
            add(listOf("Hasta", FechasVentas.fechaCorta(reporte.hasta)))
            add(emptyList())
            add(listOf("Totales", "Monto"))
            totales.forEach { (etiqueta, valor) -> add(listOf(etiqueta, valor)) }
            add(emptyList())
            add(listOf("Nota", nota))
            if (reporte.sinDatos) {
                add(listOf("Sin datos en el periodo"))
            }
            add(emptyList())
            if (reporte.porDia.isNotEmpty()) {
                add(listOf("Detalle por día"))
                add(ENCABEZADOS_SERIE)
                reporte.porDia.forEach { add(it.aFilaCsv()) }
                add(emptyList())
            }
            if (reporte.porMes.isNotEmpty()) {
                add(listOf("Detalle por mes"))
                add(ENCABEZADOS_SERIE)
                reporte.porMes.forEach { add(it.aFilaCsv()) }
            }
        }

    val lineasPdf: List<String>
        get() = buildList {
            addAll(envolverPdf("Periodo: $periodo"))
            add("")
            add("Totales del periodo")
            totales.forEach { (etiqueta, valor) -> add("$etiqueta: $valor") }
            add("")
            addAll(envolverPdf("Nota: $nota"))

            val diasActivos = reporte.porDia.filter { it.tieneMovimiento() }
            val mesesActivos = reporte.porMes.filter { it.tieneMovimiento() }
            val sinMovimientos = diasActivos.isEmpty() && mesesActivos.isEmpty()

            if (reporte.sinDatos || sinMovimientos) {
                add("")
                addAll(envolverPdf(GUIA_VACIO))
            } else {
                agregarDetallePdf("Detalle por día", diasActivos)
                agregarDetallePdf("Detalle por mes", mesesActivos)
            }
        }

    private fun MutableList<String>.agregarDetallePdf(
        encabezado: String,
        puntos: List<PuntoSerie>,
    ) {
        if (puntos.isEmpty()) return
        add("")
        add(encabezado)
        puntos.forEach { punto ->
            addAll(
                envolverPdf(
                    "${punto.etiqueta}: Netas ${FormatoVentas.moneda(punto.ventasNetasCentavos)} | " +
                        "Compras ${FormatoVentas.moneda(punto.comprasCentavos)} | " +
                        "Ganancia ${FormatoVentas.moneda(punto.gananciaCentavos)}",
                )
            )
            addAll(
                envolverPdf(
                    "Brutas ${FormatoVentas.moneda(punto.ventasBrutasCentavos)} | " +
                        "Regalos ${FormatoVentas.moneda(punto.regalosCentavos)} | " +
                        "Devoluciones ${FormatoVentas.moneda(punto.devolucionesCentavos)}",
                )
            )
        }
    }

    private fun PuntoSerie.tieneMovimiento(): Boolean =
        ventasBrutasCentavos != 0L ||
            regalosCentavos != 0L ||
            devolucionesCentavos != 0L ||
            ventasNetasCentavos != 0L ||
            comprasCentavos != 0L ||
            gananciaCentavos != 0L

    private fun envolverPdf(texto: String): List<String> {
        if (texto.isEmpty()) return listOf("")
        val palabras = texto.split(' ').filter { it.isNotEmpty() }
        if (palabras.isEmpty()) return listOf("")
        val lineas = mutableListOf<String>()
        var actual = palabras.first()
        palabras.drop(1).forEach { palabra ->
            val candidato = "$actual $palabra"
            if (candidato.length <= ANCHO_LINEA_PDF) {
                actual = candidato
            } else {
                lineas += actual
                actual = palabra
            }
        }
        lineas += actual
        return lineas
    }

    companion object {
        const val TITULO = "Reporte de ventas"
        const val NOTA =
            "Ventas netas = ventas brutas - regalos - devoluciones. Incluye fiados; ganancia = ventas netas - compras."
        private const val GUIA_VACIO =
            "Sin datos en el periodo: no hay ventas ni compras registradas."
        private const val ANCHO_LINEA_PDF = 84

        private val ENCABEZADOS_SERIE = listOf(
            "Periodo",
            "Ventas brutas",
            "Regalos",
            "Devoluciones",
            "Ventas netas",
            "Compras",
            "Ganancia",
        )

        fun desde(reporte: ReportePeriodo): ReporteExportacion {
            val nombre = "reporte-ventas-${FechasVentas.claveDia(reporte.desde)}-" +
                FechasVentas.claveDia(reporte.hasta)
            return ReporteExportacion(
                reporte = reporte,
                titulo = TITULO,
                nombreArchivo = nombre,
                nota = NOTA,
            )
        }

        private fun PuntoSerie.aFilaCsv(): List<String> = listOf(
            etiqueta,
            FormatoVentas.moneda(ventasBrutasCentavos),
            FormatoVentas.moneda(regalosCentavos),
            FormatoVentas.moneda(devolucionesCentavos),
            FormatoVentas.moneda(ventasNetasCentavos),
            FormatoVentas.moneda(comprasCentavos),
            FormatoVentas.moneda(gananciaCentavos),
        )
    }
}
