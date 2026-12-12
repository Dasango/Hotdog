package com.example.hotdog.core.designsystem

import android.content.Context
import android.view.View
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.example.hotdog.core.designsystem.databinding.IncludeTarjetaInferiorBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

open class TarjetaInferior(context: Context) :
    BottomSheetDialog(context, R.style.ThemeOverlay_Hotdog_BottomSheetDialog) {

    private val base = IncludeTarjetaInferiorBinding.inflate(layoutInflater)

    init {
        setContentView(base.root)
        behavior.skipCollapsed = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        val abajo = base.root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(base.root) { vista, insets ->
            val zona = insets.getInsets(WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.ime())
            vista.updatePadding(bottom = abajo + zona.bottom)
            insets
        }
    }

    fun ponerTitulo(@StringRes titulo: Int) {
        base.tituloTarjeta.setText(titulo)
        base.tituloTarjeta.isVisible = true
    }

    fun ponerTitulo(titulo: String) {
        base.tituloTarjeta.text = titulo
        base.tituloTarjeta.isVisible = true
    }

    fun ponerContenido(vista: View) {
        base.contenidoTarjeta.removeAllViews()
        base.contenidoTarjeta.addView(vista)
    }
}
