package com.example.neighbourhoodpulse.ui.crimeDetails

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neighbourhoodpulse.R
import com.example.neighbourhoodpulse.domain.crime.CrimeCategoryCount
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.ui.components.DataNote
import com.example.neighbourhoodpulse.ui.crime.crimeCategoryLabel
import com.example.neighbourhoodpulse.ui.crime.reportingMonthLabels
import com.example.neighbourhoodpulse.ui.theme.ForestGreen
import com.example.neighbourhoodpulse.ui.theme.White
import java.text.NumberFormat

@Composable
internal fun CrimeDetailsScreen(
    category: CrimeCategoryCount,
    report: StreetCrimeReport,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val month = remember(report.month, locale) {
        reportingMonthLabels(listOf(report.month), locale).getValue(report.month)
    }
    val count = remember(category.count, locale) { NumberFormat.getIntegerInstance(locale).format(category.count) }
    val share = remember(category.share, locale) {
        NumberFormat.getPercentInstance(locale).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }.format(category.share)
    }

    Column(modifier = modifier.fillMaxSize().background(ForestGreen)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(R.drawable.ic_back_to_search),
                        contentDescription = stringResource(R.string.back_to_crime_results),
                        tint = White,
                    )
                }
                Text(
                    text = stringResource(R.string.crime_details),
                    color = White,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = crimeCategoryLabel(category.category, locale),
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(count, style = MaterialTheme.typography.headlineSmall)
                                Text(stringResource(R.string.crime_incident_total))
                            }
                            VerticalDivider(thickness = 0.5.dp, color = Color.Gray)
                            Column(Modifier.weight(1f)) {
                                Text(share, style = MaterialTheme.typography.headlineSmall)
                                Text(stringResource(R.string.crime_share_of_incidents))
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(stringResource(R.string.crime_details_area_and_month), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            CrimeAreaDetail(R.drawable.ic_postcode_place, report.postcode)
                            CrimeAreaDetail(R.drawable.ic_postcode_calendar, month)
                            CrimeAreaDetail(
                                icon = R.drawable.ic_crime_radius,
                                text = stringResource(
                                    R.string.crime_details_radius,
                                    stringResource(R.string.crime_radius_value),
                                ),
                            )
                        }
                    }
                    DataNote(
                        title = R.string.crime_details_note,
                        backgroundColor = MaterialTheme.colorScheme.tertiaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrimeAreaDetail(@DrawableRes icon: Int, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(text)
    }
}
