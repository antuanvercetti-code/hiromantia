package com.hiromantia.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Midnight = Color(0xFF140F26)
private val Surface = Color(0xFF211A3D)
private val SurfaceHigh = Color(0xFF2E2552)
private val Gold = Color(0xFFE6B450)
private val Violet = Color(0xFFB39DDB)
private val Ink = Color(0xFFF2EBFF)
private val InkDim = Color(0xFFBDB2D6)

private val HiromantiaColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF2A1E00),
    primaryContainer = Color(0xFF3B2F5E),
    onPrimaryContainer = Ink,
    secondary = Violet,
    onSecondary = Color(0xFF1A1030),
    background = Midnight,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = InkDim,
    outline = Color(0xFF6B5F8F)
)

@Composable
fun HiromantiaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = HiromantiaColors, content = content)
}

/** Короткая оговорка: хиромантия — развлечение, а не наука. */
@Composable
fun DisclaimerNote(modifier: Modifier = Modifier) {
    Text(
        text = "Хиромантия — традиционная практика для развлечения и самопознания, а не наука. " +
            "Толкования не предсказывают будущее и не заменяют советов врача, юриста или психолога.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(vertical = 8.dp)
    )
}
