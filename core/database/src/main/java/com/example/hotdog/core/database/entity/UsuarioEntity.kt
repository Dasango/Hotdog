package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["nombre"], unique = true)],
)
data class UsuarioEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val passwordHash: String,
    val passwordSalt: String,
    val creadoEn: Long = System.currentTimeMillis(),
)
