package com.example.neighbourhoodpulse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

private val MaterialTypography = Typography()

internal val NeighbourhoodPulseTypography = MaterialTypography.copy(
    displaySmall = MaterialTypography.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineMedium = MaterialTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = MaterialTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = MaterialTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = MaterialTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = MaterialTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)
