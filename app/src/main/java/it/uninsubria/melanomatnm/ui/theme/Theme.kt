package it.uninsubria.melanomatnm.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun darkMelanomaColorScheme(): ColorScheme {
    return darkColorScheme(
        primary = DarkPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = DarkPrimaryContainer,
        onPrimaryContainer = DarkOnPrimaryContainer,
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        secondaryContainer = DarkSecondaryContainer,
        onSecondaryContainer = DarkOnSecondaryContainer,
        background = DarkBackground,
        surface = DarkSurface,
        onBackground = DarkOnBackground,
        onSurface = DarkOnSurface,
        onSurfaceVariant = DarkOnSurface.copy(alpha = 0.7f),
        error = DarkError,
        onError = DarkOnError
    )
}

@Composable
fun lightMelanomaColorScheme(): ColorScheme {
    return lightColorScheme(
        primary = LightPrimary,
        onPrimary = LightOnPrimary,
        primaryContainer = LightPrimaryContainer,
        onPrimaryContainer = LightOnPrimaryContainer,
        secondary = LightSecondary,
        onSecondary = LightOnSecondary,
        secondaryContainer = LightSecondaryContainer,
        onSecondaryContainer = LightOnSecondaryContainer,
        background = LightBackground,
        surface = LightSurface,
        onBackground = LightOnBackground,
        onSurface = LightOnSurface,
        onSurfaceVariant = LightOnSurface.copy(alpha = 0.7f),
        error = LightError,
        onError = LightOnError
    )
}

@Composable
fun MelanomaTNMTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkMelanomaColorScheme() else lightMelanomaColorScheme()

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
