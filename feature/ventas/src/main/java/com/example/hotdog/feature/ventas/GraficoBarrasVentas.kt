package com.example.hotdog.feature.ventas

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import java.util.Locale
import com.example.hotdog.core.designsystem.R as DesignR
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

class GraficoBarrasVentas @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private var puntos: List<PuntoSerie> = emptyList()

    private val densidad = resources.displayMetrics.density
    private val pinturaVentas = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.ventas_grafico_ventas)
        style = Paint.Style.FILL
    }
    private val pinturaCompras = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.ventas_grafico_compras)
        style = Paint.Style.FILL
    }
    private val pinturaEje = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.ventas_grafico_eje)
        strokeWidth = 1f * densidad
        style = Paint.Style.STROKE
    }
    private val pinturaTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, DesignR.color.text_muted)
        textSize = sp(10f)
    }
    private val pinturaTextoSecundario = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, DesignR.color.text_primary)
        textSize = sp(11f)
    }
    private val barraRect = RectF()
    private val textoVentas = context.getString(R.string.ventas_grafico_ventas_netas)
    private val textoCompras = context.getString(R.string.ventas_grafico_compras)
    private val textoVacio = context.getString(R.string.ventas_grafico_vacio)

    fun setPuntos(nuevos: List<PuntoSerie>) {
        puntos = nuevos
        contentDescription = buildString {
            append(context.getString(R.string.ventas_grafico_descripcion))
            val maxVentas = nuevos.maxOfOrNull { it.ventasNetasCentavos } ?: 0L
            val maxCompras = nuevos.maxOfOrNull { it.comprasCentavos } ?: 0L
            append(": ")
            append(textoVentas)
            append(' ')
            append(FormatoVentas.moneda(maxVentas))
            append(", ")
            append(textoCompras)
            append(' ')
            append(FormatoVentas.moneda(maxCompras))
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val anchoDeseado = (280f * densidad).toInt() + paddingLeft + paddingRight
        val altoDeseado = (200f * densidad).toInt() + paddingTop + paddingBottom
        setMeasuredDimension(
            resolveSize(anchoDeseado, widthMeasureSpec),
            resolveSize(altoDeseado, heightMeasureSpec),
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val izquierda = paddingLeft + dp(54f)
        val derecha = width - paddingRight - dp(6f)
        val arriba = paddingTop + dp(22f)
        val abajo = height - paddingBottom - dp(24f)
        if (derecha <= izquierda || abajo <= arriba) return

        dibujarLeyenda(canvas, izquierda, paddingTop + dp(12f))

        val valores = puntos.flatMap { listOf(it.ventasNetasCentavos, it.comprasCentavos) }
        val maximo = maxOf(0L, valores.maxOrNull() ?: 0L)
        val minimo = minOf(0L, valores.minOrNull() ?: 0L)
        val rango = maximo - minimo

        if (puntos.isEmpty() || rango <= 0L) {
            val lineaY = abajo
            canvas.drawLine(izquierda, lineaY, derecha, lineaY, pinturaEje)
            dibujarEtiquetaEje(canvas, "0", izquierda, lineaY)
            val anchoTexto = pinturaTexto.measureText(textoVacio)
            val yTexto = (arriba + abajo) / 2f + sp(4f)
            canvas.drawText(
                textoVacio,
                izquierda + ((derecha - izquierda) - anchoTexto) / 2f,
                yTexto,
                pinturaTexto,
            )
            return
        }

        val rangoFloat = rango.toFloat()
        val alturaUtil = (abajo - arriba).toFloat()
        fun yDe(valor: Long): Float =
            arriba + ((maximo - valor).toFloat() / rangoFloat) * alturaUtil

        val ceroY = yDe(0L)
        canvas.drawLine(izquierda, yDe(maximo), derecha, yDe(maximo), pinturaEje)
        canvas.drawLine(izquierda, ceroY, derecha, ceroY, pinturaEje)
        if (minimo < 0L) {
            canvas.drawLine(izquierda, yDe(minimo), derecha, yDe(minimo), pinturaEje)
        }
        dibujarEtiquetaEje(canvas, formatoEje(maximo), izquierda, yDe(maximo))
        dibujarEtiquetaEje(canvas, formatoEje(0L), izquierda, ceroY)
        if (minimo < 0L) {
            dibujarEtiquetaEje(canvas, formatoEje(minimo), izquierda, yDe(minimo))
        }

        val anchoGrupo = (derecha - izquierda).toFloat() / puntos.size
        val anchoBarra = (anchoGrupo * 0.32f).coerceAtMost(dp(16f)).coerceAtLeast(1f)
        val separacion = (anchoBarra * 0.25f).coerceAtLeast(1f)
        val radio = dp(2f)
        val maxEtiquetas = max(1, ((derecha - izquierda) / (dp(42f))).toInt())
        val pasoEtiqueta = max(1, ceil(puntos.size.toFloat() / maxEtiquetas).toInt())
        var ultimoIndiceEtiqueta = -pasoEtiqueta

        puntos.forEachIndexed { indice, punto ->
            val centroX = izquierda + anchoGrupo * (indice + 0.5f)
            val xVentas = centroX - separacion / 2f - anchoBarra
            val xCompras = centroX + separacion / 2f
            dibujarBarra(canvas, xVentas, anchoBarra, punto.ventasNetasCentavos, ceroY, ::yDe, pinturaVentas, radio)
            dibujarBarra(canvas, xCompras, anchoBarra, punto.comprasCentavos, ceroY, ::yDe, pinturaCompras, radio)

            val mostrar = indice % pasoEtiqueta == 0 ||
                (indice == puntos.lastIndex && indice - ultimoIndiceEtiqueta >= pasoEtiqueta / 2)
            if (mostrar) {
                ultimoIndiceEtiqueta = indice
                val anchoEtiqueta = pinturaTexto.measureText(punto.etiqueta)
                val xEtiqueta = (centroX - anchoEtiqueta / 2f)
                    .coerceIn(izquierda, derecha - anchoEtiqueta)
                canvas.drawText(punto.etiqueta, xEtiqueta, abajo + dp(16f), pinturaTexto)
            }
        }
    }

    private fun dibujarBarra(
        canvas: Canvas,
        x: Float,
        ancho: Float,
        valor: Long,
        ceroY: Float,
        yDe: (Long) -> Float,
        pintura: Paint,
        radio: Float,
    ) {
        if (valor == 0L) return
        val y = yDe(valor)
        val barraArriba = minOf(y, ceroY)
        val barraAbajo = maxOf(y, ceroY)
        val altura = max(barraAbajo - barraArriba, dp(2f))
        val bordeInferior = if (valor > 0L) {
            ceroY
        } else {
            barraAbajo + (altura - (barraAbajo - barraArriba))
        }
        barraRect.set(x, bordeInferior - altura, x + ancho, bordeInferior)
        canvas.drawRoundRect(barraRect, radio, radio, pintura)
    }

    private fun dibujarLeyenda(canvas: Canvas, xInicial: Float, y: Float) {
        val lado = dp(8f)
        var x = xInicial
        canvas.drawRoundRect(
            RectF(x, y - lado, x + lado, y),
            dp(2f),
            dp(2f),
            pinturaVentas,
        )
        x += lado + dp(4f)
        canvas.drawText(textoVentas, x, y, pinturaTextoSecundario)
        x += pinturaTextoSecundario.measureText(textoVentas) + dp(14f)
        canvas.drawRoundRect(
            RectF(x, y - lado, x + lado, y),
            dp(2f),
            dp(2f),
            pinturaCompras,
        )
        x += lado + dp(4f)
        canvas.drawText(textoCompras, x, y, pinturaTextoSecundario)
    }

    private fun dibujarEtiquetaEje(canvas: Canvas, texto: String, izquierda: Float, y: Float) {
        val ancho = pinturaTexto.measureText(texto)
        canvas.drawText(
            texto,
            izquierda - ancho - dp(6f),
            y + sp(3f),
            pinturaTexto,
        )
    }

    private fun formatoEje(centavos: Long): String {
        val absoluto = abs(centavos)
        return when {
            absoluto >= 100_000_000L ->
                String.format(Locale.US, "$%.1fM", centavos / 100_000_000.0)
            absoluto >= 1_000_000L ->
                String.format(Locale.US, "$%.1fk", centavos / 100_000.0)
            else -> FormatoVentas.moneda(centavos)
        }
    }

    private fun dp(valor: Float): Float = valor * densidad

    private fun sp(valor: Float): Float =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            valor,
            resources.displayMetrics,
        )
}
