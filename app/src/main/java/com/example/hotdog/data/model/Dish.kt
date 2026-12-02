package com.example.hotdog.data.model

import com.example.hotdog.R

enum class MenuCategory(val labelRes: Int) {
    STARTERS(R.string.category_starters),
    MAINS(R.string.category_mains),
    DESSERTS(R.string.category_desserts),
    DRINKS(R.string.category_drinks)
}

data class Dish(
    val id: Int,
    val name: String,
    val category: MenuCategory,
    val price: Double,
    val rating: Double,
    val tag: String,
    val isPopular: Boolean,
    var isFavorite: Boolean,
    val imageUrl: String,
    val description: String
)
