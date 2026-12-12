package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.NegocioRemoteDataSource
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.database.dao.InvitacionDao
import com.example.hotdog.core.database.dao.MembresiaDao
import com.example.hotdog.core.database.dao.NegocioDao
import com.example.hotdog.core.database.dao.UsuarioDao
import com.example.hotdog.core.model.Invitacion
import com.example.hotdog.core.model.Membresia
import com.example.hotdog.core.model.Negocio
import com.example.hotdog.core.model.Rol
import com.example.hotdog.core.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class NegocioRepositoryImpl(
    private val negocioDao: NegocioDao,
    private val membresiaDao: MembresiaDao,
    private val invitacionDao: InvitacionDao,
    private val usuarioDao: UsuarioDao,
    private val remoto: NegocioRemoteDataSource,
    private val usuarioRemoto: UsuarioRemoteDataSource,
) : NegocioRepository {

    override fun observarNegociosDeUsuario(usuarioId: String): Flow<List<Negocio>> =
        negocioDao.observarDeUsuario(usuarioId).map { lista -> lista.map { it.toModel() } }

    override fun observarMembresiasDeUsuario(usuarioId: String): Flow<List<Membresia>> =
        membresiaDao.observarDeUsuario(usuarioId).map { lista -> lista.map { it.toModel() } }

    override fun observarEquipo(negocioId: String): Flow<List<Usuario>> =
        membresiaDao.observarEquipo(negocioId).map { lista -> lista.map { it.toModel() } }

    override fun observarInvitaciones(negocioId: String): Flow<List<Invitacion>> =
        invitacionDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtenerNegocio(id: String): Negocio? = negocioDao.obtener(id)?.toModel()

    override suspend fun obtenerMembresia(usuarioId: String, negocioId: String): Membresia? =
        membresiaDao.obtener(usuarioId, negocioId)?.toModel()

    override suspend fun crearNegocio(nombre: String, logo: String?, duenoId: String): Negocio {
        val negocio = Negocio(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            logo = logo,
            creadoEn = System.currentTimeMillis(),
        )
        val membresia = Membresia(usuarioId = duenoId, negocioId = negocio.id, rol = Rol.DUENO)
        negocioDao.guardar(negocio.toEntity())
        membresiaDao.guardar(membresia.toEntity())
        remoto.guardarNegocio(negocio)
        remoto.guardarMembresia(membresia)
        return negocio
    }

    override suspend fun actualizarNegocio(negocio: Negocio) {
        negocioDao.guardar(negocio.toEntity())
        remoto.guardarNegocio(negocio)
    }

    override suspend fun cambiarRol(usuarioId: String, negocioId: String, rol: String) {
        val membresia = Membresia(usuarioId = usuarioId, negocioId = negocioId, rol = Rol.normalizar(rol))
        membresiaDao.guardar(membresia.toEntity())
        remoto.guardarMembresia(membresia)
    }

    override suspend fun desactivarMiembro(usuarioId: String, negocioId: String) {
        val actual = membresiaDao.obtener(usuarioId, negocioId)?.toModel() ?: return
        val inactiva = actual.copy(activo = false)
        membresiaDao.guardar(inactiva.toEntity())
        remoto.guardarMembresia(inactiva)
    }

    override suspend fun desactivarNegocio(negocio: Negocio) {
        actualizarNegocio(negocio.copy(activo = false))
    }

    override suspend fun crearInvitacion(negocioId: String, rol: String, duracionMillis: Long): Invitacion {
        val invitacion = Invitacion(
            codigo = generarCodigo(),
            negocioId = negocioId,
            rol = Rol.normalizar(rol),
            expira = System.currentTimeMillis() + duracionMillis,
        )
        invitacionDao.insertar(invitacion.toEntity())
        remoto.guardarInvitacion(invitacion)
        return invitacion
    }

    override suspend fun usarInvitacion(codigo: String, usuarioId: String): Membresia? {
        val invitacion = remoto.obtenerInvitacion(codigo) ?: return null
        if (invitacion.usada || invitacion.expira < System.currentTimeMillis()) return null
        val negocio = remoto.obtenerNegocio(invitacion.negocioId) ?: return null
        val usada = invitacion.copy(usada = true)
        val membresia = Membresia(usuarioId = usuarioId, negocioId = negocio.id, rol = invitacion.rol)
        negocioDao.guardar(negocio.toEntity())
        invitacionDao.guardarTodos(listOf(usada.toEntity()))
        membresiaDao.guardar(membresia.toEntity())
        remoto.guardarInvitacion(usada)
        remoto.guardarMembresia(membresia)
        return membresia
    }

    override suspend fun sincronizarMembresias(usuarioId: String) {
        val membresias = remoto.membresiasDeUsuario(usuarioId)
        val negocios = membresias.mapNotNull { remoto.obtenerNegocio(it.negocioId) }
        negocioDao.guardarTodos(negocios.map { it.toEntity() })
        val idsNegocios = negocios.map { it.id }.toSet()
        membresiaDao.guardarTodos(membresias.filter { it.negocioId in idsNegocios }.map { it.toEntity() })
    }

    override suspend fun sincronizar(negocioId: String) {
        val negocio = remoto.obtenerNegocio(negocioId) ?: return
        negocioDao.guardar(negocio.toEntity())
        val membresias = remoto.membresiasDeNegocio(negocioId)
        val usuarios = membresias.mapNotNull { usuarioRemoto.obtener(it.usuarioId) }
        usuarios.forEach { usuarioDao.guardar(it) }
        val idsUsuarios = usuarios.map { it.id }.toSet()
        membresiaDao.guardarTodos(membresias.filter { it.usuarioId in idsUsuarios }.map { it.toEntity() })
        invitacionDao.guardarTodos(remoto.invitacionesDeNegocio(negocioId).map { it.toEntity() })
    }

    override suspend fun migrarRolesAntiguos(negocioId: String) {
        remoto.migrarRolesAntiguos(negocioId)
    }

    override fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion =
        remoto.escucharEquipo(negocioId, alCambiar)

    private fun generarCodigo(): String {
        val letras = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "HD-" + (1..4).map { letras.random() }.joinToString("")
    }
}
