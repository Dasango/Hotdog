package com.example.hotdog.core.data.repository

import com.example.hotdog.core.data.sync.Suscripcion
import com.example.hotdog.core.model.Cliente
import kotlinx.coroutines.flow.Flow

interface ClienteRepository {
    fun observarClientes(negocioId: String): Flow<List<Cliente>>
    suspend fun obtener(id: String): Cliente?
    suspend fun guardar(cliente: Cliente)
    suspend fun desactivar(cliente: Cliente)
    suspend fun sincronizar(negocioId: String)
    fun escucharCambios(negocioId: String, alCambiar: () -> Unit): Suscripcion
}
