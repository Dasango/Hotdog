package com.example.hotdog.feature.ventas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import androidx.core.content.ContextCompat
import com.example.hotdog.core.designsystem.R as DesignR

object ReporteImagen {

    fun renderizar(context: Context, exportacion: ReporteExportacion): Bitmap {
        val ancho = 1080
        val escala = ancho / 360f
        fun dp(valor: Float): Float = valor * escala
        val margen = dp(24f)
        val anchoContenido = ancho - margen * 2f
        val reporte = exportacion.reporte

        val paintTitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.text_primary)
            textSize = dp(20f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val paintPeriodo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.text_muted)
            textSize = dp(12f)
        }
        val paintSeccion = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.text_primary)
            textSize = dp(14f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val paintCuerpo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.text_primary)
            textSize = dp(12f)
        }
        val paintValor = Paint(paintCuerpo).apply {
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.DEFAULT_BOLD
        }
        val paintNota = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.text_muted)
            textSize = dp(10.5f)
        }
        val paintLinea = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(context, DesignR.color.surface_border)
            strokeWidth = dp(1f)
            style = Paint.Style.STROKE
        }

        val lineasNota = envolverTexto(exportacion.nota, paintNota, anchoContenido)
        val lineasVacias = if (reporte.sinDatos) {
            envolverTexto(
                context.getString(R.string.ventas_reportes_vacio),
                paintNota,
                anchoContenido,
            )
        } else {
            emptyList()
        }
        val alturaGrafico = dp(190f).toInt()
        val altoFila = dp(22f)
        val altoLineaNota = dp(15f)

        var alto = margen
        alto += dp(28f)
        alto += dp(20f)
        alto += dp(15f) + dp(1f)
        alto += dp(16f)
        alto += dp(17f) + dp(4f)
        alto += altoFila * exportacion.totales.size
        alto += dp(8f)
        alto += altoLineaNota * lineasNota.size
        if (lineasVacias.isNotEmpty()) {
            alto += dp(8f) + altoLineaNota * lineasVacias.size
        }
        alto += dp(14f)
        alto += dp(17f) + dp(4f) + alturaGrafico
        alto += dp(14f)
        alto += dp(17f) + dp(4f) + alturaGrafico
        alto += margen

        val bitmap = Bitmap.createBitmap(
            ancho,
            alto.toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        var y = margen
        canvas.drawText(exportacion.titulo, margen, y - paintTitulo.ascent(), paintTitulo)
        y += dp(28f)
        canvas.drawText(
            context.getString(R.string.ventas_reporte_rango, exportacion.periodo),
            margen,
            y - paintPeriodo.ascent(),
            paintPeriodo,
        )
        y += dp(20f)
        y += dp(15f)
        canvas.drawLine(margen, y, ancho - margen, y, paintLinea)
        y += dp(16f)

        canvas.drawText(
            context.getString(R.string.ventas_reporte_totales),
            margen,
            y - paintSeccion.ascent(),
            paintSeccion,
        )
        y += dp(17f) + dp(4f)
        exportacion.totales.forEach { (etiqueta, valor) ->
            val lineaBase = y - paintCuerpo.ascent()
            canvas.drawText(etiqueta, margen, lineaBase, paintCuerpo)
            canvas.drawText(valor, ancho - margen, lineaBase, paintValor)
            y += altoFila
        }

        y += dp(8f)
        lineasNota.forEach { linea ->
            canvas.drawText(linea, margen, y - paintNota.ascent(), paintNota)
            y += altoLineaNota
        }
        if (lineasVacias.isNotEmpty()) {
            y += dp(8f)
            lineasVacias.forEach { linea ->
                canvas.drawText(linea, margen, y - paintNota.ascent(), paintNota)
                y += altoLineaNota
            }
        }

        y += dp(14f)
        canvas.drawText(
            context.getString(R.string.ventas_grafico_por_dia),
            margen,
            y - paintSeccion.ascent(),
            paintSeccion,
        )
        y += dp(17f) + dp(4f)
        dibujarGrafico(
            context,
            canvas,
            reporte.porDia,
            margen,
            y,
            anchoContenido.toInt(),
            alturaGrafico,
        )
        y += alturaGrafico

        y += dp(14f)
        canvas.drawText(
            context.getString(R.string.ventas_grafico_por_mes),
            margen,
            y - paintSeccion.ascent(),
            paintSeccion,
        )
        y += dp(17f) + dp(4f)
        dibujarGrafico(
            context,
            canvas,
            reporte.porMes,
            margen,
            y,
            anchoContenido.toInt(),
            alturaGrafico,
        )

        return bitmap
    }

    private fun dibujarGrafico(
        context: Context,
        canvas: Canvas,
        puntos: List<PuntoSerie>,
        x: Float,
        y: Float,
        ancho: Int,
        alto: Int,
    ) {
        val grafico = GraficoBarrasVentas(context)
        grafico.setPuntos(puntos)
        grafico.measure(
            View.MeasureSpec.makeMeasureSpec(ancho, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(alto, View.MeasureSpec.EXACTLY),
        )
        grafico.layout(0, 0, ancho, alto)
        canvas.save()
        canvas.translate(x, y)
        grafico.draw(canvas)
        canvas.restore()
    }

    private fun envolverTexto(texto: String, paint: Paint, anchoMax: Float): List<String> {
        val palabras = texto.split(' ').filter { it.isNotEmpty() }
        if (palabras.isEmpty()) return emptyList()
        val lineas = mutableListOf<String>()
        var actual = palabras.first()
        palabras.drop(1).forEach { palabra ->
            val candidato = "$actual $palabra"
            if (paint.measureText(candidato) <= anchoMax) {
                actual = candidato
            } else {
                lineas += actual
                actual = palabra
            }
        }
        lineas += actual
        return lineas
    }
}
