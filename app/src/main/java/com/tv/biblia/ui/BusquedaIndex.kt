package com.tv.biblia.ui

import com.tv.biblia.data.Libro
import java.text.Normalizer
import java.util.Locale

data class ResultadoBusqueda(
    val libro: Libro,
    val capitulo: Int,
    val versiculo: Int,
    val texto: String
)

private data class EntradaBusqueda(
    val resultado: ResultadoBusqueda,
    val textoNormalizado: String
)

private val PATRON_PALABRAS = Regex("[\\p{L}\\p{N}]+")

private fun normalizarBusqueda(texto: String): String {
    return Normalizer.normalize(
        texto.lowercase(Locale.ROOT),
        Normalizer.Form.NFD
    ).replace(Regex("\\p{Mn}+"), "").trim()
}

class IndiceBusquedaBiblia private constructor(
    private val entradas: List<EntradaBusqueda>,
    private val indicePalabras: Map<String, IntArray>,
    private val librosPorNombre: Map<String, Libro>
) {

    fun buscar(consulta: String): List<ResultadoBusqueda> {
        val termino = normalizarBusqueda(consulta)

        if (termino.isBlank()) return emptyList()

        val patronCita = Regex("^(.+?)\\s+(\\d+)\\s*:\\s*(\\d+)$")
        val cita = patronCita.matchEntire(consulta.trim())

        if (cita != null) {
            return buscarPorCita(cita)
        }

        val palabras = PATRON_PALABRAS
            .findAll(termino)
            .map { it.value }
            .distinct()
            .toList()

        val listas = palabras.mapNotNull {
            indicePalabras[it]
        }

        val candidatos = if (
            palabras.isEmpty() || listas.size != palabras.size
        ) {
            entradas.indices.asSequence()
        } else {
            val menor = listas.minBy { it.size }

            val otros = listas
                .filter { it !== menor }
                .map { it.toHashSet() }

            menor.asSequence().filter { indice ->
                otros.all { indice in it }
            }
        }

        return candidatos
            .map { entradas[it] }
            .filter { it.textoNormalizado.contains(termino) }
            .take(200)
            .map { it.resultado }
            .toList()
    }

    private fun buscarPorCita(
        cita: MatchResult
    ): List<ResultadoBusqueda> {
        val nombreLibro = normalizarBusqueda(cita.groupValues[1])

        val numeroCapitulo = cita.groupValues[2].toIntOrNull()
            ?: return emptyList()

        val numeroVersiculo = cita.groupValues[3].toIntOrNull()
            ?: return emptyList()

        val libro = librosPorNombre[nombreLibro]
            ?: return emptyList()

        val capitulo = libro.chapters.getOrNull(numeroCapitulo - 1)
            ?: return emptyList()

        val item = capitulo.firstOrNull {
            it.esVersiculo && numeroVersiculo in it.verse_numbers
        } ?: return emptyList()

        return listOf(
            ResultadoBusqueda(
                libro = libro,
                capitulo = numeroCapitulo,
                versiculo = numeroVersiculo,
                texto = item.texto
            )
        )
    }

    companion object {
        fun crear(libros: List<Libro>): IndiceBusquedaBiblia {
            val entradas = mutableListOf<EntradaBusqueda>()
            val palabras = HashMap<String, MutableList<Int>>()

            val librosPorNombre = libros.associateBy {
                normalizarBusqueda(it.human)
            }

            for (libro in libros) {
                for ((indiceCapitulo, capitulo) in libro.chapters.withIndex()) {
                    for (item in capitulo) {
                        if (!item.esVersiculo) continue

                        val numero = item.numeroVersiculo ?: continue
                        val texto = item.texto
                        val normalizado = normalizarBusqueda(texto)

                        val indiceEntrada = entradas.size

                        entradas.add(
                            EntradaBusqueda(
                                resultado = ResultadoBusqueda(
                                    libro = libro,
                                    capitulo = indiceCapitulo + 1,
                                    versiculo = numero,
                                    texto = texto
                                ),
                                textoNormalizado = normalizado
                            )
                        )

                        val tokens = PATRON_PALABRAS
                            .findAll(normalizado)
                            .map { it.value }
                            .distinct()

                        for (token in tokens) {
                            palabras.getOrPut(token) {
                                mutableListOf()
                            }.add(indiceEntrada)
                        }
                    }
                }
            }

            val indiceFinal = palabras.mapValues { (_, lista) ->
                lista.toIntArray()
            }

            return IndiceBusquedaBiblia(
                entradas = entradas,
                indicePalabras = indiceFinal,
                librosPorNombre = librosPorNombre
            )
        }
    }
}
