package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(tableName = "negocios")
data class Negocio(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val nombre: String,
    val logo: String? = null,
    val direccion: String? = null,
    val telefono: String? = null,
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)