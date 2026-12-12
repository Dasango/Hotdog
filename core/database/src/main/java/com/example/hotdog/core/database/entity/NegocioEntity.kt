package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(tableName = "negocios")
data class NegocioEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val logo: String? = null,
    val creadoEn: Long = System.currentTimeMillis(),
    val activo: Boolean = true,
)
