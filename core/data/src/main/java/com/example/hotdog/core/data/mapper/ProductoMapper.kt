package com.example.hotdog.core.data.mapper

import com.example.hotdog.core.database.entity.ProductoEntity
import com.example.hotdog.core.model.Producto
import com.google.firebase.firestore.DocumentSnapshot

fun ProductoEntity.toModel(): Producto =
    Producto(
        id = id,
        categoriaId = categoriaId,
        nombre = nombre,
        precioCentavos = precioCentavos,
        foto = foto,
        visibleEnMenu = visibleEnMenu,
        activo = activo,
    )

fun Producto.toEntity(): ProductoEntity =
    ProductoEntity(
        id = id,
        categoriaId = categoriaId,
        nombre = nombre,
        precioCentavos = precioCentavos,
        foto = foto,
        visibleEnMenu = visibleEnMenu,
        activo = activo,
    )

fun Producto.toMap(): Map<String, Any?> =
    mapOf(
        "id" to id,
        "categoriaId" to categoriaId,
        "nombre" to nombre,
        "precioCentavos" to precioCentavos,
        "foto" to foto,
        "visibleEnMenu" to visibleEnMenu,
        "activo" to activo,
    )

fun DocumentSnapshot.toProducto(): Producto =
    Producto(
        id = getString("id") ?: id,
        categoriaId = getString("categoriaId") ?: "",
        nombre = getString("nombre") ?: "",
        precioCentavos = getLong("precioCentavos") ?: 0L,
        foto = getString("foto"),
        visibleEnMenu = getBoolean("visibleEnMenu") ?: false,
        activo = getBoolean("activo") ?: true,
    )
