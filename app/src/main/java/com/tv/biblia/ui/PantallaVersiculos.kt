package com.tv.biblia.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tv.biblia.R
import com.tv.biblia.data.Item
import com.tv.biblia.data.Libro
import com.tv.biblia.storage.ResaltadoStore
import com.tv.biblia.storage.VersiculoResaltado

private val FontAwesome = FontFamily(
    Font(R.font.fa_solid_900)
)

private val coloresDisponibles = listOf(
    "Amarillo" to "#FFF176",
    "Verde" to "#A5D6A7",
    "Azul" to "#90CAF9",
    "Rosa" to "#F48FB1",
    "Naranja" to "#FFCC80"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PantallaVersiculos(
    libro: Libro,
    numeroCapitulo: Int,
    libros: List<Libro>,
    onBack: () -> Unit,
    onNavigateChapter: (String, Int) -> Unit,
    numeroVersiculoInicial: Int? = null
) {
    val context = LocalContext.current
    val items = libro.chapters.getOrNull(numeroCapitulo - 1).orEmpty()
    val clipboard = LocalClipboardManager.current
    val proyeccionConectada by ProyeccionManager.conectado.collectAsState()
    val listaState = rememberLazyListState()

    val indiceLibro = libros.indexOfFirst { it.usfm == libro.usfm }

    val capituloAnterior = when {
        numeroCapitulo > 1 -> libro.usfm to (numeroCapitulo - 1)
        indiceLibro > 0 -> libros.getOrNull(indiceLibro - 1)?.let {
            it.usfm to it.totalCapitulos
        }
        else -> null
    }

    val capituloSiguiente = when {
        numeroCapitulo < libro.totalCapitulos ->
            libro.usfm to (numeroCapitulo + 1)

        indiceLibro >= 0 && indiceLibro < libros.lastIndex ->
            libros.getOrNull(indiceLibro + 1)?.let {
                it.usfm to 1
            }

        else -> null
    }

    var seleccionados by remember { mutableStateOf(setOf<Int>()) }
    var mostrarEditor by remember { mutableStateOf(false) }
    var mostrarColores by remember { mutableStateOf(false) }

    var coloresResaltado by remember(libro.usfm, numeroCapitulo) {
        mutableStateOf(
            ResaltadoStore.obtener(context)
                .filter {
                    it.usfm == libro.usfm &&
                    it.capitulo == numeroCapitulo
                }
                .associate { it.versiculo to it.color }
        )
    }

    val numeroSeleccionado = seleccionados.singleOrNull()
    val colorActual = numeroSeleccionado?.let {
        coloresResaltado[it]
    }

    val versiculoSeleccionado = items.firstOrNull {
        it.esVersiculo &&
        it.numeroVersiculo?.let { numero -> numero in seleccionados } == true
    }

    LaunchedEffect(numeroVersiculoInicial, items) {
        if (numeroVersiculoInicial != null) {
            val indice = items.indexOfFirst {
                it.esVersiculo &&
                numeroVersiculoInicial in it.verse_numbers
            }
            if (indice >= 0) listaState.scrollToItem(indice)
        }
    }

    val textoSeleccionado = items
        .filter {
            it.esVersiculo &&
            it.numeroVersiculo?.let { numero -> numero in seleccionados } == true
        }
        .joinToString("\n\n") {
            "${libro.human} $numeroCapitulo:${it.numeroVersiculo}\n${it.texto}"
        }

    if (mostrarColores && numeroSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { mostrarColores = false },
            title = {
                Text("Resaltar versículo")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    coloresDisponibles.forEach { (nombre, hex) ->
                        TextButton(
                            onClick = {
                                ResaltadoStore.guardar(
                                    context,
                                    VersiculoResaltado(
                                        usfm = libro.usfm,
                                        capitulo = numeroCapitulo,
                                        versiculo = numeroSeleccionado,
                                        color = hex
                                    )
                                )

                                coloresResaltado =
                                    coloresResaltado + (numeroSeleccionado to hex)

                                mostrarColores = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(colorDesdeHex(hex))
                                )
                                Text(
                                    nombre,
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }

                    if (colorActual != null) {
                        TextButton(
                            onClick = {
                                ResaltadoStore.quitar(
                                    context,
                                    libro.usfm,
                                    numeroCapitulo,
                                    numeroSeleccionado
                                )

                                coloresResaltado =
                                    coloresResaltado - numeroSeleccionado

                                mostrarColores = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Quitar resaltado",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (mostrarEditor && versiculoSeleccionado != null) {
        PantallaCrearImagen(
            texto = versiculoSeleccionado.texto,
            referencia = "${libro.human} $numeroCapitulo:${versiculoSeleccionado.numeroVersiculo}",
            onBack = { mostrarEditor = false }
        )
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (seleccionados.isEmpty()) {
                                "${libro.human} $numeroCapitulo"
                            } else {
                                "${seleccionados.size} seleccionados"
                            }
                        )
                    },
                    navigationIcon = {
                        NoRippleIconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás"
                            )
                        }
                    },
                    actions = {
                        if (seleccionados.size == 1) {
                            IconButton(
                                onClick = { mostrarColores = true }
                            ) {
                                Icon(
                                    Icons.Default.Bookmark,
                                    contentDescription = "Resaltar versículo"
                                )
                            }

                            IconButton(
                                onClick = { mostrarEditor = true }
                            ) {
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = "Crear imagen"
                                )
                            }
                        }

                        if (seleccionados.isNotEmpty()) {
                            IconButton(
                                enabled = proyeccionConectada,
                                onClick = {
                                    val referencia = "${libro.human} $numeroCapitulo:${seleccionados.sorted().joinToString(",")}"
                                    val textoProyeccion = items
                                        .filter {
                                            it.esVersiculo &&
                                            it.numeroVersiculo?.let { numero -> numero in seleccionados } == true
                                        }
                                        .joinToString("\n\n") { it.texto }

                                    ProyeccionManager.proyectarVersiculo(
                                        referencia,
                                        textoProyeccion
                                    )
                                }
                            ) {
                                Icon(
                                    Icons.Default.Cast,
                                    contentDescription = "Proyectar versículos"
                                )
                            }

                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString(textoSeleccionado)
                                    )
                                    seleccionados = emptySet()
                                }
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar versículos"
                                )
                            }

                            IconButton(
                                onClick = { seleccionados = emptySet() }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Cancelar selección"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NoRippleIconButton(
                        enabled = capituloAnterior != null,
                        onClick = {
                            capituloAnterior?.let { (usfm, numero) ->
                                onNavigateChapter(usfm, numero)
                            }
                        }
                    ) {
                        Text(
                            text = "\uf053",
                            fontFamily = FontAwesome,
                            fontSize = 20.sp,
                            color = Color.White,
                            modifier = Modifier.semantics {
                                contentDescription = "Capítulo anterior"
                            }
                        )
                    }

                    NoRippleIconButton(
                        enabled = capituloSiguiente != null,
                        onClick = {
                            capituloSiguiente?.let { (usfm, numero) ->
                                onNavigateChapter(usfm, numero)
                            }
                        }
                    ) {
                        Text(
                            text = "\uf054",
                            fontFamily = FontAwesome,
                            fontSize = 20.sp,
                            color = Color.White,
                            modifier = Modifier.semantics {
                                contentDescription = "Capítulo siguiente"
                            }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                state = listaState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(items) { _, item ->
                    val numero = item.numeroVersiculo

                    RenderItem(
                        item = item,
                        seleccionado = numero?.let {
                            it in seleccionados
                        } == true,
                        colorResaltado = numero?.let {
                            coloresResaltado[it]
                        },
                        onClick = {
                            if (item.esVersiculo && numero != null &&
                                seleccionados.isNotEmpty()
                            ) {
                                seleccionados = if (numero in seleccionados) {
                                    seleccionados - numero
                                } else {
                                    seleccionados + numero
                                }
                            }
                        },
                        onLongClick = {
                            if (item.esVersiculo && numero != null) {
                                seleccionados = seleccionados + numero
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RenderItem(
    item: Item,
    seleccionado: Boolean,
    colorResaltado: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    when {
        item.esEncabezado -> {
            Text(
                text = item.texto.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
        }

        item.esVersiculo -> {
            val fondo = when {
                seleccionado -> MaterialTheme.colorScheme.secondaryContainer
                colorResaltado != null ->
                    colorDesdeHex(colorResaltado).copy(alpha = 0.55f)
                else -> Color.Transparent
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(fondo)
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${item.numeroVersiculo ?: ""} ",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )

                Text(
                    text = item.texto,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        else -> {
            if (item.lines.isNotEmpty()) {
                Text(
                    text = item.texto,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun NoRippleIconButton(
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .pointerInput(enabled) {
                detectTapGestures(
                    onTap = {
                        if (enabled) onClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
