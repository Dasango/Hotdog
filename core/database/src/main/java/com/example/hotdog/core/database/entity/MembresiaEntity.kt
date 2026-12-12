package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "membresias",
    primaryKeys = ["usuarioId", "negocioId"],
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = NegocioEntity::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("negocioId")],
)
data class MembresiaEntity(
    val usuarioId: String,
    val negocioId: String,
    val rol: String,
    val activo: Boolean = true,
)
