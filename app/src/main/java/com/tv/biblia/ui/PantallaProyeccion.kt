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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PantallaProyeccion(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val preferencias = remember(context) {
        context.getSharedPreferences("biblia_tv_proyeccion", Context.MODE_PRIVATE)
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
    var estado by remember { mutableStateOf("Sin conexión") }
    var conectando by remember { mutableStateOf(false) }
    var conectado by remember { mutableStateOf<Socket?>(null) }

    val scope = rememberCoroutineScope()

    DisposableEffect(conectado) {
        onDispose {
            try { conectado?.close() } catch (_: Exception) { }
        }
    }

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
                text = "Ambos dispositivos deben estar conectados a la misma red Wi-Fi. No necesitas Internet.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = direccion,
                onValueChange = {
                    direccion = it.trim()
                    preferencias.edit().putString("direccion", direccion).apply()
                },
                label = { Text("Dirección IP de la computadora") },
                placeholder = { Text("Ej. 192.168.43.120") },
                singleLine = true,
                enabled = conectado == null && !conectando,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = puerto,
                onValueChange = {
                    puerto = it.filter(Char::isDigit).take(5)
                    preferencias.edit().putString("puerto", puerto).apply()
                },
                label = { Text("Puerto") },
                singleLine = true,
                enabled = conectado == null && !conectando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pin,
                onValueChange = {
                    pin = it.filter(Char::isDigit).take(6)
                    preferencias.edit().putString("pin", pin).apply()
                },
                label = { Text("PIN de emparejamiento") },
                placeholder = { Text("Seis dígitos") },
                singleLine = true,
                enabled = conectado == null && !conectando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val numeroPuerto = puerto.toIntOrNull()

                    if (direccion.isBlank() || pin.length != 6 ||
                        numeroPuerto == null || numeroPuerto !in 1..65535
                    ) {
                        estado = "Revisa la IP, el puerto y el PIN."
                    } else {
                        conectando = true
                        estado = "Conectando..."

                        scope.launch {
                            try {
                                val nuevoSocket = withContext(Dispatchers.IO) {
                                    val socket = Socket()
                                    try {
                                        socket.connect(
                                            InetSocketAddress(
                                                direccion,
                                                numeroPuerto
                                            ),
                                            5000
                                        )
                                        socket.soTimeout = 7000

                                        val lector = BufferedReader(
                                            InputStreamReader(
                                                socket.getInputStream(),
                                                StandardCharsets.UTF_8
                                            )
                                        )
                                        val escritor = BufferedWriter(
                                            OutputStreamWriter(
                                                socket.getOutputStream(),
                                                StandardCharsets.UTF_8
                                            )
                                        )

                                        val saludo = lector.readLine()
                                        if (saludo != "BIBLIATV|PIN_REQUIRED") {
                                            throw Exception("Respuesta inesperada de BibliaTV.")
                                        }

                                        escritor.write("PAIR|$pin\r\n")
                                        escritor.flush()

                                        val respuesta = lector.readLine()
                                        if (respuesta != "OK|CONECTADO") {
                                            throw Exception(
                                                if (respuesta == "ERROR|PIN")
                                                    "PIN incorrecto."
                                                else "La computadora rechazó la conexión."
                                            )
                                        }

                                        socket.soTimeout = 0
                                        socket
                                    } catch (e: Exception) {
                                        try { socket.close() } catch (_: Exception) { }
                                        throw e
                                    }
                                }

                                conectado = nuevoSocket
                                estado = "Conectado correctamente con BibliaTV."
                            } catch (e: Exception) {
                                estado = "No se pudo conectar: ${e.message ?: "Error de red"}"
                            } finally {
                                conectando = false
                            }
                        }
                    }
                },
                enabled = conectado == null && !conectando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (conectando) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Conectar con la computadora")
                }
            }

            if (conectado != null) {
                Button(
                    onClick = {
                        try { conectado?.close() } catch (_: Exception) { }
                        conectado = null
                        estado = "Conexión cerrada."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Desconectar")
                }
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
                        color = if (conectado != null)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
