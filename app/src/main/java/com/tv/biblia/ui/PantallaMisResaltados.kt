package com.tv.biblia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tv.biblia.data.Libro
import com.tv.biblia.storage.ResaltadoStore
import com.tv.biblia.storage.VersiculoResaltado

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisResaltados(
    libros: List<Libro>,
    onBack: () -> Unit,
    onAbrir: (String, Int, Int) -> Unit
) {
    val context = LocalContext.current
    var resaltados by remember {
        mutableStateOf(ResaltadoStore.obtener(context))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mis versículos resaltados") },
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

        if (resaltados.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Todavía no tienes versículos resaltados.",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Mantén pulsado un versículo mientras lees para comenzar.",
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = resaltados.sortedWith(
                        compareBy<VersiculoResaltado> { it.usfm }
                            .thenBy { it.capitulo }
                            .thenBy { it.versiculo }
                    ),
                    key = { "${it.usfm}_${it.capitulo}_${it.versiculo}" }
                ) { resaltado ->

                    val libro = libros.firstOrNull {
                        it.usfm == resaltado.usfm
                    }

                    val item = libro
                        ?.chapters
                        ?.getOrNull(resaltado.capitulo - 1)
                        ?.firstOrNull {
                            it.esVersiculo &&
                            resaltado.versiculo in it.verse_numbers
                        }

                    val referencia = if (libro != null) {
                        "${libro.human} ${resaltado.capitulo}:${resaltado.versiculo}"
                    } else {
                        "${resaltado.usfm} ${resaltado.capitulo}:${resaltado.versiculo}"
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAbrir(
                                        resaltado.usfm,
                                        resaltado.capitulo,
                                        resaltado.versiculo
                                    )
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier
                                            .background(
                                                color = colorDesdeHex(resaltado.color),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(" ", modifier = Modifier.padding(2.dp))
                                    }

                                    Text(
                                        referencia,
                                        modifier = Modifier.padding(start = 9.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Text(
                                    item?.texto ?: "Texto no disponible",
                                    modifier = Modifier.padding(top = 7.dp),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            IconButton(
                                onClick = {
                                    ResaltadoStore.quitar(
                                        context,
                                        resaltado.usfm,
                                        resaltado.capitulo,
                                        resaltado.versiculo
                                    )
                                    resaltados = resaltados.filterNot {
                                        it.usfm == resaltado.usfm &&
                                        it.capitulo == resaltado.capitulo &&
                                        it.versiculo == resaltado.versiculo
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Quitar resaltado",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun colorDesdeHex(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color.Yellow
    }
}
