package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.data.security.PasswordHasher
import com.example.hotdog.core.database.dao.UsuarioDao
import com.example.hotdog.core.database.entity.UsuarioEntity
import com.example.hotdog.core.model.ReglasUsuario
import com.example.hotdog.core.model.Usuario
import java.util.UUID

class UsuarioRepositoryImpl(
    private val usuarioDao: UsuarioDao,
    private val remoto: UsuarioRemoteDataSource,
) : UsuarioRepository {

    override suspend fun obtener(id: String): Usuario? = usuarioDao.obtener(id)?.toModel()

    override suspend fun registrar(nombre: String, password: String): Usuario? {
        val limpio = nombre.trim()
        if (limpio.isEmpty() || !ReglasUsuario.passwordValida(password)) return null
        if (usuarioDao.obtenerPorNombre(limpio) != null) return null
        if (runCatching { remoto.buscarPorNombre(limpio) }.getOrNull() != null) return null
        val salt = PasswordHasher.generarSalt()
        val usuario = UsuarioEntity(
            id = UUID.randomUUID().toString(),
            nombre = limpio,
            passwordHash = PasswordHasher.hash(password, salt),
            passwordSalt = salt,
            creadoEn = System.currentTimeMillis(),
        )
        usuarioDao.insertar(usuario)
        remoto.guardar(usuario)
        return usuario.toModel()
    }

    override suspend fun iniciarSesion(nombre: String, password: String): Usuario? {
        val limpio = nombre.trim()
        val remotoEncontrado = runCatching { remoto.buscarPorNombre(limpio) }.getOrNull()
        if (remotoEncontrado != null) usuarioDao.guardar(remotoEncontrado)
        val usuario = remotoEncontrado ?: usuarioDao.obtenerPorNombre(limpio) ?: return null
        val valido = PasswordHasher.verificar(password, usuario.passwordSalt, usuario.passwordHash)
        return if (valido) usuario.toModel() else null
    }

    override suspend fun cambiarPassword(id: String, actual: String, nueva: String): Boolean {
        val usuario = usuarioDao.obtener(id) ?: return false
        if (!ReglasUsuario.passwordValida(nueva)) return false
        if (!PasswordHasher.verificar(actual, usuario.passwordSalt, usuario.passwordHash)) return false
        val salt = PasswordHasher.generarSalt()
        val nuevo = usuario.copy(passwordHash = PasswordHasher.hash(nueva, salt), passwordSalt = salt)
        usuarioDao.actualizar(nuevo)
        remoto.guardar(nuevo)
        return true
    }

    override suspend fun actualizarNombre(id: String, nombre: String): Boolean {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return false
        val actual = usuarioDao.obtener(id) ?: return false
        if (actual.nombre == limpio) return true
        val local = usuarioDao.obtenerPorNombre(limpio)
        if (local != null && local.id != id) return false
        val remotoEncontrado = runCatching { remoto.buscarPorNombre(limpio) }.getOrElse { return false }
        if (remotoEncontrado != null && remotoEncontrado.id != id) return false
        val nuevo = actual.copy(nombre = limpio)
        usuarioDao.actualizar(nuevo)
        remoto.guardar(nuevo)
        return true
    }

    override suspend fun sincronizar(id: String) {
        remoto.obtener(id)?.let { usuarioDao.guardar(it) }
    }
}
