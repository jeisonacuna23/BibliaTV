package com.tv.biblia.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tv.biblia.R
import com.tv.biblia.storage.LecturaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object Rutas {
    const val INICIO = "inicio"
    const val LIBROS = "libros"
    const val CAPITULOS = "capitulos/{usfmLibro}"
    const val BUSQUEDA = "busqueda"
    const val RESULTADOS_BUSQUEDA = "resultados-busqueda"
    const val PROVERBIOS = "proverbios"
    const val SALMOS_DIARIOS = "salmos-diarios"
    const val MIS_RESALTADOS = "mis-resaltados"
    const val INFORMACION = "informacion"
    const val CONFIGURACION = "configuracion"
    const val PROYECCION = "proyeccion"
    const val CREAR_IMAGEN = "crear-imagen"
    const val VERSICULOS =
        "versiculos/{usfmLibro}/{numeroCapitulo}?verso={verso}"

    fun capitulos(usfm: String) = "capitulos/$usfm"

    fun versiculos(
        usfm: String,
        numero: Int,
        verso: Int? = null
    ) = "versiculos/$usfm/$numero?verso=${verso ?: -1}"
}

@Composable
fun AppBiblia(
    temaId: Int,
    tamanoFuente: Int,
    fuenteId: Int,
    onTemaChange: (Int) -> Unit,
    onTamanoFuenteChange: (Int) -> Unit,
    onFuenteChange: (Int) -> Unit,
    viewModel: BibliaViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val navController = rememberNavController()
    val context = LocalContext.current

    when (val e = estado) {
        is BibliaUiState.Cargando -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bibliatv_logo),
                        contentDescription = "Logo de BibliaTV",
                        modifier = Modifier.size(190.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "Preparando tu Biblia...",
                        color = MaterialTheme.colorScheme.primary
                    )
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        is BibliaUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Error al cargar la Biblia:\n${e.mensaje}")
            }
        }

        is BibliaUiState.Listo -> {
            val libros = e.libros

            NavHost(
                navController = navController,
                startDestination = Rutas.INICIO,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
            ) {
                composable(Rutas.INICIO) {
                    PantallaInicio(
                        onBiblia = {
                            navController.navigate(Rutas.LIBROS)
                        },
                        onBuscar = {
                            navController.navigate(Rutas.BUSQUEDA)
                        },
                        onVersiculo = {
                            navController.navigate(Rutas.PROVERBIOS)
                        },
                        onInformacion = {
                            navController.navigate(Rutas.INFORMACION)
                        },
                        onCrearImagen = {
                            navController.navigate(Rutas.CREAR_IMAGEN)
                        },
                        onConfiguracion = {
                            navController.navigate(Rutas.CONFIGURACION)
                        },
                        onProyeccion = {
                            navController.navigate(Rutas.PROYECCION)
                        },
                        onResaltados = {
                            navController.navigate(Rutas.MIS_RESALTADOS)
                        }
                    )
                }

                composable(Rutas.MIS_RESALTADOS) {
                    PantallaMisResaltados(
                        libros = libros,
                        onBack = { navController.popBackStack() },
                        onAbrir = { usfm, capitulo, verso ->
                            navController.navigate(
                                Rutas.versiculos(usfm, capitulo, verso)
                            )
                        }
                    )
                }

                composable(Rutas.LIBROS) {
                    PantallaLibros(
                        libros = libros,
                        onLibroClick = { libro ->
                            navController.navigate(Rutas.capitulos(libro.usfm))
                        },
                        onSearchClick = {
                            navController.navigate(Rutas.BUSQUEDA)
                        },
                        onProverbioClick = {
                            navController.navigate(Rutas.PROVERBIOS)
                        },
                        onSalmosClick = {
                            navController.navigate(Rutas.SALMOS_DIARIOS)
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Rutas.PROYECCION) {
                    PantallaProyeccion(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Rutas.INFORMACION) {
                    PantallaInformacion(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Rutas.CONFIGURACION) {
                    PantallaConfiguracion(
                        temaId = temaId,
                        tamanoFuente = tamanoFuente,
                        fuenteId = fuenteId,
                        onTemaChange = onTemaChange,
                        onTamanoFuenteChange = onTamanoFuenteChange,
                        onFuenteChange = onFuenteChange,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Rutas.CREAR_IMAGEN) { backStackEntry ->
                    val datosImagen = remember(backStackEntry) {
                        val anterior = navController.previousBackStackEntry?.savedStateHandle
                        val texto = anterior?.remove<String>("salmos_texto").orEmpty()
                        val referencia = anterior?.remove<String>("salmos_referencia").orEmpty()
                        texto to referencia
                    }

                    PantallaCrearImagen(
                        texto = datosImagen.first,
                        referencia = datosImagen.second,
                        onBack = { navController.popBackStack() },
                        editable = true
                    )
                }

                composable(Rutas.SALMOS_DIARIOS) {
                    val libroSalmos = libros.firstOrNull { it.usfm == "PSA" }

                    if (libroSalmos != null) {
                        PantallaSalmosDiarios(
                            libro = libroSalmos,
                            onBack = { navController.popBackStack() },
                            onCrearImagen = { texto, referencia ->
                                navController.currentBackStackEntry?.savedStateHandle?.set(
                                    "salmos_texto", texto
                                )
                                navController.currentBackStackEntry?.savedStateHandle?.set(
                                    "salmos_referencia", referencia
                                )
                                navController.navigate(Rutas.CREAR_IMAGEN)
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No se encontró el libro de Salmos.")
                        }
                    }
                }

                composable(Rutas.PROVERBIOS) {
                    val libroProverbios =
                        libros.firstOrNull { it.usfm == "PRO" }

                    if (libroProverbios != null) {
                        PantallaProverbio(
                            libro = libroProverbios,
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No se encontró el libro de Proverbios.")
                        }
                    }
                }

                composable(Rutas.BUSQUEDA) {
                    PantallaBusqueda(
                        onBack = { navController.popBackStack() },
                        onBuscar = { consulta ->
                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                "consulta_busqueda", consulta
                            )
                            navController.navigate(Rutas.RESULTADOS_BUSQUEDA)
                        }
                    )
                }

                composable(Rutas.RESULTADOS_BUSQUEDA) {
                    val consulta = navController.previousBackStackEntry
                        ?.savedStateHandle?.get<String>("consulta_busqueda").orEmpty()
                    PantallaResultadosBusqueda(
                        consulta = consulta,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onResultadoClick = { usfm, capitulo, verso ->
                            navController.navigate(
                                Rutas.versiculos(usfm, capitulo, verso)
                            )
                        }
                    )
                }

                composable(
                    route = Rutas.CAPITULOS,
                    arguments = listOf(
                        navArgument("usfmLibro") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val usfm = backStackEntry.arguments
                        ?.getString("usfmLibro").orEmpty()
                    val libro = libros.firstOrNull { it.usfm == usfm }

                    if (libro != null) {
                        PantallaCapitulos(
                            libro = libro,
                            onCapituloClick = { num ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    LecturaStore.guardar(context, libro.usfm, num)
                                }
                            },
                            onVersiculoClick = { capitulo, verso ->
                                navController.navigate(
                                    Rutas.versiculos(libro.usfm, capitulo, verso)
                                )
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable(
                    route = Rutas.VERSICULOS,
                    arguments = listOf(
                        navArgument("usfmLibro") {
                            type = NavType.StringType
                        },
                        navArgument("numeroCapitulo") {
                            type = NavType.IntType
                        },
                        navArgument("verso") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { backStackEntry ->
                    val usfm = backStackEntry.arguments
                        ?.getString("usfmLibro").orEmpty()
                    val num = backStackEntry.arguments
                        ?.getInt("numeroCapitulo") ?: 1
                    val verso = backStackEntry.arguments
                        ?.getInt("verso")?.takeIf { it > 0 }
                    val libro = libros.firstOrNull { it.usfm == usfm }

                    if (libro != null) {
                        PantallaVersiculos(
                            libro = libro,
                            numeroCapitulo = num,
                            libros = libros,
                            numeroVersiculoInicial = verso,
                            onBack = {
                                if (
                                    navController.previousBackStackEntry?.destination?.route == Rutas.MIS_RESALTADOS ||
                                    navController.previousBackStackEntry?.destination?.route == Rutas.RESULTADOS_BUSQUEDA ||
                                    navController.previousBackStackEntry?.destination?.route == Rutas.CAPITULOS
                                ) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate(Rutas.capitulos(usfm)) {
                                        popUpTo(Rutas.LIBROS) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onNavigateChapter = { nuevoUsfm, nuevoNumero ->
                                navController.navigate(
                                    Rutas.versiculos(nuevoUsfm, nuevoNumero)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
