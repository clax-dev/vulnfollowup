package com.intermodular.vulnfollowup.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E3A5F),
    secondary = Color(0xFF4A6380),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    secondary = Color(0xFFB7C9E2),
    error = Color(0xFFF2B8B5)
)

// Colores fijos por severidad CVSS, iguales en tema claro y oscuro
object SeverityColors {
    val Critical = Color(0xFF8B0000)
    val High = Color(0xFFD32F2F)
    val Medium = Color(0xFFEF6C00)
    val Low = Color(0xFF2E7D32)
    val None = Color(0xFF616161)
}

@Composable
fun VulnFollowUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
