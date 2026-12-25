package com.example.hotdog.feature.ventas

enum class VentasPestana {
    HISTORIAL,
    REPORTES,
}

enum class VentasAcceso {
    CARGANDO,
    SIN_NEGOCIO,
    RESTRINGIDO,
    PERMITIDO,
}

data class VentasHistorialEstado(
    val ordenes: List<OrdenHistorial> = emptyList(),
    val hayOrdenes: Boolean = false,
    val filtradoVacio: Boolean = false,
    val fiadosPendientes: List<GrupoFiado> = emptyList(),
    val regalos: List<GrupoRegalo> = emptyList(),
    val metodosPago: List<OpcionFiltro> = emptyList(),
    val trabajadores: List<OpcionFiltro> = emptyList(),
    val filtro: FiltroHistorial = FiltroHistorial(),
)

data class VentasReportesEstado(
    val seleccion: PeriodoSeleccion = PeriodoSeleccion(),
    val reporte: ReportePeriodo = ReportePeriodo.vacio(),
)

data class VentasEstado(
    val acceso: VentasAcceso = VentasAcceso.CARGANDO,
    val negocioId: String? = null,
    val rol: String? = null,
    val pestana: VentasPestana = VentasPestana.HISTORIAL,
    val mensajeError: String? = null,
    val historial: VentasHistorialEstado = VentasHistorialEstado(),
    val reportes: VentasReportesEstado = VentasReportesEstado(),
) {
    val hayNegocio: Boolean
        get() = negocioId != null

    val cargando: Boolean
        get() = acceso == VentasAcceso.CARGANDO

    val mostrarContenido: Boolean
        get() = acceso == VentasAcceso.PERMITIDO && mensajeError == null
}

// Modelos de vista que se completan en las etapas 2, 3 y 4.
data class OrdenHistorial(
    val orden: com.example.hotdog.core.model.Orden,
    val autorNombre: String,
    val clienteNombre: String?,
    val pagos: List<PagoEnOrden>,
)

data class PagoEnOrden(
    val pago: com.example.hotdog.core.model.Pago,
    val metodoNombre: String,
    val esFiado: Boolean,
    val esRegalo: Boolean,
)

data class GrupoFiado(
    val clienteId: String?,
    val clienteNombre: String,
    val totalCentavos: Long,
    val cantidadPagos: Int,
)

data class GrupoRegalo(
    val clienteId: String?,
    val clienteNombre: String,
    val totalCentavos: Long,
    val cantidadPagos: Int,
)

data class OpcionFiltro(
    val id: String,
    val nombre: String,
)

data class FiltroHistorial(
    val desde: Long? = null,
    val hasta: Long? = null,
    val metodoPagoId: String? = null,
    val trabajadorId: String? = null,
) {
    val activo: Boolean
        get() = desde != null || hasta != null || metodoPagoId != null || trabajadorId != null
}

data class PeriodoSeleccion(
    val preset: PeriodoPreset = PeriodoPreset.MES,
    val desdePersonalizado: Long? = null,
    val hastaPersonalizado: Long? = null,
)

enum class PeriodoPreset {
    HOY,
    SIETE_DIAS,
    MES,
    TODO,
    PERSONALIZADO,
}

data class PuntoSerie(
    val clave: String,
    val etiqueta: String,
    val ventasBrutasCentavos: Long,
    val regalosCentavos: Long,
    val devolucionesCentavos: Long,
    val ventasNetasCentavos: Long,
    val comprasCentavos: Long,
    val gananciaCentavos: Long,
)

data class ReportePeriodo(
    val desde: Long,
    val hasta: Long,
    val etiquetaPeriodo: String,
    val ventasBrutasCentavos: Long,
    val regalosCentavos: Long,
    val devolucionesCentavos: Long,
    val ventasNetasCentavos: Long,
    val comprasCentavos: Long,
    val gananciaCentavos: Long,
    val porDia: List<PuntoSerie>,
    val porMes: List<PuntoSerie>,
    val sinDatos: Boolean,
) {
    companion object {
        fun vacio(): ReportePeriodo = ReportePeriodo(
            desde = 0L,
            hasta = 0L,
            etiquetaPeriodo = "",
            ventasBrutasCentavos = 0L,
            regalosCentavos = 0L,
            devolucionesCentavos = 0L,
            ventasNetasCentavos = 0L,
            comprasCentavos = 0L,
            gananciaCentavos = 0L,
            porDia = emptyList(),
            porMes = emptyList(),
            sinDatos = true,
        )
    }
}
