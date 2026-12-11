package com.tv.biblia.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun BibliaTVTheme(
    temaId: Int = 0,
    tamanoFuente: Int = 20,
    fuenteId: Int = 0,
    content: @Composable () -> Unit
) {
    val paleta = PaletasBiblia.getOrElse(temaId) {
        PaletasBiblia[0]
    }

    val esquema = lightColorScheme(
        primary = paleta.primario,
        onPrimary = Color.White,
        secondary = paleta.secundario,
        tertiary = paleta.primario,
        background = paleta.fondo,
        onBackground = paleta.texto,
        surface = paleta.fondo,
        onSurface = paleta.texto,
        surfaceVariant = paleta.fondo,
        onSurfaceVariant = paleta.texto,
        secondaryContainer = paleta.seleccion,
        onSecondaryContainer = paleta.texto,
        outline = paleta.borde
    )

    MaterialTheme(
        colorScheme = esquema,
        typography = obtenerTipografiaBiblia(tamanoFuente, fuenteId),
        content = content
    )
}
