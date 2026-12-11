package com.example.neighbourhoodpulse.ui.crime

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.neighbourhoodpulse.R
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import com.example.neighbourhoodpulse.ui.components.DataNote
import com.example.neighbourhoodpulse.ui.components.postcodeAreaLabel
import com.example.neighbourhoodpulse.ui.postcode.SavedPlacesUiState
import com.example.neighbourhoodpulse.ui.theme.ForestGreen
import com.example.neighbourhoodpulse.ui.theme.White
import java.text.NumberFormat

@Composable
internal fun CrimeResultsScreen(
    location: ResolvedPostcode,
    state: CrimeUiState,
    savedPlacesState: SavedPlacesUiState,
    onSavedPlaceChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    onMonthSelected: (String) -> Unit,
    onLoadTrend: () -> Unit,
    onCategorySelected: (String?) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(ForestGreen)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(R.drawable.ic_back_to_search),
                        contentDescription = stringResource(R.string.back_to_search),
                        tint = White,
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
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
                        .verticalScroll(scrollState)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ResultsLocation(location)
                    val isSaved = location.postcode in savedPlacesState.postcodes
                    Column {
                        OutlinedButton(
                            onClick = { onSavedPlaceChanged(!isSaved) },
                            enabled = !savedPlacesState.isBusy,
                        ) {
                            val label = if (isSaved) R.string.remove_saved_place else R.string.save_place
                            Text(stringResource(label))
                        }
                        if (savedPlacesState.hasError) {
                            Text(
                                text = stringResource(R.string.saved_places_error),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    state.selectedMonth?.let { month ->
                        ReportingMonthPicker(
                            selectedMonth = month,
                            availableMonths = state.availableMonths,
                            onMonthSelected = onMonthSelected,
                        )
                    }
                    when (val status = state.status) {
                        is CrimeLookupStatus.Loaded -> ReportDetails(status.report, onCategorySelected) {
                            CrimeTrendChart(state.trend, onLoadTrend)
                        }
                        else -> {
                            LookupMessage(status)
                            if (state.trend != CrimeTrendState.Idle) {
                                CrimeTrendChart(state.trend, onLoadTrend, canLoad = false)
                            }
                        }
                    }
                    DataNote(
                        title = R.string.crime_details_note,
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultsLocation(location: ResolvedPostcode) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Icon(
                painterResource(R.drawable.ic_postcode_place),
                contentDescription = null,
                modifier = Modifier.padding(10.dp).size(24.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Column {
            Text(
                text = location.postcode,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            val area = location.postcodeAreaLabel()
            if (area.isNotBlank()) Text(area, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportingMonthPicker(
    selectedMonth: String,
    availableMonths: List<String>,
    onMonthSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    val monthLabels = remember(availableMonths, locale) {
        reportingMonthLabels(availableMonths, locale)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = monthLabels.getValue(selectedMonth),
            onValueChange = {},
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            readOnly = true,
            singleLine = true,
            label = { Text(stringResource(R.string.crime_reporting_month)) },
            leadingIcon = {
                Icon(
                    painterResource(R.drawable.ic_postcode_calendar),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.small,
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            availableMonths.forEach { month ->
                val isSelected = month == selectedMonth
                DropdownMenuItem(
                    text = {
                        Text(
                            text = monthLabels.getValue(month),
                            style = if (isSelected) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                        )
                    },
                    onClick = {
                        expanded = false
                        onMonthSelected(month)
                    },
                    modifier = Modifier.semantics { selected = isSelected },
                )
            }
        }
    }
}

@Composable
private fun ReportDetails(
    report: StreetCrimeReport,
    onCategorySelected: (String?) -> Unit,
    trendChart: @Composable () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val numberFormat = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val categories = remember(report) { report.categoryBreakdown() }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ResultMetric(
            icon = R.drawable.ic_postcode_chart,
            value = numberFormat.format(report.incidents.size),
            label = R.string.crime_incident_total,
            modifier = Modifier.weight(1f),
        )
        ResultMetric(
            icon = R.drawable.ic_crime_radius,
            value = stringResource(R.string.crime_radius_value),
            label = R.string.crime_search_radius,
            modifier = Modifier.weight(1f),
        )
    }
    trendChart()
    if (categories.isEmpty()) {
        Text(stringResource(R.string.crime_no_records))
    } else {
        val percentFormat = remember(locale) {
            NumberFormat.getPercentInstance(locale).apply {
                minimumFractionDigits = 1
                maximumFractionDigits = 1
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.crime_by_category),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            categories.forEach { category ->
                val label = crimeCategoryLabel(category.category, locale)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = stringResource(R.string.view_crime_details),
                            onClick = { onCategorySelected(category.category) },
                        )
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, modifier = Modifier.weight(2f), style = MaterialTheme.typography.titleSmall)
                        Text(numberFormat.format(category.count), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Text(percentFormat.format(category.share), style = MaterialTheme.typography.bodyMedium)
                        Icon(
                            painterResource(R.drawable.ic_postcode_arrow),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(category.share.toFloat()).height(8.dp)
                                .clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetric(
    @DrawableRes icon: Int,
    value: String,
    @StringRes label: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LookupMessage(status: CrimeLookupStatus) {
    Column(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (status) {
            CrimeLookupStatus.Idle, CrimeLookupStatus.Loading -> Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text(stringResource(R.string.crime_loading))
            }
            CrimeLookupStatus.NoReportingMonth -> Text(stringResource(R.string.crime_no_reporting_month))
            CrimeLookupStatus.UnsupportedLocation -> Text(stringResource(R.string.crime_scotland_coverage))
            is CrimeLookupStatus.Failed, is CrimeLookupStatus.Loaded -> Unit
        }
    }
}
