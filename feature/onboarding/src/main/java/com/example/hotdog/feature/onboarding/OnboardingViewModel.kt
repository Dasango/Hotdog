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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModel(application: Application) : AndroidViewModel(application) {

    private val dependencias = application as OnboardingDependencias
    private val revision = MutableStateFlow(0)
    private val cambiandoNegocio = MutableStateFlow(false)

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

    val estado: StateFlow<OnboardingEstado> = combine(
        datos,
        dependencias.sesion.negocioActivo,
        dependencias.sesion.rolActivo,
        cambiandoNegocio,
    ) { datos, negocioActivoId, rolActivo, cambiando ->
        val ultimoNegocioId = dependencias.sesion.ultimoNegocioId
        OnboardingEstado(
            cargando = datos.cargando,
            nombreUsuario = datos.nombreUsuario,
            negocios = datos.negocios.map { negocio ->
                negocio.copy(esUltimoUsado = negocio.id == ultimoNegocioId)
            },
            negocioActivoId = negocioActivoId,
            rolActivo = rolActivo,
            cambiandoNegocio = cambiando,
            mensajeError = datos.mensajeError,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OnboardingEstado())

    fun recargar() {
        revision.update { it + 1 }
    }

    fun entrar(negocioId: String, resultado: (Int?) -> Unit) {
        if (cambiandoNegocio.value) return
        cambiandoNegocio.value = true
        viewModelScope.launch {
            val error = try {
                if (dependencias.cambiarNegocio(negocioId)) null
                else R.string.onboarding_error_entrar
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.onboarding_error_entrar
            } finally {
                cambiandoNegocio.value = false
            }
            resultado(error)
        }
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

    fun unirseConCodigo(codigo: String, resultado: (Int?) -> Unit) {
        val normalizado = codigo.trim().uppercase()
        if (!FORMATO_CODIGO.matches(normalizado)) {
            resultado(R.string.onboarding_codigo_formato)
            return
        }
        val usuarioId = dependencias.sesion.usuarioId
        if (usuarioId == null) {
            resultado(R.string.onboarding_sin_sesion)
            return
        }
        viewModelScope.launch {
            val error = try {
                unirse(usuarioId, normalizado)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                R.string.onboarding_error_unirse
            }
            resultado(error)
        }
    }

    fun cerrarSesion() {
        dependencias.sesion.cerrarSesion()
    }

    private suspend fun unirse(usuarioId: String, codigo: String): Int? {
        sincronizarMembresias(usuarioId)
        val membresiasPrevias = dependencias.negocioRepository
            .observarMembresiasDeUsuario(usuarioId)
            .first()
        val negocioActivoPrevio = dependencias.sesion.negocioActivoId
        val membresia = dependencias.unirseConCodigo(codigo)
            ?: return R.string.onboarding_codigo_invalido
        val membresiaPrevia = membresiasPrevias.firstOrNull { it.negocioId == membresia.negocioId }
        if (membresiaPrevia == null) return null

        try {
            if (membresiaPrevia.rol != membresia.rol) {
                dependencias.negocioRepository.cambiarRol(
                    usuarioId = usuarioId,
                    negocioId = membresia.negocioId,
                    rol = membresiaPrevia.rol,
                )
            }
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
        }
        restaurarNegocioActivo(negocioActivoPrevio)
        return R.string.onboarding_codigo_ya_miembro
    }

    private suspend fun sincronizarMembresias(usuarioId: String) {
        try {
            dependencias.negocioRepository.sincronizarMembresias(usuarioId)
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: Exception) {
        }
    }

    private suspend fun restaurarNegocioActivo(negocioId: String?) {
        val restaurado = if (negocioId != null) {
            try {
                dependencias.cambiarNegocio(negocioId)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        if (!restaurado) dependencias.sesion.salirDelNegocio()
    }

    private data class DatosOnboarding(
        val cargando: Boolean = false,
        val nombreUsuario: String? = null,
        val negocios: List<NegocioOnboarding> = emptyList(),
        val mensajeError: String? = null,
    )

    private companion object {
        val FORMATO_CODIGO = Regex("^HD-[A-Z0-9]{4}$")
    }
}
