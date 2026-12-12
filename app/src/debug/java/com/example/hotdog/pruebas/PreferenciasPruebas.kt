package com.example.hotdog.pruebas

import android.content.Context

class PreferenciasPruebas(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("pruebas", Context.MODE_PRIVATE)

    var usaFirebase: Boolean
        get() = prefs.getBoolean(USA_FIREBASE, true)
        set(valor) {
            prefs.edit().putBoolean(USA_FIREBASE, valor).apply()
        }

    private companion object {
        const val USA_FIREBASE = "usa_firebase"
    }
}
