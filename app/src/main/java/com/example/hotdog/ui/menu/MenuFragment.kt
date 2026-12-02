package com.example.hotdog.ui.menu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hotdog.MainActivity
import com.example.hotdog.R
import com.example.hotdog.data.MenuData
import com.example.hotdog.data.model.Dish
import com.example.hotdog.data.model.MenuCategory
import com.example.hotdog.databinding.FragmentMenuBinding
import com.google.android.material.tabs.TabLayout

class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!

    private lateinit var dishes: MutableList<Dish>
    private lateinit var recommendedAdapter: RecommendedDishAdapter
    private lateinit var popularAdapter: PopularDishAdapter

    private var selectedCategory = MenuCategory.MAINS
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dishes = MenuData.createSampleDishes(requireContext())

        setupCategoryTabs()
        setupSearch()
        setupAdapters()

        binding.tvSeeAll.setOnClickListener {
            showMessage(getString(R.string.toast_show_all_catalog))
        }

        refreshLists()
    }

    private fun setupCategoryTabs() {
        MenuCategory.entries.forEach { category ->
            val tab = binding.tabCategories.newTab()
                .setText(getString(category.labelRes))
                .setTag(category)
            binding.tabCategories.addTab(tab, category == selectedCategory)
        }

        binding.tabCategories.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectedCategory = tab.tag as? MenuCategory ?: MenuCategory.MAINS
                searchQuery = ""
                binding.etSearch.setText("")
                refreshRecommended()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            searchQuery = text?.toString()?.trim().orEmpty()
            refreshRecommended()
        }
    }

    private fun setupAdapters() {
        recommendedAdapter = RecommendedDishAdapter(
            onDishClick = ::openDishDetail,
            onFavoriteClick = ::toggleFavorite
        )
        binding.rvRecommended.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = recommendedAdapter
        }

        popularAdapter = PopularDishAdapter(
            onDishClick = ::openDishDetail,
            onFavoriteClick = ::toggleFavorite
        )
        binding.rvPopular.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = popularAdapter
        }
    }

    private fun refreshLists() {
        refreshRecommended()
        popularAdapter.submitList(dishes.filter { it.isPopular })
    }

    private fun refreshRecommended() {
        val filtered = if (searchQuery.isEmpty()) {
            dishes.filter { it.category == selectedCategory }
        } else {
            val lower = searchQuery.lowercase()
            dishes.filter { dish ->
                dish.name.lowercase().contains(lower) ||
                    getString(dish.category.labelRes).lowercase().contains(lower)
            }
        }

        recommendedAdapter.submitList(filtered)
        binding.rvRecommended.isVisible = filtered.isNotEmpty()
        binding.emptySearchContainer.isVisible = filtered.isEmpty()
    }

    private fun toggleFavorite(dish: Dish) {
        dish.isFavorite = !dish.isFavorite
        refreshLists()
        val msg = if (dish.isFavorite) {
            getString(R.string.toast_added_to_favorites, dish.name)
        } else {
            getString(R.string.toast_removed_from_favorites)
        }
        showMessage(msg)
    }

    private fun openDishDetail(dish: Dish) {
        DishDetailBottomSheet(
            dish = dish,
            onToggleFavorite = ::toggleFavorite,
            onAddToOrder = { selectedDish, qty ->
                (activity as? MainActivity)?.addItemsToOrder(selectedDish, qty)
            }
        ).show(childFragmentManager, "DishDetailBottomSheet")
    }

    private fun showMessage(message: String) {
        (activity as? MainActivity)?.showMessage(message)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
