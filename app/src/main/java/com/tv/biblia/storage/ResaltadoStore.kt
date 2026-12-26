package com.tv.biblia.storage

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class VersiculoResaltado(
    val usfm: String,
    val capitulo: Int,
    val versiculo: Int,
    val color: String
)

object ResaltadoStore {

    private const val PREFS = "biblia_resaltados"
    private const val CLAVE = "versiculos"

    fun obtener(context: Context): List<VersiculoResaltado> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(CLAVE, "[]") ?: "[]"
        val resultado = mutableListOf<VersiculoResaltado>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val objeto = array.getJSONObject(i)

                resultado.add(
                    VersiculoResaltado(
                        usfm = objeto.getString("usfm"),
                        capitulo = objeto.getInt("capitulo"),
                        versiculo = objeto.getInt("versiculo"),
                        color = objeto.getString("color")
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }

        return resultado
    }

    fun guardar(context: Context, resaltado: VersiculoResaltado) {
        val lista = obtener(context).toMutableList()

        lista.removeAll {
            it.usfm == resaltado.usfm &&
            it.capitulo == resaltado.capitulo &&
            it.versiculo == resaltado.versiculo
        }

        lista.add(resaltado)
        guardarLista(context, lista)
    }

    fun quitar(
        context: Context,
        usfm: String,
        capitulo: Int,
        versiculo: Int
    ) {
        val lista = obtener(context).filterNot {
            it.usfm == usfm &&
            it.capitulo == capitulo &&
            it.versiculo == versiculo
        }

        guardarLista(context, lista)
    }

    private fun guardarLista(
        context: Context,
        lista: List<VersiculoResaltado>
    ) {
        val array = JSONArray()

        lista.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("usfm", item.usfm)
                    put("capitulo", item.capitulo)
                    put("versiculo", item.versiculo)
                    put("color", item.color)
                }
            )
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(CLAVE, array.toString())
            .apply()
    }
}
