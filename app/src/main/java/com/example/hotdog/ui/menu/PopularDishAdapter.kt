package com.example.hotdog.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.hotdog.data.model.Dish
import com.example.hotdog.databinding.ItemPopularDishBinding

class PopularDishAdapter(
    private val onDishClick: (Dish) -> Unit,
    private val onFavoriteClick: (Dish) -> Unit
) : RecyclerView.Adapter<PopularDishAdapter.PopularViewHolder>() {

    private val items = mutableListOf<Dish>()

    fun submitList(newItems: List<Dish>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = ItemPopularDishBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        holder.binding.cardPopular.bind(items[position], onDishClick, onFavoriteClick)
    }

    override fun getItemCount(): Int = items.size

    class PopularViewHolder(val binding: ItemPopularDishBinding) :
        RecyclerView.ViewHolder(binding.root)
}
