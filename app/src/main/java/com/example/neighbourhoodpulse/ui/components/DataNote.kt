package com.example.neighbourhoodpulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.neighbourhoodpulse.R

@Composable
internal fun DataNote(title:Int, backgroundColor : Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = backgroundColor,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.ic_postcode_info),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Column {
                Text(stringResource(title), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(R.string.crime_data_source), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.postcode_data_source), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
