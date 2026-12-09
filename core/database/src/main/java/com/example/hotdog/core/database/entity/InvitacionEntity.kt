package com.example.hotdog.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "invitaciones",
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
data class InvitacionEntity(
    @PrimaryKey val codigo: String,
    val negocioId: String,
    val rol: String,
    val expira: Long,
    val usada: Boolean = false,
)
