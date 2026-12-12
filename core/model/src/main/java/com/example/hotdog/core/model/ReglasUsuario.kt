package com.example.hotdog.core.model

object ReglasUsuario {
    const val PASSWORD_MINIMO = 6

    fun passwordValida(password: String): Boolean = password.length >= PASSWORD_MINIMO
}
