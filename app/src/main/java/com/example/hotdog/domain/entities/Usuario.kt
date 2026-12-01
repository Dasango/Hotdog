package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["email"], unique = true)]
)
data class Usuario(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val nombre: String,
    val email: String,
    val passwordHash: String,
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)