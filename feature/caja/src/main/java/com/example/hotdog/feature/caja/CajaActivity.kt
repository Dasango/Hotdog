package com.example.hotdog.feature.caja

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.caja.databinding.ActivityCajaBinding

class CajaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCajaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCajaBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
