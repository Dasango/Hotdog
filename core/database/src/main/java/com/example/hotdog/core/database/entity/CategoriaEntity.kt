package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "categorias",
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
data class CategoriaEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val negocioId: String,
    val nombre: String,
    val orden: Int = 0,
    val activo: Boolean = true,
)
