package com.mahilashakti.unnati.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Scheme = lightColorScheme(
    primary = Color(0xFF6A1B9A),
    onPrimary = Color.White,
    secondary = Color(0xFF006C67),
    tertiary = Color(0xFFC6426E),
    background = Color(0xFFFFF8F3),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF3E7F8),
    error = Color(0xFFB3261E),
)

@Composable
fun UnnatiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Scheme,
        typography = MaterialTheme.typography,
        content = content,
    )
}
