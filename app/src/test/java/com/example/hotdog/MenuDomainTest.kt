package com.example.hotdog

import com.example.hotdog.data.model.Dish
import com.example.hotdog.data.model.MenuCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuDomainTest {

    @Test
    fun menuCategories_hasExpectedCount() {
        assertEquals(4, MenuCategory.entries.size)
        assertEquals(MenuCategory.MAINS, MenuCategory.entries[1])
    }

    @Test
    fun dishFavorite_updatesCorrectly() {
        val dish = Dish(
            id = 1,
            name = "Ensalada César Gourmet",
            category = MenuCategory.MAINS,
            price = 12.50,
            rating = 4.8,
            tag = "Saludable",
            isPopular = true,
            isFavorite = false,
            imageUrl = "",
            description = "Descripción"
        )

        assertFalse(dish.isFavorite)
        dish.isFavorite = true
        assertTrue(dish.isFavorite)
    }
}
