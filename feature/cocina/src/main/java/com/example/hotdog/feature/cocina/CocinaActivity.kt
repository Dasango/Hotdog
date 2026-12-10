package com.example.hotdog.feature.cocina

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.cocina.databinding.ActivityCocinaBinding

class CocinaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCocinaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCocinaBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
