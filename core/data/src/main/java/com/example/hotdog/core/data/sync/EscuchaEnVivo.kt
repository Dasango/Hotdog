package com.example.hotdog.core.data.sync

import com.example.hotdog.core.data.repository.CatalogoRepository
import com.example.hotdog.core.data.repository.ClienteRepository
import com.example.hotdog.core.data.repository.NegocioRepository
import com.example.hotdog.core.data.repository.OrdenRepository
import com.example.hotdog.core.data.repository.StockRepository
import com.example.hotdog.core.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class EscuchaEnVivo(
    private val negocioRepository: NegocioRepository,
    private val catalogoRepository: CatalogoRepository,
    private val stockRepository: StockRepository,
    private val ordenRepository: OrdenRepository,
    private val clienteRepository: ClienteRepository,
    private val session: SessionManager,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var negocioActual: String? = null
    private var tarea: Job? = null
    private var suscripciones: List<Suscripcion> = emptyList()

    @Synchronized
    fun cambiarNegocio(negocioId: String?) {
        if (negocioId == negocioActual) return
        detener()
        negocioActual = negocioId
        if (negocioId != null && !negocioId.startsWith(PREFIJO_LOCAL)) {
            tarea = scope.launch { iniciar(negocioId) }
        }
    }

    @Synchronized
    fun detener() {
        tarea?.cancel()
        tarea = null
        suscripciones.forEach { it.cancelar() }
        suscripciones = emptyList()
        negocioActual = null
    }

    private suspend fun iniciar(negocioId: String) = coroutineScope {
        runCatching {
            stockRepository.sincronizar(negocioId)
            catalogoRepository.sincronizar(negocioId)
        }
        val base = Channel<Unit>(Channel.CONFLATED)
        val equipo = Channel<Unit>(Channel.CONFLATED)
        val nuevas = listOf(
            stockRepository.escucharCambios(negocioId) { base.trySend(Unit) },
            catalogoRepository.escucharCambios(negocioId) { base.trySend(Unit) },
            clienteRepository.escucharCambios(negocioId) { base.trySend(Unit) },
            negocioRepository.escucharCambios(negocioId) { equipo.trySend(Unit) },
            ordenRepository.escucharCambios(negocioId),
        )
        val aceptadas = synchronized(this@EscuchaEnVivo) {
            val vigente = isActive && negocioActual == negocioId
            if (vigente) suscripciones = nuevas
            vigente
        }
        if (!aceptadas) {
            nuevas.forEach { it.cancelar() }
            return@coroutineScope
        }
        launch {
            base.consumeEach {
                runCatching { stockRepository.sincronizar(negocioId) }
                runCatching { catalogoRepository.sincronizar(negocioId) }
                runCatching { clienteRepository.sincronizar(negocioId) }
            }
        }
        launch {
            equipo.consumeEach {
                runCatching { negocioRepository.sincronizar(negocioId) }
                runCatching { actualizarRol(negocioId) }
            }
        }
    }

    private suspend fun actualizarRol(negocioId: String) {
        val usuarioId = session.usuarioId ?: return
        if (session.negocioActivoId != negocioId) return
        val membresia = negocioRepository.obtenerMembresia(usuarioId, negocioId) ?: return
        if (membresia.activo) session.actualizarRol(membresia.rol) else session.salirDelNegocio()
    }

    companion object {
        const val PREFIJO_LOCAL = "local-"
    }
}
