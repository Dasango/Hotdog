package com.example.hotdog.data

import android.content.Context
import com.example.hotdog.R
import com.example.hotdog.data.model.Dish
import com.example.hotdog.data.model.MenuCategory

object MenuData {

    fun createSampleDishes(context: Context): MutableList<Dish> = mutableListOf(
        Dish(
            id = 1,
            name = context.getString(R.string.dish_caesar_name),
            category = MenuCategory.MAINS,
            price = 12.50,
            rating = 4.8,
            tag = context.getString(R.string.dish_caesar_tag),
            isPopular = true,
            isFavorite = true,
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_caesar_desc)
        ),
        Dish(
            id = 2,
            name = context.getString(R.string.dish_pizza_name),
            category = MenuCategory.MAINS,
            price = 15.00,
            rating = 4.9,
            tag = context.getString(R.string.dish_pizza_tag),
            isPopular = false,
            isFavorite = false,
            imageUrl = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_pizza_desc)
        ),
        Dish(
            id = 3,
            name = context.getString(R.string.dish_salmon_name),
            category = MenuCategory.MAINS,
            price = 18.90,
            rating = 4.9,
            tag = context.getString(R.string.dish_salmon_tag),
            isPopular = false,
            isFavorite = true,
            imageUrl = "https://images.unsplash.com/photo-1467003909585-2f8a72700288?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_salmon_desc)
        ),
        Dish(
            id = 4,
            name = context.getString(R.string.dish_burger_name),
            category = MenuCategory.MAINS,
            price = 13.75,
            rating = 4.7,
            tag = context.getString(R.string.dish_burger_tag),
            isPopular = true,
            isFavorite = false,
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_burger_desc)
        ),
        Dish(
            id = 5,
            name = context.getString(R.string.dish_bruschetta_name),
            category = MenuCategory.STARTERS,
            price = 7.50,
            rating = 4.7,
            tag = context.getString(R.string.dish_bruschetta_tag),
            isPopular = false,
            isFavorite = false,
            imageUrl = "https://images.unsplash.com/photo-1572695157366-5e585ab2b69f?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_bruschetta_desc)
        ),
        Dish(
            id = 6,
            name = context.getString(R.string.dish_tacos_name),
            category = MenuCategory.STARTERS,
            price = 9.25,
            rating = 4.8,
            tag = context.getString(R.string.dish_tacos_tag),
            isPopular = true,
            isFavorite = true,
            imageUrl = "https://images.unsplash.com/photo-1551504734-5ee1c4a1479b?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_tacos_desc)
        ),
        Dish(
            id = 7,
            name = context.getString(R.string.dish_cake_name),
            category = MenuCategory.DESSERTS,
            price = 6.80,
            rating = 5.0,
            tag = context.getString(R.string.dish_cake_tag),
            isPopular = true,
            isFavorite = true,
            imageUrl = "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_cake_desc)
        ),
        Dish(
            id = 8,
            name = context.getString(R.string.dish_cheesecake_name),
            category = MenuCategory.DESSERTS,
            price = 7.20,
            rating = 4.8,
            tag = context.getString(R.string.dish_cheesecake_tag),
            isPopular = false,
            isFavorite = false,
            imageUrl = "https://images.unsplash.com/photo-1533134242443-d4fd215305ad?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_cheesecake_desc)
        ),
        Dish(
            id = 9,
            name = context.getString(R.string.dish_lemonade_name),
            category = MenuCategory.DRINKS,
            price = 4.25,
            rating = 4.9,
            tag = context.getString(R.string.dish_lemonade_tag),
            isPopular = false,
            isFavorite = true,
            imageUrl = "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_lemonade_desc)
        ),
        Dish(
            id = 10,
            name = context.getString(R.string.dish_coldbrew_name),
            category = MenuCategory.DRINKS,
            price = 4.80,
            rating = 4.8,
            tag = context.getString(R.string.dish_coldbrew_tag),
            isPopular = false,
            isFavorite = false,
            imageUrl = "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?auto=format&fit=crop&w=600&q=80",
            description = context.getString(R.string.dish_coldbrew_desc)
        )
    )
}
