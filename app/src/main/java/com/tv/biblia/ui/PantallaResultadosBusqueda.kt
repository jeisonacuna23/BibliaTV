package com.tv.biblia.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tv.biblia.data.Libro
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

            pushStyle(
                SpanStyle(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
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

    var libroSeleccionado by remember(consulta) {
        mutableStateOf<Libro?>(null)
    }

    LaunchedEffect(consulta, viewModel) {
        buscando = true

        resultados = withContext(Dispatchers.Default) {
            viewModel.buscar(consulta)
        }

        buscando = false
    }

    BackHandler(enabled = libroSeleccionado != null) {
        libroSeleccionado = null
    }

    val grupos = remember(resultados) {
        resultados.groupBy { it.libro.usfm }.values.toList()
    }

    val resultadosLibro = remember(resultados, libroSeleccionado) {
        if (libroSeleccionado == null) {
            emptyList()
        } else {
            resultados.filter {
                it.libro.usfm == libroSeleccionado?.usfm
            }
        }
    }

    val colorTema = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = libroSeleccionado?.human
                            ?: "Resultados de búsqueda"
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (libroSeleccionado != null) {
                                libroSeleccionado = null
                            } else {
                                onBack()
                            }
                        }
                    ) {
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
                text = if (libroSeleccionado == null) {
                    "Búsqueda: $consulta"
                } else {
                    "${resultadosLibro.size} coincidencias en ${libroSeleccionado?.human}"
                },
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

                libroSeleccionado == null -> {
                    Text(
                        text = "${grupos.size} libros encontrados.",
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 18.dp)
                    ) {
                        items(
                            items = grupos,
                            key = { it.first().libro.usfm }
                        ) { grupo ->
                            val libro = grupo.first().libro

                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = libro.human,
                                        color = colorTema,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                supportingContent = {
                                    Text(
                                        text = "${grupo.size} coincidencias",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingContent = {
                                    Text(
                                        text = "›",
                                        color = colorTema,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        libroSeleccionado = libro
                                    }
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 18.dp)
                    ) {
                        items(
                            items = resultadosLibro,
                            key = {
                                "${it.libro.usfm}_${it.capitulo}_${it.versiculo}"
                            }
                        ) { resultado ->
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = "${resultado.libro.human} ${resultado.capitulo}:${resultado.versiculo}",
                                        color = colorTema,
                                        fontWeight = FontWeight.SemiBold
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
