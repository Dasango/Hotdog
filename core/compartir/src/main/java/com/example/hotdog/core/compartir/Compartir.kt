package com.example.hotdog.core.compartir

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.view.View
import androidx.core.content.FileProvider
import java.io.File

object Compartir {

    const val TIPO_CSV = "text/csv"
    const val TIPO_PNG = "image/png"
    const val TIPO_PDF = "application/pdf"

    private const val ANCHO_PAGINA = 595
    private const val ALTO_PAGINA = 842
    private const val MARGEN = 40f
    private const val TAMANO_TITULO = 18f
    private const val TAMANO_TEXTO = 11f
    private const val INTERLINEADO = 1.5f

    fun csv(contexto: Context, nombre: String, filas: List<List<String>>): Uri {
        val texto = filas.joinToString("\r\n") { fila -> fila.joinToString(",") { escaparCsv(it) } }
        val archivo = archivo(contexto, "$nombre.csv")
        archivo.writeText("\uFEFF" + texto, Charsets.UTF_8)
        return uri(contexto, archivo)
    }

    fun imagen(contexto: Context, nombre: String, bitmap: Bitmap): Uri {
        val archivo = archivo(contexto, "$nombre.png")
        archivo.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return uri(contexto, archivo)
    }

    fun bitmapDeVista(vista: View): Bitmap {
        val bitmap = Bitmap.createBitmap(vista.width.coerceAtLeast(1), vista.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val lienzo = Canvas(bitmap)
        lienzo.drawColor(Color.WHITE)
        vista.draw(lienzo)
        return bitmap
    }

    fun pdf(
        contexto: Context,
        nombre: String,
        titulo: String,
        lineas: List<String>,
        imagenes: List<Bitmap> = emptyList(),
    ): Uri {
        val documento = PdfDocument()
        val pincelTitulo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = TAMANO_TITULO
            typeface = Typeface.DEFAULT_BOLD
        }
        val pincelTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = TAMANO_TEXTO }
        val alto = TAMANO_TEXTO * INTERLINEADO
        var numero = 1
        var pagina = documento.startPage(PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, numero).create())
        var y = MARGEN + TAMANO_TITULO
        pagina.canvas.drawText(titulo, MARGEN, y, pincelTitulo)
        y += alto * 2
        fun nuevaPagina() {
            documento.finishPage(pagina)
            numero += 1
            pagina = documento.startPage(PdfDocument.PageInfo.Builder(ANCHO_PAGINA, ALTO_PAGINA, numero).create())
            y = MARGEN + TAMANO_TEXTO
        }
        lineas.forEach { linea ->
            if (y > ALTO_PAGINA - MARGEN) nuevaPagina()
            pagina.canvas.drawText(linea, MARGEN, y, pincelTexto)
            y += alto
        }
        val anchoUtil = ANCHO_PAGINA - MARGEN * 2
        imagenes.forEach { imagen ->
            val altoImagen = imagen.height * anchoUtil / imagen.width
            if (y + altoImagen > ALTO_PAGINA - MARGEN) nuevaPagina()
            val destino = Rect(MARGEN.toInt(), y.toInt(), (MARGEN + anchoUtil).toInt(), (y + altoImagen).toInt())
            pagina.canvas.drawBitmap(imagen, null, destino, null)
            y += altoImagen + alto
        }
        documento.finishPage(pagina)
        val archivo = archivo(contexto, "$nombre.pdf")
        archivo.outputStream().use { documento.writeTo(it) }
        documento.close()
        return uri(contexto, archivo)
    }

    fun abrirMenuCompartir(contexto: Context, uri: Uri, tipo: String, titulo: CharSequence? = null) {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = tipo
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val selector = Intent.createChooser(envio, titulo)
        if (contexto !is android.app.Activity) selector.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        contexto.startActivity(selector)
    }

    private fun escaparCsv(valor: String): String =
        if (valor.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + valor.replace("\"", "\"\"") + "\""
        } else {
            valor
        }

    private fun archivo(contexto: Context, nombre: String): File {
        val carpeta = File(contexto.cacheDir, "compartidos")
        carpeta.mkdirs()
        return File(carpeta, nombre)
    }

    private fun uri(contexto: Context, archivo: File): Uri =
        FileProvider.getUriForFile(contexto, contexto.packageName + ".compartir", archivo)
}
