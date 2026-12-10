package com.example.hotdog.core.model

object Rol {
    const val DUENO = "dueno"
    const val TRABAJADOR = "trabajador"

    fun normalizar(valor: String?): String = if (valor == DUENO) DUENO else TRABAJADOR
}
