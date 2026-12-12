package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Invitacion
import com.example.hotdog.core.model.Membresia
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Usuario
import kotlinx.coroutines.flow.Flow

interface NegocioRepository {
    fun observarNegociosDeUsuario(usuarioId: String): Flow<List<Negocio>>
    fun observarMembresiasDeUsuario(usuarioId: String): Flow<List<Membresia>>
    fun observarEquipo(negocioId: String): Flow<List<Usuario>>
    fun observarInvitaciones(negocioId: String): Flow<List<Invitacion>>
    suspend fun obtenerNegocio(id: String): Negocio?
    suspend fun obtenerMembresia(usuarioId: String, negocioId: String): Membresia?
    suspend fun crearNegocio(nombre: String, logo: String?, duenoId: String): Negocio
    suspend fun actualizarNegocio(negocio: Negocio)
    suspend fun cambiarRol(usuarioId: String, negocioId: String, rol: String)
    suspend fun desactivarMiembro(usuarioId: String, negocioId: String)
    suspend fun desactivarNegocio(negocio: Negocio)
    suspend fun crearInvitacion(negocioId: String, rol: String, duracionMillis: Long): Invitacion
    suspend fun usarInvitacion(codigo: String, usuarioId: String): Membresia?
    suspend fun sincronizarMembresias(usuarioId: String)
    suspend fun sincronizar(negocioId: String)
    suspend fun migrarRolesAntiguos(negocioId: String)
    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion
}
