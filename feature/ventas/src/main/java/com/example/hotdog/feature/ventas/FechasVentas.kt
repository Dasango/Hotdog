package com.example.hotdog.feature.ventas

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FechasVentas {

    fun ahora(): Long = System.currentTimeMillis()

    fun inicioDia(millis: Long): Long = calendario(millis).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun finDia(millis: Long): Long = calendario(inicioDia(millis)).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        add(Calendar.MILLISECOND, -1)
    }.timeInMillis

    fun inicioMes(millis: Long): Long = calendario(millis).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun finMes(millis: Long): Long = calendario(inicioMes(millis)).apply {
        add(Calendar.MONTH, 1)
        add(Calendar.MILLISECOND, -1)
    }.timeInMillis

    fun sumarDias(millis: Long, dias: Int): Long = calendario(millis).apply {
        add(Calendar.DAY_OF_YEAR, dias)
    }.timeInMillis

    fun sumarMeses(millis: Long, meses: Int): Long = calendario(millis).apply {
        add(Calendar.MONTH, meses)
    }.timeInMillis

    fun anio(millis: Long): Int = calendario(millis).get(Calendar.YEAR)

    fun mes(millis: Long): Int = calendario(millis).get(Calendar.MONTH)

    fun diaDelMes(millis: Long): Int = calendario(millis).get(Calendar.DAY_OF_MONTH)

    fun claveDia(millis: Long): String = formatear(millis, "yyyy-MM-dd")

    fun claveMes(millis: Long): String = formatear(millis, "yyyy-MM")

    fun etiquetaDia(millis: Long): String = formatear(millis, "dd/MM")

    fun etiquetaMes(millis: Long): String = formatear(millis, "MM/yyyy")

    fun fechaCorta(millis: Long): String = formatear(millis, "dd/MM/yyyy")

    fun fechaHora(millis: Long): String = formatear(millis, "dd/MM/yyyy HH:mm")

    fun rangoCorto(desde: Long, hasta: Long): String =
        if (inicioDia(desde) == inicioDia(hasta)) {
            fechaCorta(desde)
        } else {
            "${fechaCorta(desde)} - ${fechaCorta(hasta)}"
        }

    private fun calendario(millis: Long): Calendar =
        Calendar.getInstance().apply { timeInMillis = millis }

    private fun formatear(millis: Long, patron: String): String =
        SimpleDateFormat(patron, Locale.getDefault()).format(Date(millis))
}
