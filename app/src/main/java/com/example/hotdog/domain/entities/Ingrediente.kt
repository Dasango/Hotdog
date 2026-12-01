package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "ingredientes",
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
data class Ingrediente(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val negocioId: String,
    val nombre: String,
    val unidad: String, // UNIDAD, GRAMOS, KG, ML, LITROS
    val cantidad: Double,
    val alertaMinima: Double,
    val activo: Boolean = true
)