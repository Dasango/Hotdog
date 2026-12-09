package com.example.hotdog.core.data.repository

import com.example.hotdog.core.model.Usuario

interface UsuarioRepository {
    suspend fun obtener(id: String): Usuario?
    suspend fun actualizarNombre(id: String, nombre: String)
    suspend fun sincronizar(id: String)
}
