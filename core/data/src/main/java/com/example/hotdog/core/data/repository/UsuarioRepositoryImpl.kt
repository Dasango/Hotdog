package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.UsuarioRemoteDataSource
import com.example.hotdog.core.database.dao.UsuarioDao
import com.example.hotdog.core.model.Usuario

class UsuarioRepositoryImpl(
    private val usuarioDao: UsuarioDao,
    private val remoto: UsuarioRemoteDataSource,
) : UsuarioRepository {

    override suspend fun obtener(id: String): Usuario? = usuarioDao.obtener(id)?.toModel()

    override suspend fun actualizarNombre(id: String, nombre: String) {
        val actual = usuarioDao.obtener(id) ?: return
        val nuevo = actual.copy(nombre = nombre)
        usuarioDao.actualizar(nuevo)
        remoto.guardar(nuevo)
    }

    override suspend fun sincronizar(id: String) {
        remoto.obtener(id)?.let { usuarioDao.guardar(it) }
    }
}
