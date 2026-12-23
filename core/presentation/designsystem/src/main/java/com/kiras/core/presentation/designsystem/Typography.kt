@file:OptIn(ExperimentalTextApi::class)

package com.kiras.core.presentation.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

val Fredoka = FontFamily(
    Font(
        resId = R.font.fredoka,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    )
)

val Nunito = FontFamily(
    Font(
        resId = R.font.nunito,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    )
)

private val BaseTypography = Typography()

private fun TextStyle.heading(): TextStyle = copy(fontFamily = Fredoka, fontWeight = FontWeight.Medium)

private fun TextStyle.body(): TextStyle = copy(fontFamily = Nunito, fontWeight = FontWeight.Medium)

val Typography = Typography(
    displayLarge = BaseTypography.displayLarge.heading(),
    displayMedium = BaseTypography.displayMedium.heading(),
    displaySmall = BaseTypography.displaySmall.heading(),
    headlineLarge = BaseTypography.headlineLarge.heading(),
    headlineMedium = BaseTypography.headlineMedium.heading(),
    headlineSmall = BaseTypography.headlineSmall.heading(),
    titleLarge = BaseTypography.titleLarge.heading(),
    titleMedium = BaseTypography.titleMedium.heading(),
    titleSmall = BaseTypography.titleSmall.heading(),
    bodyLarge = BaseTypography.bodyLarge.body(),
    bodyMedium = BaseTypography.bodyMedium.body(),
    bodySmall = BaseTypography.bodySmall.body(),
    labelLarge = BaseTypography.labelLarge.body(),
    labelMedium = BaseTypography.labelMedium.body(),
    labelSmall = BaseTypography.labelSmall.body()
)
