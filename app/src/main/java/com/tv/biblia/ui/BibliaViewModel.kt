package com.tv.biblia.ui

import android.app.Application
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tv.biblia.data.Libro
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

sealed interface BibliaUiState {
    data object Cargando : BibliaUiState
    data class Listo(val libros: List<Libro>) : BibliaUiState
    data class Error(val mensaje: String) : BibliaUiState
}

class BibliaViewModel(app: Application) : AndroidViewModel(app) {

    private val _estado = MutableStateFlow<BibliaUiState>(BibliaUiState.Cargando)
    val estado: StateFlow<BibliaUiState> = _estado.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    private val indiceBusqueda =
        CompletableDeferred<IndiceBusquedaBiblia>()

    init {
        cargarBiblia()
    }

    suspend fun buscar(consulta: String): List<ResultadoBusqueda> {
        return withContext(Dispatchers.Default) {
            indiceBusqueda.await().buscar(consulta)
        }
    }

    private fun cargarBiblia() {
        viewModelScope.launch {
            val inicioTotal = SystemClock.elapsedRealtime()

            try {
                val inicioLectura = SystemClock.elapsedRealtime()

                val texto = withContext(Dispatchers.IO) {
                    getApplication<Application>().assets
                        .open("biblia_slim.json")
                        .bufferedReader()
                        .use { it.readText() }
                }

                val tiempoLectura =
                    SystemClock.elapsedRealtime() - inicioLectura

                val inicioConversion = SystemClock.elapsedRealtime()

                val libros = withContext(Dispatchers.Default) {
                    json.decodeFromString<List<Libro>>(texto)
                }

                val tiempoConversion =
                    SystemClock.elapsedRealtime() - inicioConversion

                val tiempoCarga =
                    SystemClock.elapsedRealtime() - inicioTotal

                Log.i(
                    "BibliaTV_Load",
                    "JSON leído: ${tiempoLectura} ms | " +
                        "Conversión: ${tiempoConversion} ms | " +
                        "Carga inicial: ${tiempoCarga} ms | " +
                        "Libros: ${libros.size} | " +
                        "Tamaño: ${texto.length} caracteres"
                )

                // La aplicación ya puede mostrar el menú.
                _estado.value = BibliaUiState.Listo(libros)

                // El índice se prepara en segundo plano.
                viewModelScope.launch(Dispatchers.Default) {
                    val inicioIndice = SystemClock.elapsedRealtime()

                    try {
                        val indice = IndiceBusquedaBiblia.crear(libros)
                        indiceBusqueda.complete(indice)

                        val tiempoIndice =
                            SystemClock.elapsedRealtime() - inicioIndice

                        Log.i(
                            "BibliaTV_Load",
                            "Índice de búsqueda preparado: ${tiempoIndice} ms"
                        )
                    } catch (e: Throwable) {
                        indiceBusqueda.completeExceptionally(e)
                        Log.e(
                            "BibliaTV_Load",
                            "Error preparando el índice",
                            e
                        )
                    }
                }

            } catch (e: Throwable) {
                Log.e("BibliaTV_Load", "Error cargando la Biblia", e)

                _estado.value = BibliaUiState.Error(
                    "${e.javaClass.simpleName}: ${e.message ?: "Error sin mensaje"}"
                )
            }
        }
    }
}
