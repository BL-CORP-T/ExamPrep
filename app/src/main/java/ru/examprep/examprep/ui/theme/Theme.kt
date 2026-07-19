package ru.examprep.examprep.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush

private val LightColors = lightColorScheme(
    primary = OrangeStart,
    secondary = OrangeEnd,
    background = LightBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = OrangeStart,
    secondary = OrangeEnd,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = ErrorRed
)

/** Фирменный градиент для кнопок и карточек, как в макете. */
val OrangeGradient = Brush.horizontalGradient(listOf(OrangeStart, OrangeEnd))
val PeachCardGradient = Brush.verticalGradient(listOf(PeachBg, PeachBgSoft))

@Composable
fun OgeEgePrepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
