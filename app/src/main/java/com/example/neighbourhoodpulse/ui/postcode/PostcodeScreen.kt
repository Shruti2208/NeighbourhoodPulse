package com.example.neighbourhoodpulse.ui.postcode

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.neighbourhoodpulse.R
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.ui.components.DataNote
import com.example.neighbourhoodpulse.ui.components.postcodeAreaLabel
import com.example.neighbourhoodpulse.ui.theme.ForestGreen
import com.example.neighbourhoodpulse.ui.theme.Mint
import com.example.neighbourhoodpulse.ui.theme.NeighbourhoodPulseTheme
import com.example.neighbourhoodpulse.ui.theme.Sage
import com.example.neighbourhoodpulse.ui.theme.White

@Composable internal fun PostcodeScreen(
    uiState: PostcodeUiState,
    savedPostcodes: Set<String>,
    onPostcodeChanged: (String) -> Unit,
    onSubmit: () -> Boolean,
    onRetry: () -> Boolean,
    onSavedPlaceSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        PostcodeHero()
        Box(modifier = Modifier.background(ForestGreen)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        PostcodeForm(
                            uiState = uiState,
                            onPostcodeChanged = onPostcodeChanged,
                            onSubmit = onSubmit,
                            onRetry = onRetry,
                        )
                        if (savedPostcodes.isNotEmpty()) {
                            SavedPlacesSection(
                                postcodes = savedPostcodes,
                                enabled = !uiState.isLoading,
                                onOpen = { postcode ->
                                    focusManager.clearFocus()
                                    onSavedPlaceSelected(postcode)
                                },
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FeatureRow(
                                R.drawable.ic_postcode_chart,
                                R.string.recorded_crime,
                                R.string.recorded_crime_description,
                            )
                            FeatureRow(
                                R.drawable.ic_postcode_calendar,
                                R.string.monthly_data,
                                R.string.monthly_data_description,
                            )
                            FeatureRow(
                                R.drawable.ic_postcode_shield,
                                R.string.official_sources,
                                R.string.official_sources_description,
                            )
                        }
                        DataNote(R.string.recorded_crime_note,
                            MaterialTheme.colorScheme.secondaryContainer)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPlacesSection(
    postcodes: Set<String>,
    enabled: Boolean,
    onOpen: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.saved_places),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        for (postcode in postcodes.sorted()) {
            Surface(
                onClick = { onOpen(postcode) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().semantics { role = Role.Button },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.ic_postcode_place), contentDescription = null)
                    Text(postcode, modifier = Modifier.weight(1f))
                    Icon(painterResource(R.drawable.ic_postcode_arrow), contentDescription = null)
                }
            }
        }
    }
}

@Composable private fun PostcodeHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ForestGreen)
            .clipToBounds()
            .drawBehind {
                val width = size.width
                val height = size.height
                val hill = Path().apply {
                    moveTo(width * 0.48f, height)
                    cubicTo(width * 0.64f, height * 0.72f, width * 0.78f, height * 0.89f, width,
                        height * 0.49f)
                    lineTo(width, height)
                    close()
                }
                val foreground = Path().apply {
                    moveTo(width * 0.72f, height)
                    cubicTo(width * 0.80f, height * 0.71f, width * 0.94f, height * 0.83f, width,
                        height * 0.65f)
                    lineTo(width, height)
                    close()
                }
                drawPath(hill, Mint.copy(alpha = 0.22f))
                drawPath(foreground, Mint.copy(alpha = 0.18f))
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(start = 28.dp, top = 12.dp, end = 28.dp, bottom = 30.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_postcode_place), contentDescription = null,
                    tint = White)
                Text(
                    text = stringResource(R.string.app_name),
                    color = White,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(R.string.postcode_screen_heading),
                modifier = Modifier
                    .padding(top = 28.dp)
                    .semantics { heading() },
                color = White,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.postcode_screen_description),
                modifier = Modifier.padding(top = 8.dp),
                color = Sage,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable private fun PostcodeForm(
    uiState: PostcodeUiState,
    onPostcodeChanged: (String) -> Unit,
    onSubmit: () -> Boolean,
    onRetry: () -> Boolean,
) {
    val focusManager = LocalFocusManager.current
    val postcodeLabel = stringResource(R.string.postcode_label)
    val failure = uiState.lookupFailure // A response for an earlier search should never mark a newer draft as invalid.
    val isPostcodeError = failure != null && failure.error == PostcodeLookupError.NOT_FOUND && failure.postcode == uiState.postcodeInput.trim()

    fun submitPostcode() {
        if (onSubmit()) {
            focusManager.clearFocus()
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = postcodeLabel,
                    modifier = Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = uiState.postcodeInput,
                    onValueChange = onPostcodeChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = postcodeLabel },
                    placeholder = { Text(stringResource(R.string.postcode_example)) },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.ic_postcode_search),
                            contentDescription = null)
                    },
                    trailingIcon = if (uiState.postcodeInput.isNotEmpty()) {
                        {
                            IconButton(onClick = { onPostcodeChanged("") }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_postcode_clear),
                                    contentDescription = stringResource(R.string.clear_postcode),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    isError = isPostcodeError,
                    supportingText = if (isPostcodeError) {
                        { PostcodeErrorMessage(failure) }
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitPostcode() }),
                )
            }
            Button(
                onClick = ::submitPostcode,
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(stringResource(R.string.explore_area))
                Icon(
                    painterResource(R.drawable.ic_postcode_arrow),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp),
                )
            }
            if (uiState.isLoading) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = stringResource(R.string.postcode_loading),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else if (failure != null && !isPostcodeError) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PostcodeErrorMessage(failure)
                    if (failure.error == PostcodeLookupError.TEMPORARY) {
                        OutlinedButton(
                            onClick = { if (onRetry()) focusManager.clearFocus() },
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(stringResource(R.string.retry_lookup))
                        }
                    }
                }
            }
            if (uiState.submittedPostcode.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.submitted_postcode, uiState.submittedPostcode),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            uiState.resolvedPostcode?.let { location ->
                val area = location.postcodeAreaLabel()
                if (area.isNotBlank()) {
                    Text(area, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable private fun PostcodeErrorMessage(failure: PostcodeLookupFailure) {
    val message = when (failure.error) {
        PostcodeLookupError.NOT_FOUND -> R.string.postcode_not_found
        PostcodeLookupError.COORDINATES_UNAVAILABLE -> R.string.postcode_coordinates_unavailable
        PostcodeLookupError.TEMPORARY -> R.string.postcode_lookup_error
        PostcodeLookupError.INVALID_RESPONSE -> R.string.postcode_invalid_response
    }
    Text(
        text = stringResource(message, failure.postcode),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable private fun FeatureRow(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes description: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(description),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true) @Composable private fun PostcodeScreenPreview() {
    NeighbourhoodPulseTheme {
        PostcodeScreen(
            uiState = PostcodeUiState(),
            savedPostcodes = setOf("SW1A 1AA"),
            onPostcodeChanged = {},
            onSubmit = { false },
            onRetry = { false },
            onSavedPlaceSelected = {},
        )
    }
}
