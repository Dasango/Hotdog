package com.example.hotdog.feature.auth

import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario

interface AuthDependencias {
    val iniciarSesion: IniciarSesion
    val registrarUsuario: RegistrarUsuario
}