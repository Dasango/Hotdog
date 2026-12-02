package com.example.hotdog.ui.components

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import com.example.hotdog.R
import com.example.hotdog.data.model.Dish
import com.google.android.material.card.MaterialCardView
import com.squareup.picasso.Picasso

/**
 * Card reutilizable basada en MaterialCardView para la lista vertical de platos populares.
 */
class PopularDishCard(
    context: Context,
    attrs: AttributeSet? = null
) : MaterialCardView(context, attrs) {

    fun bind(
        dish: Dish,
        onCardClick: (Dish) -> Unit,
        onFavoriteClick: (Dish) -> Unit
    ) {
        val ivThumb = findViewById<ImageView>(R.id.ivThumb)
        val tvDishName = findViewById<CustomTextView>(R.id.tvDishName)
        val tvCategory = findViewById<CustomTextView>(R.id.tvCategory)
        val tvRating = findViewById<CustomTextView>(R.id.tvRating)
        val tvPrice = findViewById<CustomTextView>(R.id.tvPrice)
        val btnFavoriteCard = findViewById<MaterialCardView>(R.id.btnFavoriteCard)
        val ivFavoriteIcon = findViewById<ImageView>(R.id.ivFavoriteIcon)

        tvDishName.text = dish.name
        tvCategory.text = context.getString(dish.category.labelRes)
        tvRating.setRatingValue(dish.rating)
        tvPrice.setPrice(dish.price)
        ivThumb.contentDescription = context.getString(R.string.cd_dish_image, dish.name)

        Picasso.get()
            .load(dish.imageUrl)
            .placeholder(R.color.surface_divider)
            .error(R.color.surface_divider)
            .fit()
            .centerCrop()
            .into(ivThumb)

        ivFavoriteIcon.setImageResource(
            if (dish.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        )

        btnFavoriteCard.setOnClickListener { onFavoriteClick(dish) }
        setOnClickListener { onCardClick(dish) }
    }
}
