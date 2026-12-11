package com.tv.biblia.storage

import android.content.Context

object PreferenciasBiblia {

    private const val ARCHIVO = "biblia_tv_preferencias"

    private fun preferencias(context: Context) =
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun leerTema(context: Context): Int =
        preferencias(context).getInt("tema", 0).coerceIn(0, 5)

    fun guardarTema(context: Context, valor: Int) {
        preferencias(context).edit().putInt("tema", valor.coerceIn(0, 5)).apply()
    }

    fun leerTamanoFuente(context: Context): Int =
        preferencias(context).getInt("tamano_fuente", 20).coerceIn(16, 30)

    fun guardarTamanoFuente(context: Context, valor: Int) {
        preferencias(context).edit().putInt("tamano_fuente", valor.coerceIn(16, 30)).apply()
    }

    fun leerFuente(context: Context): Int =
        preferencias(context).getInt("fuente", 0).coerceIn(0, 3)

    fun guardarFuente(context: Context, valor: Int) {
        preferencias(context).edit().putInt("fuente", valor.coerceIn(0, 3)).apply()
    }
}
