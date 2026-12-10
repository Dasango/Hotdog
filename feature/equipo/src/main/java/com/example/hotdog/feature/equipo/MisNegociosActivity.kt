package com.example.hotdog.feature.equipo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.equipo.databinding.ActivityMisNegociosBinding

class MisNegociosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMisNegociosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMisNegociosBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
