package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "metodos_pago",
    foreignKeys = [
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["negocioId", "nombre"], unique = true)],
)
data class MetodoPagoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val nombre: String,
    val activo: Boolean = true,
)
