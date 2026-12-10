package com.example.hotdog.feature.inicio

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.inicio.databinding.ActivityInicioBinding

class InicioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInicioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInicioBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
