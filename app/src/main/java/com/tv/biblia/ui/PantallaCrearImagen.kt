package com.tv.biblia.ui

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.tv.biblia.R
import com.tv.biblia.theme.Lora
import com.tv.biblia.theme.Montserrat
import com.tv.biblia.theme.Nunito
import com.tv.biblia.theme.PlayfairDisplay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class FondoImagen(
    val nombre: String,
    val color: Color,
    val colorTexto: Color
)

private data class FuenteImagen(
    val nombre: String,
    val familia: FontFamily,
    val recurso: Int
)

private enum class HerramientaImagen {
    Fondo, Texto, Alinear, Fuente, Efectos
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearImagen(
    texto: String,
    referencia: String,
    onBack: () -> Unit,
    editable: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var textoActual by remember { mutableStateOf(texto) }
    var referenciaActual by remember { mutableStateOf(referencia) }
    var versionActual by remember { mutableStateOf("REINA-VALERA 1960") }

    // Posiciones normalizadas: el centro de cada elemento dentro del lienzo.
    var posicionVersiculo by remember { mutableStateOf(Offset(0.5f, 0.38f)) }
    var posicionReferencia by remember { mutableStateOf(Offset(0.5f, 0.64f)) }
    var posicionVersion by remember { mutableStateOf(Offset(0.5f, 0.73f)) }

    var elementoSeleccionado by remember { mutableStateOf("versiculo") }
    var tamanoLienzo by remember { mutableStateOf(IntSize.Zero) }
    var elementoEnMovimiento by remember { mutableStateOf(false) }


    val fondos = listOf(
        FondoImagen("Marfil", Color(0xFFF8F1E7), Color(0xFF342D29)),
        FondoImagen("Rosa", Color(0xFFF5E3E5), Color(0xFF49343A)),
        FondoImagen("Verde", Color(0xFFE4EEE5), Color(0xFF304638)),
        FondoImagen("Azul", Color(0xFFE3EBF3), Color(0xFF304354)),
        FondoImagen("Lavanda", Color(0xFFECE5F2), Color(0xFF40364D)),
        FondoImagen("Arena", Color(0xFFF0E6D5), Color(0xFF493D2E))
    )

    val fuentes = listOf(
        FuenteImagen("Nunito", Nunito, R.font.nunito_regular),
        FuenteImagen("Lora", Lora, R.font.lora),
        FuenteImagen("Playfair", PlayfairDisplay, R.font.playfair_display),
        FuenteImagen("Montserrat", Montserrat, R.font.montserrat)
    )

    val coloresTexto = listOf(
        "Tinta" to Color(0xFF292522),
        "Blanco" to Color(0xFFFFFFFF),
        "Azul" to Color(0xFF243D59),
        "Vino" to Color(0xFF713B48)
    )

    var fondoElegido by remember { mutableIntStateOf(0) }
    var fuenteElegida by remember { mutableIntStateOf(0) }
    var colorTextoManual by remember { mutableStateOf<Color?>(null) }
    var tamanoTexto by remember { mutableFloatStateOf(19f) }
    var alineacion by remember { mutableStateOf(TextAlign.Center) }
    var sombraActiva by remember { mutableStateOf(true) }
    var contornoActivo by remember { mutableStateOf(false) }
    var grosorContorno by remember { mutableFloatStateOf(1.5f) }
    var herramientaAbierta by remember { mutableStateOf<HerramientaImagen?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val fondo = fondos[fondoElegido]
    val fuente = fuentes[fuenteElegida]
    val colorTexto = colorTextoManual ?: fondo.colorTexto
    val colorContorno = if (colorTexto.luminance() > 0.5f) {
        Color(0xFF292522)
    } else {
        Color.White
    }

    Scaffold(
        containerColor = Color(0xFFF3F4F6),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Crear imagen",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val anchoLienzo = minOf(maxWidth - 8.dp, maxHeight * 0.75f)
                val anchoMaximoTexto = anchoLienzo - 36.dp

                Box(
                    modifier = Modifier
                        .width(anchoLienzo)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(fondo.color)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                        .onSizeChanged { tamanoLienzo = it }
                ) {
                    val estiloTexto = TextStyle(
                        fontFamily = fuente.familia,
                        fontSize = tamanoTexto.sp,
                        lineHeight = (tamanoTexto * 1.43f).sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = alineacion,
                        shadow = if (sombraActiva) {
                            Shadow(
                                color = Color.Black.copy(alpha = 0.35f),
                                offset = Offset(1.5f, 2.5f),
                                blurRadius = 4f
                            )
                        } else null
                    )

                    Canvas(modifier = Modifier.matchParentSize()) {
                        if (elementoEnMovimiento) {
                            drawLine(
                                color = Color(0xFF8B5CF6).copy(alpha = 0.85f),
                                start = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
                                end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    }

                    ElementoImagenMovible(
                        posicion = posicionVersiculo,
                        tamanoLienzo = tamanoLienzo,
                        seleccionado = elementoSeleccionado == "versiculo",
                        alSeleccionar = { elementoSeleccionado = "versiculo" },
                        alMover = { posicionVersiculo = it },
                        alArrastrar = { elementoEnMovimiento = it }
                    ) {
                        Box {
                            if (contornoActivo) {
                                listOf(
                                    -1 to -1, 0 to -1, 1 to -1,
                                    -1 to 0, 1 to 0,
                                    -1 to 1, 0 to 1, 1 to 1
                                ).forEach { (dx, dy) ->
                                    Text(
                                        text = textoActual,
                                        modifier = Modifier
                                            .widthIn(max = anchoMaximoTexto)
                                            .offset(
                                                x = (dx * grosorContorno).dp,
                                                y = (dy * grosorContorno).dp
                                            ),
                                        style = estiloTexto.copy(
                                            color = colorContorno,
                                            shadow = null
                                        )
                                    )
                                }
                            }

                            Text(
                                text = textoActual,
                                modifier = Modifier.widthIn(max = anchoMaximoTexto),
                                color = colorTexto,
                                style = estiloTexto
                            )
                        }
                    }

                    ElementoImagenMovible(
                        posicion = posicionReferencia,
                        tamanoLienzo = tamanoLienzo,
                        seleccionado = elementoSeleccionado == "referencia",
                        alSeleccionar = { elementoSeleccionado = "referencia" },
                        alMover = { posicionReferencia = it },
                        alArrastrar = { elementoEnMovimiento = it }
                    ) {
                        Text(
                            text = referenciaActual,
                            modifier = Modifier.widthIn(max = anchoMaximoTexto),
                            color = colorTexto,
                            fontFamily = fuente.familia,
                            fontSize = (tamanoTexto * 0.72f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = alineacion,
                            style = TextStyle(
                                shadow = if (sombraActiva) {
                                    Shadow(
                                        Color.Black.copy(alpha = 0.25f),
                                        Offset(1f, 1.5f),
                                        3f
                                    )
                                } else null
                            )
                        )
                    }

                    ElementoImagenMovible(
                        posicion = posicionVersion,
                        tamanoLienzo = tamanoLienzo,
                        seleccionado = elementoSeleccionado == "version",
                        alSeleccionar = { elementoSeleccionado = "version" },
                        alMover = { posicionVersion = it },
                        alArrastrar = { elementoEnMovimiento = it }
                    ) {
                        Text(
                            text = versionActual,
                            modifier = Modifier.widthIn(max = anchoMaximoTexto),
                            color = colorTexto.copy(alpha = 0.72f),
                            fontFamily = fuente.familia,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp,
                            textAlign = alineacion
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val herramientas = listOf(
                    Triple(HerramientaImagen.Fondo, "Fondo", Icons.Filled.Palette),
                    Triple(HerramientaImagen.Texto, "Texto", Icons.Filled.TextFields),
                    Triple(HerramientaImagen.Alinear, "Alinear", Icons.Filled.FormatAlignCenter),
                    Triple(HerramientaImagen.Fuente, "Fuente", Icons.Filled.FontDownload),
                    Triple(HerramientaImagen.Efectos, "Efectos", Icons.Filled.Tune)
                )

                herramientas.forEach { (tipo, nombre, icono) ->
                    FilterChip(
                        selected = herramientaAbierta == tipo,
                        onClick = {
                            herramientaAbierta =
                                if (herramientaAbierta == tipo) null else tipo
                        },
                        label = {
                            Text(nombre, fontSize = 9.sp, maxLines = 1)
                        },
                        leadingIcon = {
                            Icon(
                                icono,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            if (herramientaAbierta != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 7.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        when (herramientaAbierta) {
                            HerramientaImagen.Fondo -> {
                                Text(
                                    "Seleccionar fondo",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    fondos.forEachIndexed { index, opcion ->
                                        FilterChip(
                                            selected = fondoElegido == index,
                                            onClick = {
                                                fondoElegido = index
                                                colorTextoManual = null
                                            },
                                            label = {
                                                Text(
                                                    opcion.nombre,
                                                    fontSize = 8.sp,
                                                    maxLines = 1
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            HerramientaImagen.Texto -> {
                                Text(
                                    "Texto y color",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if (editable) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = textoActual,
                                            onValueChange = { textoActual = it },
                                            modifier = Modifier.weight(2f),
                                            label = { Text("Versículo", fontSize = 10.sp) },
                                            minLines = 1,
                                            maxLines = 2,
                                            textStyle = MaterialTheme.typography.bodySmall,
                                            shape = RoundedCornerShape(9.dp)
                                        )
                                        OutlinedTextField(
                                            value = referenciaActual,
                                            onValueChange = { referenciaActual = it },
                                            modifier = Modifier.weight(1f),
                                            label = { Text("Referencia", fontSize = 10.sp) },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodySmall,
                                            shape = RoundedCornerShape(9.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = versionActual,
                                    onValueChange = { versionActual = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Versión bíblica", fontSize = 10.sp) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall,
                                    shape = RoundedCornerShape(9.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tamaño", fontSize = 10.sp)
                                    Slider(
                                        value = tamanoTexto,
                                        onValueChange = { tamanoTexto = it },
                                        valueRange = 14f..34f,
                                        steps = 19,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                    )
                                    Text(
                                        tamanoTexto.toInt().toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    FilterChip(
                                        selected = colorTextoManual == null,
                                        onClick = { colorTextoManual = null },
                                        label = { Text("Auto", fontSize = 9.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    coloresTexto.forEach { (nombre, color) ->
                                        FilterChip(
                                            selected = colorTextoManual == color,
                                            onClick = { colorTextoManual = color },
                                            label = {
                                                Text(nombre, fontSize = 9.sp)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            HerramientaImagen.Alinear -> {
                                Text(
                                    "Alineación del texto",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Izquierda" to TextAlign.Start,
                                        "Centro" to TextAlign.Center,
                                        "Derecha" to TextAlign.End
                                    ).forEach { (nombre, valor) ->
                                        FilterChip(
                                            selected = alineacion == valor,
                                            onClick = { alineacion = valor },
                                            label = { Text(nombre, fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "Centrar elementos horizontalmente",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = posicionVersiculo.x == 0.5f,
                                        onClick = {
                                            posicionVersiculo = posicionVersiculo.copy(x = 0.5f)
                                        },
                                        label = { Text("Versículo", fontSize = 9.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = posicionReferencia.x == 0.5f,
                                        onClick = {
                                            posicionReferencia = posicionReferencia.copy(x = 0.5f)
                                        },
                                        label = { Text("Referencia", fontSize = 9.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = posicionVersion.x == 0.5f,
                                        onClick = {
                                            posicionVersion = posicionVersion.copy(x = 0.5f)
                                        },
                                        label = { Text("Versión", fontSize = 9.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = posicionVersiculo.x == 0.5f &&
                                            posicionReferencia.x == 0.5f &&
                                            posicionVersion.x == 0.5f,
                                        onClick = {
                                            posicionVersiculo = posicionVersiculo.copy(x = 0.5f)
                                            posicionReferencia = posicionReferencia.copy(x = 0.5f)
                                            posicionVersion = posicionVersion.copy(x = 0.5f)
                                        },
                                        label = { Text("Los tres", fontSize = 9.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            HerramientaImagen.Fuente -> {
                                Text(
                                    "Familia tipográfica",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    fuentes.forEachIndexed { index, opcion ->
                                        FilterChip(
                                            selected = fuenteElegida == index,
                                            onClick = { fuenteElegida = index },
                                            label = {
                                                Text(
                                                    opcion.nombre,
                                                    fontSize = 9.sp,
                                                    maxLines = 1
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            HerramientaImagen.Efectos -> {
                                Text(
                                    "Efectos visuales",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = sombraActiva,
                                        onClick = { sombraActiva = !sombraActiva },
                                        label = { Text("Sombra", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = contornoActivo,
                                        onClick = { contornoActivo = !contornoActivo },
                                        label = { Text("Contorno", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (contornoActivo) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Grosor", fontSize = 10.sp)
                                        Slider(
                                            value = grosorContorno,
                                            onValueChange = { grosorContorno = it },
                                            valueRange = 1f..4f,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(30.dp)
                                        )
                                        Text(
                                            grosorContorno.toInt().toString(),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            null -> Unit
                        }
                    }
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        guardando = true
                        mensaje = ""

                        val resultado = withContext(Dispatchers.IO) {
                            guardarImagenBiblica(
                                context = context,
                                texto = textoActual,
                                referencia = referenciaActual,
                                colorFondo = fondo.color,
                                colorTexto = colorTexto,
                                fuenteId = fuente.recurso,
                                tamanoTextoSp = tamanoTexto,
                                alineacion = alineacion,
                                sombraActiva = sombraActiva,
                                contornoActivo = contornoActivo,
                                grosorContorno = grosorContorno,
                                version = versionActual,
                                posicionVersiculo = posicionVersiculo,
                                posicionReferencia = posicionReferencia,
                                posicionVersion = posicionVersion
                            )
                        }

                        guardando = false
                        mensaje = if (resultado != null) {
                            "Imagen guardada en Imágenes/BibliaTV."
                        } else {
                            "No se pudo guardar la imagen. Inténtalo de nuevo."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),
                enabled = !guardando && textoActual.isNotBlank(),
                shape = RoundedCornerShape(11.dp)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        "Guardando...",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                } else {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null
                    )
                    Text(
                        "Guardar imagen",
                        modifier = Modifier.padding(start = 7.dp)
                    )
                }
            }

            if (mensaje.isNotEmpty()) {
                Text(
                    text = mensaje,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 10.sp,
                    color = if (mensaje.startsWith("Imagen")) {
                        Color(0xFF287A45)
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}


@Composable
private fun ElementoImagenMovible(
    posicion: Offset,
    tamanoLienzo: IntSize,
    seleccionado: Boolean,
    alSeleccionar: () -> Unit,
    alMover: (Offset) -> Unit,
    alArrastrar: (Boolean) -> Unit,
    contenido: @Composable () -> Unit
) {
    var tamanoElemento by remember { mutableStateOf(IntSize.Zero) }
    val posicionActual by rememberUpdatedState(posicion)
    val moverActual by rememberUpdatedState(alMover)
    val seleccionarActual by rememberUpdatedState(alSeleccionar)
    val arrastrarActual by rememberUpdatedState(alArrastrar)

    Box(
        modifier = Modifier
            .onSizeChanged { tamanoElemento = it }
            .offset {
                val espacioX = (tamanoLienzo.width - tamanoElemento.width).coerceAtLeast(0)
                val espacioY = (tamanoLienzo.height - tamanoElemento.height).coerceAtLeast(0)
                IntOffset(
                    (posicion.x.coerceIn(0f, 1f) * espacioX).roundToInt(),
                    (posicion.y.coerceIn(0f, 1f) * espacioY).roundToInt()
                )
            }
            .clickable { seleccionarActual() }
            .pointerInput(tamanoLienzo, tamanoElemento) {
                detectDragGestures(
                    onDragStart = { seleccionarActual(); arrastrarActual(true) },
                    onDragEnd = { arrastrarActual(false) },
                    onDragCancel = { arrastrarActual(false) },
                    onDrag = { cambio, desplazamiento ->
                        cambio.consume()

                        val espacioX =
                            (tamanoLienzo.width - tamanoElemento.width).coerceAtLeast(0)
                        val espacioY =
                            (tamanoLienzo.height - tamanoElemento.height).coerceAtLeast(0)

                        val actual = posicionActual

                        val nuevoX = if (espacioX > 0) {
                            (actual.x + desplazamiento.x / espacioX)
                                .coerceIn(0f, 1f)
                        } else 0f

                        val nuevoY = if (espacioY > 0) {
                            (actual.y + desplazamiento.y / espacioY)
                                .coerceIn(0f, 1f)
                        } else 0f

                        moverActual(Offset(nuevoX, nuevoY))
                    }
                )
            }
            .then(
                if (seleccionado) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = Color(0xFF8B5CF6),
                        shape = RoundedCornerShape(5.dp)
                    )
                } else Modifier
            )
            .padding(if (seleccionado) 3.dp else 0.dp)
    ) {
        contenido()
    }
}

private fun guardarImagenBiblica(
    context: android.content.Context,
    texto: String,
    referencia: String,
    colorFondo: Color,
    colorTexto: Color,
    fuenteId: Int,
    tamanoTextoSp: Float,
    alineacion: TextAlign,
    sombraActiva: Boolean,
    contornoActivo: Boolean,
    grosorContorno: Float,
    version: String,
    posicionVersiculo: Offset,
    posicionReferencia: Offset,
    posicionVersion: Offset
): Uri? {
    val ancho = 1080
    val alto = 1440
    val margen = 90
    val anchoTexto = ancho - margen * 2
    val altoDisponible = alto - margen * 2
    val escala = ancho / 420f

    val bitmap = Bitmap.createBitmap(
        ancho,
        alto,
        Bitmap.Config.ARGB_8888
    )

    try {
        val canvas = Canvas(bitmap)
        canvas.drawColor(colorFondo.toArgb())

        val typeface = ResourcesCompat.getFont(context, fuenteId)
            ?: Typeface.DEFAULT

        val alineacionLayout = when (alineacion) {
            TextAlign.Start -> Layout.Alignment.ALIGN_NORMAL
            TextAlign.End -> Layout.Alignment.ALIGN_OPPOSITE
            else -> Layout.Alignment.ALIGN_CENTER
        }

        fun crearDistribucion(
            contenido: String,
            pintura: TextPaint,
            multiplicadorLinea: Float = 1f
        ): StaticLayout {
            val textoSeguro = contenido.ifBlank { " " }

            return StaticLayout.Builder
                .obtain(textoSeguro, 0, textoSeguro.length, pintura, anchoTexto)
                .setAlignment(alineacionLayout)
                .setIncludePad(false)
                .setLineSpacing(0f, multiplicadorLinea)
                .build()
        }

        val pintura = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTexto.toArgb()
            textSize = tamanoTextoSp * escala
            this.typeface = typeface
            style = Paint.Style.FILL

            if (sombraActiva) {
                setShadowLayer(
                    10f,
                    4f,
                    6f,
                    android.graphics.Color.argb(85, 0, 0, 0)
                )
            }
        }

        val distribucion = crearDistribucion(texto, pintura, 1.43f)

        val pinturaReferencia = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTexto.toArgb()
            textSize = pintura.textSize * 0.72f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)

            if (sombraActiva) {
                setShadowLayer(
                    8f,
                    2.5f,
                    4f,
                    android.graphics.Color.argb(65, 0, 0, 0)
                )
            }
        }

        val distribucionReferencia = crearDistribucion(
            referencia,
            pinturaReferencia
        )

        val pinturaVersion = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorTexto.toArgb()
            alpha = 185
            textSize = 8f * escala
            this.typeface = typeface
        }

        val distribucionVersion = crearDistribucion(
            version,
            pinturaVersion
        )

        fun dibujarDistribucion(
            layout: StaticLayout,
            posicion: Offset
        ) {
            var izquierda = Float.MAX_VALUE
            var derecha = Float.MIN_VALUE

            for (i in 0 until layout.lineCount) {
                izquierda = minOf(izquierda, layout.getLineLeft(i))
                derecha = maxOf(derecha, layout.getLineRight(i))
            }

            val anchoVisible = (derecha - izquierda)
                .coerceIn(0f, anchoTexto.toFloat())

            val desplazamientoAlineacion = when (alineacionLayout) {
                Layout.Alignment.ALIGN_CENTER ->
                    (anchoTexto - anchoVisible) / 2f
                Layout.Alignment.ALIGN_OPPOSITE ->
                    anchoTexto - anchoVisible
                else -> 0f
            }

            val espacioX = (anchoTexto - anchoVisible).coerceAtLeast(0f)
            val espacioY = (altoDisponible - layout.height).coerceAtLeast(0)

            val x = margen +
                posicion.x.coerceIn(0f, 1f) * espacioX -
                desplazamientoAlineacion

            val y = margen +
                posicion.y.coerceIn(0f, 1f) * espacioY

            canvas.save()
            canvas.translate(x, y)
            layout.draw(canvas)
            canvas.restore()
        }

        if (contornoActivo) {
            val pinturaContorno = TextPaint(pintura).apply {
                color = if (colorTexto.luminance() > 0.5f) {
                    android.graphics.Color.rgb(41, 37, 34)
                } else {
                    android.graphics.Color.WHITE
                }
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeWidth = grosorContorno * escala * 2f
                clearShadowLayer()
            }

            val distribucionContorno = crearDistribucion(
                texto,
                pinturaContorno,
                1.43f
            )

            dibujarDistribucion(
                distribucionContorno,
                posicionVersiculo
            )
        }

        dibujarDistribucion(distribucion, posicionVersiculo)
        dibujarDistribucion(distribucionReferencia, posicionReferencia)
        dibujarDistribucion(distribucionVersion, posicionVersion)

        val nombre = "BibliaTV_" +
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date()) + ".png"

        val valores = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, nombre)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/BibliaTV"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val coleccion = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        var uri: Uri? = null

        return try {
            uri = context.contentResolver.insert(coleccion, valores)
                ?: throw IllegalStateException("No se pudo crear el archivo")

            context.contentResolver.openOutputStream(uri)?.use { salida ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, salida)) {
                    throw IllegalStateException("No se pudo generar el PNG")
                }
            } ?: throw IllegalStateException("No se pudo abrir el archivo")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val finalizacion = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                context.contentResolver.update(uri, finalizacion, null, null)
            }

            uri
        } catch (error: Exception) {
            uri?.let {
                context.contentResolver.delete(it, null, null)
            }
            null
        } finally {
            bitmap.recycle()
        }
    } catch (error: Exception) {
        if (!bitmap.isRecycled) bitmap.recycle()
        return null
    }
}
