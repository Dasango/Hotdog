package com.example.hotdog

import android.app.Application
import android.content.Context
import android.content.Intent
import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.core.domain.TieneNegocios
import com.example.hotdog.feature.auth.AuthDependencias
import com.example.hotdog.feature.auth.AuthNavegacion
import com.example.hotdog.feature.negocio.QueHacerActivity

class HotdogApplication : Application(), AuthDependencias, AuthNavegacion {

    lateinit var container: AppContainer
        private set

    override val haySesion: Boolean
        get() = container.session.haySesion

    override val iniciarSesion: IniciarSesion
        get() = container.iniciarSesion

    override val registrarUsuario: RegistrarUsuario
        get() = container.registrarUsuario

    override val tieneNegocios: TieneNegocios
        get() = container.tieneNegocios

    override fun intentMenuPrincipal(contexto: Context): Intent =
        Intent(contexto, MainActivity::class.java)

    override fun intentQueHacer(contexto: Context): Intent =
        Intent(contexto, QueHacerActivity::class.java)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}