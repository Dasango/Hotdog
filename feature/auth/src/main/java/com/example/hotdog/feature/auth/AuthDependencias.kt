package com.example.hotdog.feature.auth

import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.core.domain.TieneNegocios

interface AuthDependencias {
    val haySesion: Boolean
    val iniciarSesion: IniciarSesion
    val registrarUsuario: RegistrarUsuario
    val tieneNegocios: TieneNegocios
}