package com.example.neighbourhoodpulse.ui.crime

import android.icu.text.DateFormat
import android.icu.text.SimpleDateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.neighbourhoodpulse.R
import java.util.Locale

@Composable
internal fun crimeCategoryLabel(category: String?, locale: Locale): String = when (category) {
    null -> stringResource(R.string.crime_unknown_category)
    "anti-social-behaviour" -> stringResource(R.string.crime_antisocial_behaviour)
    "violent-crime" -> stringResource(R.string.crime_violence_and_sexual_offences)
    else -> category.replace('-', ' ').replaceFirstChar { it.titlecase(locale) }
}

internal fun reportingMonthLabels(months: List<String>, locale: Locale): Map<String, String> {
    val parser = SimpleDateFormat("yyyy-MM", Locale.ROOT)
    val formatter = DateFormat.getPatternInstance("yMMMM", locale)
    return months.associateWith { month -> formatter.format(parser.parse(month)) }
}
