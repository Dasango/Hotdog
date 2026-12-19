package com.example.hotdog.feature.ajustes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class AjustesViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as AjustesDependencias
    private val revision = MutableStateFlow(0)
    private val modoGestion = MutableStateFlow(false)

    fun recargar() {
        revision.update { it + 1 }
    }

    fun establecerModoGestion(esGestion: Boolean) {
        modoGestion.value = esGestion
    }

    val estado: StateFlow<AjustesEstado> = combine(
        dependencias.sesion.negocioActivo,
        dependencias.sesion.rolActivo,
        revision,
        modoGestion,
    ) { negocioId, rol, _, gestion ->
        AjustesSesion(negocioId, rol, gestion)
    }.flatMapLatest { sesion ->
        flow {
            emit(
                AjustesEstado(
                    hayNegocio = sesion.negocioId != null,
                    rol = sesion.rol,
                    modoGestion = sesion.modoGestion,
                    cargando = true,
                )
            )
            val usuario = dependencias.sesion.usuarioId?.let {
                dependencias.usuarioRepository.obtener(it)
            }
            val negocio = sesion.negocioId?.let {
                dependencias.negocioRepository.obtenerNegocio(it)
            }
            val alertas = sesion.negocioId?.let { id ->
                dependencias.stockRepository.observarAlertas(id)
                    .map { lista -> lista.isNotEmpty() }
            } ?: flowOf(false)
            emitAll(
                alertasState(alertas, usuario?.nombre, negocio?.nombre, sesion)
            )
        }.catch {
            emit(
                AjustesEstado(
                    hayNegocio = sesion.negocioId != null,
                    rol = sesion.rol,
                    modoGestion = sesion.modoGestion,
                    mensajeError = getApplication<Application>().getString(R.string.ajustes_error_carga),
                )
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AjustesEstado(cargando = true))

    private fun alertasState(
        alertas: kotlinx.coroutines.flow.Flow<Boolean>,
        nombreUsuario: String?,
        nombreNegocio: String?,
        sesion: AjustesSesion,
    ): kotlinx.coroutines.flow.Flow<AjustesEstado> = alertas.map { hayAlertas ->
        AjustesEstado(
            hayNegocio = sesion.negocioId != null,
            nombreUsuario = nombreUsuario,
            nombreNegocio = nombreNegocio,
            rol = sesion.rol,
            modoGestion = sesion.modoGestion,
            hayAlertasInventario = hayAlertas,
        )
    }

    private data class AjustesSesion(
        val negocioId: String?,
        val rol: String?,
        val modoGestion: Boolean,
    )
}
