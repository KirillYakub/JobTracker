package com.kiras.core.presentation.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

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
    outlineVariant = JobTrackerOutlineVariantLight,
    surfaceContainerLowest = JobTrackerSurfaceContainerLowestLight,
    surfaceContainerLow = JobTrackerSurfaceContainerLowLight,
    surfaceContainer = JobTrackerSurfaceContainerLight,
    surfaceContainerHigh = JobTrackerSurfaceContainerHighLight,
    surfaceContainerHighest = JobTrackerSurfaceContainerHighestLight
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
    outlineVariant = JobTrackerOutlineVariantDark,
    surfaceContainerLowest = JobTrackerSurfaceContainerLowestDark,
    surfaceContainerLow = JobTrackerSurfaceContainerLowDark,
    surfaceContainer = JobTrackerSurfaceContainerDark,
    surfaceContainerHigh = JobTrackerSurfaceContainerHighDark,
    surfaceContainerHighest = JobTrackerSurfaceContainerHighestDark
)

val LightRatingColors = RatingColors(
    bad = RatingBadLight,
    badContainer = RatingBadContainerLight,
    onBadContainer = RatingBadTextLight,
    normal = RatingNormalLight,
    normalContainer = RatingNormalContainerLight,
    onNormalContainer = RatingNormalTextLight,
    good = RatingGoodLight,
    goodContainer = RatingGoodContainerLight,
    onGoodContainer = RatingGoodTextLight,
    excellent = RatingExcellentLight,
    excellentContainer = RatingExcellentContainerLight,
    onExcellentContainer = RatingExcellentTextLight
)

val DarkRatingColors = RatingColors(
    bad = RatingBadDark,
    badContainer = RatingBadContainerDark,
    onBadContainer = RatingBadTextDark,
    normal = RatingNormalDark,
    normalContainer = RatingNormalContainerDark,
    onNormalContainer = RatingNormalTextDark,
    good = RatingGoodDark,
    goodContainer = RatingGoodContainerDark,
    onGoodContainer = RatingGoodTextDark,
    excellent = RatingExcellentDark,
    excellentContainer = RatingExcellentContainerDark,
    onExcellentContainer = RatingExcellentTextDark
)

val JobTrackerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JobTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalChartSeriesColors provides if (darkTheme) DarkChartSeriesColors else LightChartSeriesColors,
        LocalRatingColors provides if (darkTheme) DarkRatingColors else LightRatingColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = JobTrackerShapes,
            content = content
        )
    }
}
