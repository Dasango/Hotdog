package com.example.hotdog.feature.pagos

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hotdog.feature.pagos.databinding.ActivityPagosBinding

class PagosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPagosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPagosBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }

    companion object {
        const val EXTRA_ORDEN_ID = "ordenId"
    }
}
