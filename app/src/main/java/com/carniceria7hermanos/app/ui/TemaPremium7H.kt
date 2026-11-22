package com.carniceria7hermanos.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val coloresPremium = lightColorScheme(
    primary = Vino,
    onPrimary = Color.White,
    primaryContainer = Crema,
    onPrimaryContainer = Oscuro,
    secondary = Rojo,
    onSecondary = Color.White,
    background = Fondo,
    onBackground = Oscuro,
    surface = Color.White,
    onSurface = Oscuro,
    surfaceVariant = Color(0xFFF5EBE3),
    onSurfaceVariant = Gris,
    outline = Borde,
    error = Rojo
)

@Composable
internal fun TemaPremium7H(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = coloresPremium,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = contenido
    )
}
