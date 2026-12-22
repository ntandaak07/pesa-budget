package dev.ntanda.pesabudget.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ntanda.pesabudget.R

val Orange = Color(0xFFE8590C)
val Good = Color(0xFF2B8A3E)
val Warn = Color(0xFFE67700)
val Bad = Color(0xFFC92A2A)

/** Plus Jakarta Sans (SIL OFL 1.1), bundled so it looks the same on every phone. */
val Jakarta = FontFamily(
    Font(R.font.jakarta_400, FontWeight.Normal),
    Font(R.font.jakarta_500, FontWeight.Medium),
    Font(R.font.jakarta_600, FontWeight.SemiBold),
    Font(R.font.jakarta_700, FontWeight.Bold),
    Font(R.font.jakarta_800, FontWeight.ExtraBold),
)

/** Figures line up in columns: every digit takes the same width. */
val Figures = TextStyle(fontFeatureSettings = "tnum")

private val PesaType = Typography().run {
    fun TextStyle.j() = copy(fontFamily = Jakarta)
    Typography(
        displayLarge = displayLarge.j(), displayMedium = displayMedium.j(), displaySmall = displaySmall.j(),
        headlineLarge = headlineLarge.j(), headlineMedium = headlineMedium.j(), headlineSmall = headlineSmall.j(),
        titleLarge = titleLarge.j().copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.j().copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.j().copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.j(), bodyMedium = bodyMedium.j(), bodySmall = bodySmall.j(),
        labelLarge = labelLarge.j().copy(fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.j(), labelSmall = labelSmall.j(),
    )
}

private val PesaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PesaTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFFF8A4C),
            secondary = Color(0xFFFFB085),
            primaryContainer = Color(0xFF6B2A00),
            secondaryContainer = Color(0xFF6B2A00),
            inversePrimary = Orange,
        )
    } else {
        lightColorScheme(
            primary = Orange,
            onPrimary = Color.White,
            inversePrimary = Color(0xFFFF8A4C),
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
    MaterialTheme(colorScheme = colors, typography = PesaType, shapes = PesaShapes, content = content)
}
