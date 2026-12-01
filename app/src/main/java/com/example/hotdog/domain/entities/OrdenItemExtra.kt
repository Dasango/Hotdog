package com.example.hotdog.domain.entities

import androidx.room3.*
import java.util.UUID

@Entity(
    tableName = "orden_item_extras",
    foreignKeys = [
        ForeignKey(
            entity = OrdenItem::class,
            parentColumns = ["id"],
            childColumns = ["ordenItemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Extra::class,
            parentColumns = ["id"],
            childColumns = ["extraId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("ordenItemId"),
        Index("extraId")
    ]
)
data class OrdenItemExtra(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val ordenItemId: String,
    val extraId: String,
    val nombre: String,
    val precioExtra: Long,
    val cantidad: Int
)