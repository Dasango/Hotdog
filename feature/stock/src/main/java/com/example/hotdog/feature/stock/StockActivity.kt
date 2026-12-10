package com.example.hotdog.feature.stock

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.stock.databinding.ActivityStockBinding

class StockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
