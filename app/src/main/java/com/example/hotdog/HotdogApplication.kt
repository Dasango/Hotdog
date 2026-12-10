package com.example.hotdog

import android.app.Application
import com.example.hotdog.core.domain.IniciarSesion
import com.example.hotdog.core.domain.RegistrarUsuario
import com.example.hotdog.feature.auth.AuthDependencias

class HotdogApplication : Application(), AuthDependencias {

    lateinit var container: AppContainer
        private set

    override val iniciarSesion: IniciarSesion
        get() = container.iniciarSesion

    override val registrarUsuario: RegistrarUsuario
        get() = container.registrarUsuario

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
