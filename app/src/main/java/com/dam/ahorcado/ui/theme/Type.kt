package com.dam.ahorcado.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dam.ahorcado.R


val SpecialElite = FontFamily(
    Font(R.font.special_elite_regular)
)

val Typography = Typography(
    // La palabra oculta "_ E R R _"
    displaySmall = TextStyle(
        fontFamily = SpecialElite,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        letterSpacing = 2.sp
    ),
    // Bienvenida de Inicio y puntuación final
    headlineSmall = TextStyle(
        fontFamily = SpecialElite,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp
    ),
    // Título de la barra superior y mensajes de acierto/fallo
    titleLarge = TextStyle(
        fontFamily = SpecialElite,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp
    ),
    // Subtítulos (Categoría, Palabras jugadas...)
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    // Texto normal
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
