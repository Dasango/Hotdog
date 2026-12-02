package com.example.hotdog

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.hotdog.data.model.Dish
import com.example.hotdog.databinding.ActivityMainBinding
import com.example.hotdog.ui.menu.MenuFragment
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var orderCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupInsets()
        setupToolbar()
        setupBottomNav()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MenuFragment())
                .commit()
        }
    }

    private fun setupInsets() {
        val toolbarTop = binding.toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.main.updatePadding(left = bars.left, right = bars.right)
            binding.toolbar.updatePadding(top = toolbarTop + bars.top)
            binding.bottomNav.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            showMessage(getString(R.string.toast_drawer_opened))
        }
        val notificationItem = binding.toolbar.menu.findItem(R.id.action_notifications)
        notificationItem?.actionView?.setOnClickListener {
            showMessage(getString(R.string.toast_notifications_count))
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_menu -> true
                R.id.nav_orders -> {
                    showMessage(getString(R.string.toast_tab_placeholder, getString(R.string.nav_orders)))
                    true
                }
                R.id.nav_profile -> {
                    showMessage(getString(R.string.toast_tab_placeholder, getString(R.string.nav_profile)))
                    true
                }
                else -> false
            }
        }
    }

    fun addItemsToOrder(dish: Dish, quantity: Int) {
        orderCount += quantity
        val badge = binding.bottomNav.getOrCreateBadge(R.id.nav_orders)
        badge.isVisible = orderCount > 0
        badge.number = orderCount
        badge.backgroundColor = ContextCompat.getColor(this, R.color.brand_rust)
        badge.badgeTextColor = ContextCompat.getColor(this, R.color.text_inverse)

        showMessage(getString(R.string.toast_added_to_order, quantity, dish.name))
    }

    fun showMessage(message: String) {
        Snackbar.make(binding.fragmentContainer, message, Snackbar.LENGTH_SHORT)
            .setAnchorView(binding.bottomNav)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.brand_text))
            .setTextColor(ContextCompat.getColor(this, R.color.text_inverse))
            .show()
    }
}
