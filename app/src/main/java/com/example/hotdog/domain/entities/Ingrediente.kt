package com.hotdogs.app.data.local.entities

import androidx.room3.*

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
    val id: String = java.util.UUID.randomUUID().toString(),

    val negocioId: String,
    val nombre: String,
    val unidad: String, // UNIDAD, GRAMOS, KG, ML, LITROS
    val cantidad: Double,
    val alertaMinima: Double,
    val activo: Boolean = true
)