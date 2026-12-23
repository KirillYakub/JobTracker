package com.kiras.core.presentation.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

val LightColorScheme = lightColorScheme(
    primary = JobTrackerPrimaryLight,
    onPrimary = JobTrackerOnPrimaryLight,
    primaryContainer = JobTrackerPrimaryContainerLight,
    onPrimaryContainer = JobTrackerOnPrimaryContainerLight,
    secondary = JobTrackerSecondaryLight,
    onSecondary = JobTrackerOnSecondaryLight,
    secondaryContainer = JobTrackerSecondaryContainerLight,
    onSecondaryContainer = JobTrackerOnSecondaryContainerLight,
    tertiary = JobTrackerTertiaryLight,
    onTertiary = JobTrackerOnTertiaryLight,
    tertiaryContainer = JobTrackerTertiaryContainerLight,
    onTertiaryContainer = JobTrackerOnTertiaryContainerLight,
    error = JobTrackerErrorLight,
    onError = JobTrackerOnErrorLight,
    errorContainer = JobTrackerErrorContainerLight,
    onErrorContainer = JobTrackerOnErrorContainerLight,
    background = JobTrackerBackgroundLight,
    onBackground = JobTrackerOnBackgroundLight,
    surface = JobTrackerSurfaceLight,
    onSurface = JobTrackerOnSurfaceLight,
    surfaceVariant = JobTrackerSurfaceVariantLight,
    onSurfaceVariant = JobTrackerOnSurfaceVariantLight,
    outline = JobTrackerOutlineLight,
    outlineVariant = JobTrackerOutlineVariantLight
)

val DarkColorScheme = darkColorScheme(
    primary = JobTrackerPrimaryDark,
    onPrimary = JobTrackerOnPrimaryDark,
    primaryContainer = JobTrackerPrimaryContainerDark,
    onPrimaryContainer = JobTrackerOnPrimaryContainerDark,
    secondary = JobTrackerSecondaryDark,
    onSecondary = JobTrackerOnSecondaryDark,
    secondaryContainer = JobTrackerSecondaryContainerDark,
    onSecondaryContainer = JobTrackerOnSecondaryContainerDark,
    tertiary = JobTrackerTertiaryDark,
    onTertiary = JobTrackerOnTertiaryDark,
    tertiaryContainer = JobTrackerTertiaryContainerDark,
    onTertiaryContainer = JobTrackerOnTertiaryContainerDark,
    error = JobTrackerErrorDark,
    onError = JobTrackerOnErrorDark,
    errorContainer = JobTrackerErrorContainerDark,
    onErrorContainer = JobTrackerOnErrorContainerDark,
    background = JobTrackerBackgroundDark,
    onBackground = JobTrackerOnBackgroundDark,
    surface = JobTrackerSurfaceDark,
    onSurface = JobTrackerOnSurfaceDark,
    surfaceVariant = JobTrackerSurfaceVariantDark,
    onSurfaceVariant = JobTrackerOnSurfaceVariantDark,
    outline = JobTrackerOutlineDark,
    outlineVariant = JobTrackerOutlineVariantDark
)

@Composable
fun JobTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalChartSeriesColors provides if (darkTheme) DarkChartSeriesColors else LightChartSeriesColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
