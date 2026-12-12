package com.example.hotdog.core.data.repository

import com.example.hotdog.core.model.Usuario

interface UsuarioRepository {
    suspend fun obtener(id: String): Usuario?
    suspend fun registrar(nombre: String, password: String): Usuario?
    suspend fun iniciarSesion(nombre: String, password: String): Usuario?
    suspend fun cambiarPassword(id: String, actual: String, nueva: String): Boolean
    suspend fun actualizarNombre(id: String, nombre: String): Boolean
    suspend fun sincronizar(id: String)
}
