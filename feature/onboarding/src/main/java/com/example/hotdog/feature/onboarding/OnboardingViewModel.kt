package com.example.hotdog.feature.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as OnboardingDependencias
    private val revision = MutableStateFlow(0)

    private val datos: StateFlow<DatosOnboarding> = revision
        .flatMapLatest {
            flow {
                emit(DatosOnboarding(cargando = true))
                val usuarioId = dependencias.sesion.usuarioId
                if (usuarioId == null) {
                    emit(DatosOnboarding(cargando = false))
                    return@flow
                }
                val usuario = dependencias.usuarioRepository.obtener(usuarioId)
                emitAll(
                    combine(
                        dependencias.negocioRepository.observarNegociosDeUsuario(usuarioId),
                        dependencias.negocioRepository.observarMembresiasDeUsuario(usuarioId),
                    ) { negocios, membresias ->
                        val roles = membresias.associate { it.negocioId to it.rol }
                        DatosOnboarding(
                            cargando = false,
                            nombreUsuario = usuario?.nombre,
                            negocios = negocios.mapNotNull { negocio ->
                                roles[negocio.id]?.let { rol ->
                                    NegocioOnboarding(
                                        id = negocio.id,
                                        nombre = negocio.nombre,
                                        rol = rol,
                                    )
                                }
                            },
                        )
                    }
                )
            }.catch {
                emit(
                    DatosOnboarding(
                        cargando = false,
                        mensajeError = getApplication<Application>().getString(R.string.onboarding_error_carga),
                    )
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DatosOnboarding(cargando = true))

    val estado: StateFlow<OnboardingEstado> = datos
        .map { datos ->
            val ultimoNegocioId = dependencias.sesion.ultimoNegocioId
            OnboardingEstado(
                cargando = datos.cargando,
                nombreUsuario = datos.nombreUsuario,
                negocios = datos.negocios.map { negocio ->
                    negocio.copy(esUltimoUsado = negocio.id == ultimoNegocioId)
                },
                mensajeError = datos.mensajeError,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OnboardingEstado())

    fun recargar() {
        revision.update { it + 1 }
    }

    fun crearNegocio(nombre: String, resultado: (Int?) -> Unit) {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) {
            resultado(R.string.onboarding_nombre_vacio)
            return
        }
        if (dependencias.sesion.usuarioId == null) {
            resultado(R.string.onboarding_sin_sesion)
            return
        }
        viewModelScope.launch {
            val error = try {
                if (dependencias.crearNegocio(limpio) == null) R.string.onboarding_error_crear else null
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.onboarding_error_crear
            }
            resultado(error)
        }
    }

    private data class DatosOnboarding(
        val cargando: Boolean = false,
        val nombreUsuario: String? = null,
        val negocios: List<NegocioOnboarding> = emptyList(),
        val mensajeError: String? = null,
    )
}
