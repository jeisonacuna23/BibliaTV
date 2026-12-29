package com.tv.biblia.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PantallaProyeccion(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val preferencias = remember(context) {
        context.getSharedPreferences(
            "biblia_tv_proyeccion",
            Context.MODE_PRIVATE
        )
    }

    var direccion by remember(preferencias) {
        mutableStateOf(preferencias.getString("direccion", "") ?: "")
    }

    var puerto by remember(preferencias) {
        mutableStateOf(preferencias.getString("puerto", "47825") ?: "47825")
    }

    var pin by remember(preferencias) {
        mutableStateOf(preferencias.getString("pin", "") ?: "")
    }

    val estado by ProyeccionManager.estado.collectAsState()
    val conectado by ProyeccionManager.conectado.collectAsState()
    val activa by ProyeccionManager.activa.collectAsState()

    val intentando = estado == "Conectando..." ||
        estado == "Reconectando..." ||
        estado == "Conexión perdida. Reintentando..."

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Proyección") },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Icon(
                imageVector = Icons.Default.Cast,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(64.dp)
            )

            Text(
                text = "Conecta BibliaTV con la computadora de proyección.",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "La conexión se mantiene al navegar por las demás secciones de BibliaTV. No necesitas Internet.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = {
                    direccion = it.trim()
                    preferencias.edit()
                        .putString("direccion", direccion)
                        .apply()
                },
                label = { Text("Dirección IP de la computadora") },
                placeholder = { Text("Ej. 192.168.43.120") },
                singleLine = true,
                enabled = !activa,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = puerto,
                onValueChange = {
                    puerto = it.filter(Char::isDigit).take(5)
                    preferencias.edit()
                        .putString("puerto", puerto)
                        .apply()
                },
                label = { Text("Puerto") },
                singleLine = true,
                enabled = !activa,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pin,
                onValueChange = {
                    pin = it.filter(Char::isDigit).take(6)
                    preferencias.edit()
                        .putString("pin", pin)
                        .apply()
                },
                label = { Text("PIN de emparejamiento") },
                placeholder = { Text("Seis dígitos") },
                singleLine = true,
                enabled = !activa,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (!activa) {
                Button(
                    onClick = {
                        val numeroPuerto = puerto.toIntOrNull()

                        if (
                            direccion.isBlank() ||
                            pin.length != 6 ||
                            numeroPuerto == null ||
                            numeroPuerto !in 1..65535
                        ) {
                            return@Button
                        }

                        ProyeccionManager.conectar(
                            direccion,
                            numeroPuerto,
                            pin
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Conectar con la computadora")
                }
            } else {
                Button(
                    onClick = {
                        ProyeccionManager.desconectar()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Desconectar")
                }
            }

            if (intentando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estado: ",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = estado,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (conectado)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
