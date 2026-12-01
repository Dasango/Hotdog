package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["email"], unique = true)]
)
data class Usuario(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val nombre: String,
    val email: String,
    val passwordHash: String,
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)