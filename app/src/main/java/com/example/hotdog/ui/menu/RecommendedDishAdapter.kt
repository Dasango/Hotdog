package com.example.hotdog.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.data.model.Dish
import com.example.hotdog.databinding.ItemRecommendedDishBinding

class RecommendedDishAdapter(
    private val onDishClick: (Dish) -> Unit,
    private val onFavoriteClick: (Dish) -> Unit
) : RecyclerView.Adapter<RecommendedDishAdapter.DishViewHolder>() {

    private val items = mutableListOf<Dish>()

    fun submitList(newItems: List<Dish>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
        val binding = ItemRecommendedDishBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DishViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
        holder.binding.cardRecommended.bind(items[position], onDishClick, onFavoriteClick)
    }

    override fun getItemCount(): Int = items.size

    class DishViewHolder(val binding: ItemRecommendedDishBinding) :
        RecyclerView.ViewHolder(binding.root)
}
