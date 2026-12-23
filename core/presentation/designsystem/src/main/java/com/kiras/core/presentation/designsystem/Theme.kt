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

val LightColorScheme = lightColorScheme()

val DarkColorScheme = darkColorScheme(
    background = BlackBackground,
    surface = BlackBackground,
    surfaceContainerLowest = BlackBackground,
    surfaceContainerLow = BlackSurfaceContainerLow,
    surfaceContainer = BlackSurfaceContainer,
    surfaceContainerHigh = BlackSurfaceContainerHigh,
    surfaceContainerHighest = BlackSurfaceContainerHighest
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
