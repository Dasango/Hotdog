package com.hotdogs.app.data.local.entities

import androidx.room3.*

@Entity(
    tableName = "categorias",
    foreignKeys = [
        ForeignKey(
            entity = Negocio::class,
            parentColumns = ["id"],
            childColumns = ["negocioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("negocioId")]
)
data class Categoria(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),

    val negocioId: String,
    val nombre: String,
    val orden: Int = 0,
    val activa: Boolean = true
)