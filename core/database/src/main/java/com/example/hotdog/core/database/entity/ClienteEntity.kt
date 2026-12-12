package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "clientes",
    foreignKeys = [
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("negocioId")],
)
data class ClienteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val nombre: String,
    val telefono: String? = null,
    val creadoPor: String,
    val creadoEn: Long = System.currentTimeMillis(),
    val activo: Boolean = true,
)
