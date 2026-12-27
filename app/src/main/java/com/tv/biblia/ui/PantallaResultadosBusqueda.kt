package com.tv.biblia.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.util.Locale

private data class TextoNormalizado(
    val texto: String,
    val inicios: List<Int>,
    val finales: List<Int>
)

private fun normalizarResultado(texto: String): String {
    return Normalizer.normalize(
        texto.lowercase(Locale.ROOT),
        Normalizer.Form.NFD
    ).replace(Regex("\\p{Mn}+"), "")
}

private fun normalizarConIndices(texto: String): TextoNormalizado {
    val normalizado = StringBuilder()
    val inicios = mutableListOf<Int>()
    val finales = mutableListOf<Int>()

    var indice = 0

    while (indice < texto.length) {
        val codigo = texto.codePointAt(indice)
        val longitud = Character.charCount(codigo)
        val original = String(Character.toChars(codigo))

        val descompuesto = Normalizer.normalize(
            original.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        )

        for (caracter in descompuesto) {
            val tipo = Character.getType(caracter)

            if (
                tipo != Character.NON_SPACING_MARK.toInt() &&
                tipo != Character.COMBINING_SPACING_MARK.toInt() &&
                tipo != Character.ENCLOSING_MARK.toInt()
            ) {
                normalizado.append(caracter)
                inicios.add(indice)
                finales.add(indice + longitud)
            }
        }

        indice += longitud
    }

    return TextoNormalizado(
        texto = normalizado.toString(),
        inicios = inicios,
        finales = finales
    )
}

private fun textoConColor(
    texto: String,
    consulta: String,
    color: Color
): AnnotatedString {
    val termino = normalizarResultado(consulta)

    if (termino.isBlank()) return AnnotatedString(texto)

    val normalizado = normalizarConIndices(texto)
    val rangos = mutableListOf<Pair<Int, Int>>()

    var buscarDesde = 0

    while (buscarDesde < normalizado.texto.length) {
        val inicio = normalizado.texto.indexOf(termino, buscarDesde)

        if (inicio < 0) break

        val ultimo = inicio + termino.length - 1

        if (ultimo >= normalizado.finales.size) break

        rangos.add(
            normalizado.inicios[inicio] to normalizado.finales[ultimo]
        )

        buscarDesde = inicio + termino.length
    }

    if (rangos.isEmpty()) return AnnotatedString(texto)

    return buildAnnotatedString {
        var cursor = 0

        for ((inicio, final) in rangos) {
            if (inicio < cursor) continue

            append(texto.substring(cursor, inicio))

            pushStyle(SpanStyle(color = color))
            append(texto.substring(inicio, final))
            pop()

            cursor = final
        }

        append(texto.substring(cursor))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaResultadosBusqueda(
    consulta: String,
    viewModel: BibliaViewModel,
    onBack: () -> Unit,
    onResultadoClick: (String, Int, Int) -> Unit
) {
    var resultados by remember(consulta) {
        mutableStateOf(emptyList<ResultadoBusqueda>())
    }

    var buscando by remember(consulta) {
        mutableStateOf(true)
    }

    LaunchedEffect(consulta, viewModel) {
        buscando = true

        resultados = withContext(Dispatchers.Default) {
            viewModel.buscar(consulta)
        }

        buscando = false
    }

    val grupos = remember(resultados) {
        resultados.groupBy { it.libro.usfm }
    }

    val colorTema = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Resultados de búsqueda") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Búsqueda: $consulta",
                color = colorTema,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            when {
                buscando -> {
                    Text(
                        text = "Buscando coincidencias...",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                resultados.isEmpty() -> {
                    Text(
                        text = "No se encontraron coincidencias.",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                else -> {
                    Text(
                        text = "${resultados.size} coincidencias en ${grupos.size} libros.",
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 18.dp)
                    ) {
                        grupos.forEach { (_, lista) ->
                            val libro = lista.first().libro

                            item(key = "libro_${libro.usfm}") {
                                Text(
                                    text = "${libro.human} · ${lista.size} coincidencias",
                                    color = colorTema,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp, bottom = 4.dp)
                                )
                            }

                            items(
                                items = lista,
                                key = {
                                    "${it.libro.usfm}_${it.capitulo}_${it.versiculo}"
                                }
                            ) { resultado ->
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            "${resultado.libro.human} ${resultado.capitulo}:${resultado.versiculo}",
                                            color = colorTema
                                        )
                                    },
                                    supportingContent = {
                                        Text(
                                            textoConColor(
                                                resultado.texto,
                                                consulta,
                                                colorTema
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onResultadoClick(
                                                resultado.libro.usfm,
                                                resultado.capitulo,
                                                resultado.versiculo
                                            )
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
