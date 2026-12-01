package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(tableName = "negocios")
data class Negocio(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val nombre: String,
    val logo: String? = null,
    val direccion: String? = null,
    val telefono: String? = null,
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)