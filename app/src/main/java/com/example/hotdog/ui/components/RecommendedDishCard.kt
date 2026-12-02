package com.example.hotdog.ui.components

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import com.example.hotdog.R
import com.example.hotdog.data.model.Dish
import com.google.android.material.card.MaterialCardView
import com.squareup.picasso.Picasso

/**
 * Card reutilizable basada en MaterialCardView para el carrusel de platos recomendados.
 */
class RecommendedDishCard(
    context: Context,
    attrs: AttributeSet? = null
) : MaterialCardView(context, attrs) {

    fun bind(
        dish: Dish,
        onCardClick: (Dish) -> Unit,
        onFavoriteClick: (Dish) -> Unit
    ) {
        val ivDishImage = findViewById<ImageView>(R.id.ivDishImage)
        val tvDishName = findViewById<CustomTextView>(R.id.tvDishName)
        val tvPrice = findViewById<CustomTextView>(R.id.tvPrice)
        val btnFavoriteCard = findViewById<MaterialCardView>(R.id.btnFavoriteCard)
        val ivFavoriteIcon = findViewById<ImageView>(R.id.ivFavoriteIcon)

        tvDishName.text = dish.name
        tvPrice.setPrice(dish.price)
        ivDishImage.contentDescription = context.getString(R.string.cd_dish_image, dish.name)

        Picasso.get()
            .load(dish.imageUrl)
            .placeholder(R.color.surface_divider)
            .error(R.color.surface_divider)
            .fit()
            .centerCrop()
            .into(ivDishImage)

        ivFavoriteIcon.setImageResource(
            if (dish.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        )

        btnFavoriteCard.setOnClickListener { onFavoriteClick(dish) }
        setOnClickListener { onCardClick(dish) }
    }
}
