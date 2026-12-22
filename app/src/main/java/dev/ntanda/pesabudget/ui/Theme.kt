package dev.ntanda.pesabudget.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Orange = Color(0xFFE8590C)
val Good = Color(0xFF2B8A3E)
val Warn = Color(0xFFE67700)
val Bad = Color(0xFFC92A2A)

@Composable
fun PesaTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFFF8A4C),
            secondary = Color(0xFFFFB085),
            primaryContainer = Color(0xFF6B2A00),
            secondaryContainer = Color(0xFF6B2A00),
        )
    } else {
        lightColorScheme(
            primary = Orange,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFE3D3),
            onPrimaryContainer = Color(0xFF5A1D00),
            secondary = Color(0xFFB34200),
            secondaryContainer = Color(0xFFFFE3D3),
            onSecondaryContainer = Color(0xFF5A1D00),
            background = Color(0xFFFCFAF8),
            surface = Color(0xFFFCFAF8),
            surfaceContainer = Color(0xFFF5F1EE),
            surfaceContainerHigh = Color(0xFFF0EBE7),
            surfaceContainerHighest = Color(0xFFEDE7E2),
            surfaceVariant = Color(0xFFEDE7E2),
            outline = Color(0xFF9A8F88),
            outlineVariant = Color(0xFFE2DAD4),
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
