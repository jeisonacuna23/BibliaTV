package com.tv.biblia.theme

import androidx.compose.ui.graphics.Color

data class BibliaPaleta(
    val primario: Color,
    val secundario: Color,
    val fondo: Color,
    val seleccion: Color,
    val barra: Color,
    val borde: Color,
    val texto: Color
)

val PaletasBiblia = listOf(
    BibliaPaleta(
        Color(0xFF1769D2), Color(0xFF3D8BEE),
        Color(0xFFF2F7FF), Color(0xFFDCEBFF),
        Color(0xFF1558B0), Color(0xFFD7E6FA),
        Color(0xFF172B4D)
    ),
    BibliaPaleta(
        Color(0xFF287A55), Color(0xFF4C9A73),
        Color(0xFFF2F8F4), Color(0xFFDCEDE2),
        Color(0xFF205F42), Color(0xFFD5E7DB),
        Color(0xFF203B2E)
    ),
    BibliaPaleta(
        Color(0xFF7A3048), Color(0xFFA6536C),
        Color(0xFFFBF4F6), Color(0xFFF1DFE5),
        Color(0xFF64263A), Color(0xFFEBD6DE),
        Color(0xFF482B35)
    ),
    BibliaPaleta(
        Color(0xFF8A6840), Color(0xFFB18A5A),
        Color(0xFFFAF6EF), Color(0xFFEFE5D5),
        Color(0xFF725432), Color(0xFFE9DDC9),
        Color(0xFF44382A)
    ),
    BibliaPaleta(
        Color(0xFF45515E), Color(0xFF697786),
        Color(0xFFF3F5F7), Color(0xFFE1E6EB),
        Color(0xFF343E48), Color(0xFFD9DFE5),
        Color(0xFF26313B)
    ),
    BibliaPaleta(
        Color(0xFF70569A), Color(0xFF947DB8),
        Color(0xFFF7F4FB), Color(0xFFEAE3F4),
        Color(0xFF59427E), Color(0xFFE3D9EF),
        Color(0xFF382F49)
    )
)

// Colores originales conservados temporalmente por compatibilidad.
val AzulPrimario = PaletasBiblia[0].primario
val AzulSecundario = PaletasBiblia[0].secundario
val AzulClaro = PaletasBiblia[0].fondo
val AzulSeleccion = PaletasBiblia[0].seleccion
val AzulBarra = PaletasBiblia[0].barra
val AzulBorde = PaletasBiblia[0].borde
val TextoOscuro = PaletasBiblia[0].texto
