package com.example.neighbourhoodpulse.ui.components

import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode

internal fun ResolvedPostcode.postcodeAreaLabel(): String =
    listOfNotNull(adminDistrict, region)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(", ")
        .ifBlank { country.orEmpty() }
