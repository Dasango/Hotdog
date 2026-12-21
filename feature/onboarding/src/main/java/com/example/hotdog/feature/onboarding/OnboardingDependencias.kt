package com.example.hotdog.feature.onboarding

import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.UsuarioRepository
import com.example.hotdog.core.data.session.SessionManager
import com.example.hotdog.core.domain.CambiarNegocio
import com.example.hotdog.core.domain.CrearNegocio
import com.example.hotdog.core.domain.UnirseConCodigo

interface OnboardingDependencias {
    val sesion: SessionManager
    val usuarioRepository: UsuarioRepository
    val negocioRepository: NegocioRepository
    val crearNegocio: CrearNegocio
    val unirseConCodigo: UnirseConCodigo
    val cambiarNegocio: CambiarNegocio
}
