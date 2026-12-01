package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "membresias",
    primaryKeys = ["usuarioId", "negocioId"],
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Negocio::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("usuarioId"),
        Index("negocioId")
    ]
)
data class Membresia(
    val usuarioId: String,
    val negocioId: String,
    val rol: String, // DUENO, CAJERO, COCINERO
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)