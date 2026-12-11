package com.example.neighbourhoodpulse.ui.crime

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.neighbourhoodpulse.R
import java.text.NumberFormat

@Composable
internal fun CrimeTrendChart(
    state: CrimeTrendState,
    onLoad: () -> Unit,
    canLoad: Boolean = true,
) {
    if (state == CrimeTrendState.Idle) {
        OutlinedButton(onClick = onLoad, enabled = canLoad) {
            Text(stringResource(R.string.crime_trend_show))
        }
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.crime_trend_title),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            when (state) {
                CrimeTrendState.Idle -> Unit
                CrimeTrendState.Loading -> Text(
                    text = stringResource(R.string.crime_trend_loading),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                is CrimeTrendState.Loaded -> {
                    Text(
                        text = stringResource(R.string.crime_trend_description),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TrendBars(state.months)
                    if (state.months.any { it.incidentCount == null }) {
                        OutlinedButton(onClick = onLoad, enabled = canLoad) {
                            Text(stringResource(R.string.crime_trend_retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendBars(months: List<CrimeTrendMonth>) {
    val locale = LocalConfiguration.current.locales[0]
    val labels = remember(months, locale) { reportingMonthLabels(months.map { it.month }, locale) }
    val numberFormat = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    // Use one zero-based scale for the whole chart, including when every total is zero.
    val chartMax = months.maxOfOrNull { it.incidentCount ?: 0 }?.coerceAtLeast(1) ?: 1

    for ((month, count) in months) {
        Column(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(labels.getValue(month), modifier = Modifier.weight(1f))
                Text(count?.let { numberFormat.format(it) } ?: stringResource(R.string.crime_trend_unavailable))
            }
            if (count != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(count.toFloat() / chartMax)
                            .height(8.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                }
            }
        }
    }
}
