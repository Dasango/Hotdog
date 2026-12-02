package com.example.hotdog.ui.menu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.hotdog.R
import com.example.hotdog.data.model.Dish
import com.example.hotdog.databinding.BottomSheetDishDetailBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.squareup.picasso.Picasso

class DishDetailBottomSheet(
    private val dish: Dish,
    private val onToggleFavorite: (Dish) -> Unit,
    private val onAddToOrder: (Dish, Int) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetDishDetailBinding? = null
    private val binding get() = _binding!!
    private var quantity = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetDishDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }

        binding.tvDishTitle.text = dish.name
        binding.tvDishCategory.text = getString(dish.category.labelRes)
        binding.tvDishBadge.text = dish.tag
        binding.tvDishRating.setRatingValue(dish.rating)
        binding.tvDishDescription.text = dish.description.ifBlank {
            getString(R.string.modal_default_description)
        }

        Picasso.get()
            .load(dish.imageUrl)
            .placeholder(R.color.surface_divider)
            .error(R.color.surface_divider)
            .fit()
            .centerCrop()
            .into(binding.ivDishHero)

        updateFavoriteIcon()
        updateQuantityUi()

        binding.btnBack.setOnClickListener { dismiss() }

        binding.btnModalFavorite.setOnClickListener {
            onToggleFavorite(dish)
            updateFavoriteIcon()
        }

        binding.btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateQuantityUi()
            }
        }

        binding.btnIncrease.setOnClickListener {
            quantity++
            updateQuantityUi()
        }

        binding.btnAddToOrder.setOnClickListener {
            onAddToOrder(dish, quantity)
            dismiss()
        }
    }

    private fun updateFavoriteIcon() {
        binding.ivModalFavorite.setImageResource(
            if (dish.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
        )
    }

    private fun updateQuantityUi() {
        binding.tvQuantity.text = quantity.toString()
        binding.tvTotalPrice.setPrice(dish.price * quantity)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
