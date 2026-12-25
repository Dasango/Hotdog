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

    companion object {
        const val TITULO = "Reporte de ventas"
        const val NOTA =
            "Ventas netas = ventas brutas - regalos - devoluciones. Incluye fiados; ganancia = ventas netas - compras."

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
