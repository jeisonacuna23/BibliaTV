package com.tv.biblia.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val nombresTemas = listOf(
    "Azul clásico",
    "Verde bosque",
    "Vino",
    "Arena",
    "Grafito",
    "Lavanda"
)

private val nombresFuentes = listOf(
    "Nunito",
    "Lora",
    "Playfair Display",
    "Montserrat"
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PantallaConfiguracion(
    temaId: Int,
    tamanoFuente: Int,
    fuenteId: Int,
    onTemaChange: (Int) -> Unit,
    onTamanoFuenteChange: (Int) -> Unit,
    onFuenteChange: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "Lectura bíblica",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Tamaño de letra")
                    Text(
                        "${tamanoFuente} sp",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Slider(
                        value = tamanoFuente.toFloat(),
                        onValueChange = { onTamanoFuenteChange(it.toInt()) },
                        valueRange = 16f..30f,
                        steps = 13
                    )
                    Text(
                        "Vista previa de lectura bíblica.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Text(
                "Tipografía",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            nombresFuentes.forEachIndexed { index, nombre ->
                Button(
                    onClick = { onFuenteChange(index) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = fuenteId != index
                ) {
                    Text(
                        if (fuenteId == index) "$nombre · Seleccionada" else nombre
                    )
                }
            }

            Text(
                "Tema de la aplicación",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            nombresTemas.forEachIndexed { index, nombre ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(nombre)
                        Button(
                            onClick = { onTemaChange(index) },
                            enabled = temaId != index
                        ) {
                            Text(if (temaId == index) "Activo" else "Elegir")
                        }
                    }
                }
            }
        }
    }
}
