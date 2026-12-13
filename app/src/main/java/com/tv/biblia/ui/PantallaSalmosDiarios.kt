package com.tv.biblia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.tv.biblia.data.Libro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ReferenciaSalmo(
    val capitulo: Int,
    val versiculo: Int,
    val nombre: String,
    val categoria: String
)

private data class VersiculoSalmo(
    val capitulo: Int,
    val versiculo: Int,
    val nombre: String,
    val categoria: String,
    val texto: String
)

private val referenciasSalmos = listOf(
    ReferenciaSalmo(23, 1, "Pastor", "Título"),
    ReferenciaSalmo(18, 2, "Jehová", "Nombre divino"),
    ReferenciaSalmo(18, 31, "Jehová", "Nombre divino"),
    ReferenciaSalmo(24, 8, "Jehová", "Nombre divino"),
    ReferenciaSalmo(29, 3, "Jehová", "Nombre divino"),
    ReferenciaSalmo(46, 1, "Dios", "Nombre divino"),
    ReferenciaSalmo(47, 7, "Rey", "Título"),
    ReferenciaSalmo(48, 14, "Dios", "Nombre divino"),
    ReferenciaSalmo(59, 17, "Dios", "Nombre divino"),
    ReferenciaSalmo(68, 20, "Dios y Jehová", "Nombres divinos"),
    ReferenciaSalmo(74, 12, "Rey", "Título"),
    ReferenciaSalmo(75, 7, "Juez", "Título"),
    ReferenciaSalmo(84, 11, "Jehová Dios", "Nombre divino"),
    ReferenciaSalmo(89, 18, "Escudo y Rey", "Títulos"),
    ReferenciaSalmo(91, 1, "Altísimo y Omnipotente", "Títulos"),
    ReferenciaSalmo(95, 3, "Jehová", "Nombre divino"),
    ReferenciaSalmo(100, 3, "Jehová", "Nombre divino"),
    ReferenciaSalmo(118, 14, "JAH", "Nombre divino")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSalmosDiarios(
    libro: Libro,
    onBack: () -> Unit,
    onCrearImagen: (String, String) -> Unit
) {
    val context = LocalContext.current

    val preferencias = remember(context) {
        context.getSharedPreferences(
            "biblia_tv_salmos_diarios",
            android.content.Context.MODE_PRIVATE
        )
    }

    val hoy = remember {
        SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    val versiculos = remember(libro) {
        referenciasSalmos.mapNotNull { referencia ->
            val item = libro.chapters
                .getOrNull(referencia.capitulo - 1)
                ?.firstOrNull {
                    it.esVersiculo &&
                        referencia.versiculo in it.verse_numbers &&
                        it.texto.isNotBlank()
                }

            item?.let {
                VersiculoSalmo(
                    capitulo = referencia.capitulo,
                    versiculo = referencia.versiculo,
                    nombre = referencia.nombre,
                    categoria = referencia.categoria,
                    texto = it.texto
                )
            }
        }
    }

    var indiceActual by remember(libro, hoy) {
        mutableStateOf(
            preferencias.getInt("indice", -1).takeIf {
                preferencias.getString("fecha", "") == hoy &&
                    it in versiculos.indices
            } ?: if (versiculos.isNotEmpty()) {
                versiculos.indices.random()
            } else {
                -1
            }
        )
    }

    LaunchedEffect(hoy, indiceActual) {
        if (indiceActual in versiculos.indices) {
            preferencias.edit()
                .putString("fecha", hoy)
                .putInt("indice", indiceActual)
                .apply()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Salmos diarios") },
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
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LOS NOMBRES Y TÍTULOS DE DIOS",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (indiceActual in versiculos.indices) {
                val actual = versiculos[indiceActual]
                val referencia = "Salmos ${actual.capitulo}:${actual.versiculo}"

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = actual.categoria.uppercase(Locale.getDefault()),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = actual.nombre,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "«",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = actual.texto,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = referencia,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Reina-Valera 1960",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        if (versiculos.size > 1) {
                            indiceActual = versiculos.indices
                                .filter { it != indiceActual }
                                .random()
                        }
                    },
                    enabled = versiculos.size > 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Mostrar otro versículo", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onCrearImagen(actual.texto, referencia)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Crear imagen", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "No se encontraron los pasajes seleccionados en el libro de Salmos.",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
