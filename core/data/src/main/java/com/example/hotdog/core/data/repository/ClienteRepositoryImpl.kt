package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.mapper.toEntity
import com.example.hotdog.core.data.mapper.toModel
import com.example.hotdog.core.data.remote.ClienteRemoteDataSource
import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.database.dao.ClienteDao
import com.example.hotdog.core.model.Cliente
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClienteRepositoryImpl(
    private val clienteDao: ClienteDao,
    private val remoto: ClienteRemoteDataSource,
) : ClienteRepository {

    override fun observarClientes(negocioId: String): Flow<List<Cliente>> =
        clienteDao.observarDeNegocio(negocioId).map { lista -> lista.map { it.toModel() } }

    override suspend fun obtener(id: String): Cliente? = clienteDao.obtener(id)?.toModel()

    override suspend fun guardar(cliente: Cliente) {
        clienteDao.guardar(cliente.toEntity())
        remoto.guardar(cliente)
    }

    override suspend fun desactivar(cliente: Cliente) {
        guardar(cliente.copy(activo = false))
    }

    override suspend fun sincronizar(negocioId: String) {
        clienteDao.guardarTodos(remoto.obtenerTodos(negocioId).map { it.toEntity() })
    }

    override fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion =
        remoto.escucharCambios(negocioId, alCambiar)
}
