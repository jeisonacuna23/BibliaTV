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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
        containerColor = Color(0xFFF5F6F8),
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val alturaVista = (maxHeight * 0.29f).coerceIn(145.dp, 205.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                // Campos de edición
                if (editable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = textoActual,
                            onValueChange = { textoActual = it },
                            modifier = Modifier.weight(2.2f),
                            label = { Text("Versículo", fontSize = 12.sp) },
                            minLines = 2,
                            maxLines = 3,
                            textStyle = MaterialTheme.typography.bodySmall,
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = referenciaActual,
                            onValueChange = { referenciaActual = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Referencia", fontSize = 12.sp) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall,
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                // Vista previa
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "VISTA PREVIA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF68717D),
                        letterSpacing = 1.sp
                    )
                    Text(
                        "3:4 · PNG",
                        fontSize = 10.sp,
                        color = Color(0xFF68717D)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(alturaVista),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(fondo.color)
                            .padding(horizontal = 13.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = when (alineacion) {
                                TextAlign.Start -> Alignment.Start
                                TextAlign.End -> Alignment.End
                                else -> Alignment.CenterHorizontally
                            },
                            verticalArrangement = Arrangement.Center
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
                                                  .fillMaxWidth()
                                                  .offset(x = (dx * grosorContorno).dp, y = (dy * grosorContorno).dp),
                                              style = estiloTexto.copy(
                                                  color = colorContorno,
                                                  shadow = null
                                              )
                                          )
                                      }
                                  }

                                  Text(
                                      text = textoActual,
                                      modifier = Modifier.fillMaxWidth(),
                                      color = colorTexto,
                                      style = estiloTexto
                                  )
                              }

                            Text(
                                text = referenciaActual,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 9.dp),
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

                            Text(
                                text = "REINA-VALERA 1960",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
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

                // Fondos
                FilaEtiqueta("FONDO")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    fondos.forEachIndexed { index, opcion ->
                        FilterChip(
                            selected = fondoElegido == index,
                            onClick = {
                                fondoElegido = index
                                colorTextoManual = null
                            },
                            label = {
                                Text(opcion.nombre, fontSize = 10.sp)
                            },
                            modifier = Modifier.weight(1f),
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(opcion.color)
                                )
                            }
                        )
                    }
                }

                // Tipografía
                FilaEtiqueta("TIPOGRAFÍA")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    fuentes.forEachIndexed { index, opcion ->
                        FilterChip(
                            selected = fuenteElegida == index,
                            onClick = { fuenteElegida = index },
                            label = {
                                Text(opcion.nombre, fontSize = 10.sp)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Tamaño de letra
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tamaño",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(57.dp)
                    )
                    Slider(
                        value = tamanoTexto,
                        onValueChange = { tamanoTexto = it },
                        valueRange = 14f..34f,
                        steps = 19,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${tamanoTexto.toInt()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(28.dp),
                        textAlign = TextAlign.End
                    )
                }

                // Alineación
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Alinear",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(57.dp)
                    )

                    listOf(
                        "Izquierda" to TextAlign.Start,
                        "Centro" to TextAlign.Center,
                        "Derecha" to TextAlign.End
                    ).forEach { (nombre, valor) ->
                        FilterChip(
                            selected = alineacion == valor,
                            onClick = { alineacion = valor },
                            label = { Text(nombre, fontSize = 10.sp) }
                        )
                    }
                }

                // Efectos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "Efectos",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilterChip(
                        selected = sombraActiva,
                        onClick = { sombraActiva = !sombraActiva },
                        label = { Text("Sombra", fontSize = 10.sp) }
                    )
                    FilterChip(
                        selected = contornoActivo,
                        onClick = { contornoActivo = !contornoActivo },
                        label = { Text("Contorno", fontSize = 10.sp) }
                    )
                    if (contornoActivo) {
                        Text(
                            "${grosorContorno.toInt()}",
                            fontSize = 10.sp
                        )
                        Slider(
                            value = grosorContorno,
                            onValueChange = { grosorContorno = it },
                            valueRange = 1f..4f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Color de letra
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        "Letra",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilterChip(
                        selected = colorTextoManual == null,
                        onClick = { colorTextoManual = null },
                        label = { Text("Auto", fontSize = 10.sp) }
                    )
                    coloresTexto.forEach { (nombre, color) ->
                        FilterChip(
                            selected = colorTextoManual == color,
                            onClick = { colorTextoManual = color },
                            label = { Text(nombre, fontSize = 10.sp) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(color)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = false))

                // Guardar imagen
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
                                    grosorContorno = grosorContorno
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
                        .height(43.dp),
                    enabled = !guardando && textoActual.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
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
}

@Composable
private fun FilaEtiqueta(texto: String) {
    Text(
        texto,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF68717D),
        letterSpacing = 0.8.sp
    )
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
    grosorContorno: Float
): Uri? {
    val ancho = 1080
    val alto = 1440
    val margen = 90
    val anchoTexto = ancho - margen * 2
    val escala = ancho / 420f
    val altoDisponible = alto - margen * 2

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

        val distribucion = crearDistribucion(
            texto,
            pintura,
            1.43f
        )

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
            "REINA-VALERA 1960",
            pinturaVersion
        )

        val espacioReferencia = 9f * escala
        val espacioVersion = 4f * escala

        val altoTotal =
            distribucion.height +
            espacioReferencia +
            distribucionReferencia.height +
            espacioVersion +
            distribucionVersion.height

        val factorAjuste = minOf(
            1f,
            altoDisponible.toFloat() / altoTotal.coerceAtLeast(1f)
        )

        val inicioTexto = (alto - altoTotal) / 2f

        fun dibujarDistribucion(
            layout: StaticLayout,
            pinturaDibujo: TextPaint,
            posicionY: Float
        ) {
            canvas.save()
            canvas.translate(margen.toFloat(), posicionY)
            layout.draw(canvas)
            canvas.restore()
        }

        canvas.save()

        if (factorAjuste < 1f) {
            canvas.scale(
                factorAjuste,
                factorAjuste,
                ancho / 2f,
                alto / 2f
            )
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
                pinturaContorno,
                inicioTexto
            )
        }

        dibujarDistribucion(
            distribucion,
            pintura,
            inicioTexto
        )

        val posicionReferencia =
            inicioTexto + distribucion.height + espacioReferencia

        dibujarDistribucion(
            distribucionReferencia,
            pinturaReferencia,
            posicionReferencia
        )

        val posicionVersion =
            posicionReferencia + distribucionReferencia.height + espacioVersion

        dibujarDistribucion(
            distribucionVersion,
            pinturaVersion,
            posicionVersion
        )

        canvas.restore()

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
        }
    } finally {
        bitmap.recycle()
    }
}
