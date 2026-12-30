package com.tv.biblia.ui

import android.util.Base64
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets

object ProyeccionManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _estado = MutableStateFlow("Sin conexión")
    val estado: StateFlow<String> = _estado

    private val _conectado = MutableStateFlow(false)
    val conectado: StateFlow<Boolean> = _conectado

    private val _activa = MutableStateFlow(false)
    val activa: StateFlow<Boolean> = _activa

    @Volatile
    private var activo = false

    @Volatile
    private var socketActual: Socket? = null

    @Volatile
    private var escritorActual: BufferedWriter? = null

    private val escrituraLock = Any()

    private var trabajo: Job? = null

    @Synchronized
    fun conectar(direccion: String, puerto: Int, pin: String) {
        if (activo) return

        activo = true
        _activa.value = true
        _conectado.value = false
        _estado.value = "Conectando..."

        trabajo = scope.launch {
            mantenerConexion(direccion, puerto, pin)
        }
    }

    @Synchronized
    fun desconectar() {
        activo = false
        _activa.value = false
        _conectado.value = false

        synchronized(escrituraLock) {
            escritorActual = null
        }

        try {
            socketActual?.close()
        } catch (_: Exception) {
        }

        socketActual = null
        trabajo?.cancel()
        trabajo = null
        _estado.value = "Desconectado"
    }

    fun proyectarVersiculo(referencia: String, texto: String): Boolean {
        if (!_conectado.value || !activo) return false

        val escritor = escritorActual ?: return false

        val referenciaCodificada = Base64.encodeToString(
            referencia.toByteArray(StandardCharsets.UTF_8),
            Base64.NO_WRAP
        )

        val textoCodificado = Base64.encodeToString(
            texto.toByteArray(StandardCharsets.UTF_8),
            Base64.NO_WRAP
        )

        return try {
            synchronized(escrituraLock) {
                if (escritorActual !== escritor || !_conectado.value) {
                    false
                } else {
                    escritor.write(
                        "VERSE|$referenciaCodificada|$textoCodificado\r\n"
                    )
                    escritor.flush()
                    true
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun mantenerConexion(
        direccion: String,
        puerto: Int,
        pin: String
    ) {
        var primerIntento = true

        while (activo) {
            var socket: Socket? = null
            var escritor: BufferedWriter? = null

            try {
                _estado.value = if (primerIntento) {
                    "Conectando..."
                } else {
                    "Reconectando..."
                }

                socket = Socket()
                socketActual = socket

                socket.connect(
                    InetSocketAddress(direccion, puerto),
                    5000
                )

                socket.soTimeout = 10000

                val lector = BufferedReader(
                    InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                    )
                )

                val nuevoEscritor = BufferedWriter(
                    OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8
                    )
                )
                escritor = nuevoEscritor

                val saludo = lector.readLine()

                if (saludo != "BIBLIATV|PIN_REQUIRED") {
                    throw IOException("Respuesta inesperada de BibliaTV.")
                }

                nuevoEscritor.write("PAIR|$pin\r\n")
                nuevoEscritor.flush()

                val respuesta = lector.readLine()

                if (respuesta == "ERROR|PIN") {
                    _estado.value = "PIN incorrecto. Revisa el PIN de Windows."
                    activo = false
                    _activa.value = false
                    return
                }

                if (respuesta != "OK|CONECTADO") {
                    throw IOException("La computadora rechazó la conexión.")
                }

                synchronized(escrituraLock) {
                    escritorActual = nuevoEscritor
                }

                _conectado.value = true
                _estado.value = "Conectado correctamente con BibliaTV."

                while (activo) {
                    synchronized(escrituraLock) {
                        if (escritorActual !== nuevoEscritor) {
                            throw IOException("La conexión ya no está disponible.")
                        }

                        nuevoEscritor.write("PING\r\n")
                        nuevoEscritor.flush()
                    }

                    val respuestaPing = lector.readLine()

                    if (respuestaPing != "PONG") {
                        throw IOException("Se perdió la comunicación con Windows.")
                    }

                    delay(4000)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _conectado.value = false

                if (activo) {
                    _estado.value = "Conexión perdida. Reintentando..."
                    delay(3000)
                }
            } finally {
                synchronized(escrituraLock) {
                    if (escritorActual === escritor) {
                        escritorActual = null
                    }
                }

                try {
                    socket?.close()
                } catch (_: Exception) {
                }

                if (socketActual === socket) {
                    socketActual = null
                }

                _conectado.value = false

                if (!activo) {
                    _activa.value = false
                }
            }

            primerIntento = false
        }
    }
}
